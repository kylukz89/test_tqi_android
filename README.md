# Rick & Morty Explorer — Android

Aplicativo nativo Android desenvolvido em Kotlin e Jetpack Compose para explorar personagens da API pública do Rick & Morty.

## Arquitetura

- MVVM + UDF, com estado exposto por `StateFlow`.
- Clean Architecture pragmática: domínio depende de contratos; dados implementam o repositório.
- Retrofit + Kotlinx Serialization para o remoto e OkHttp para timeouts/logging.
- Paging 3 carrega páginas de 20 itens e usa `info.next` da API para identificar o fim da paginação. A tela sinaliza a próxima carga quando o último personagem está visível. As páginas já carregadas ficam disponíveis na mesma busca ao voltar na rolagem.
- A partir da segunda página há um atraso intencional de 1,5s para tornar visível o loading de paginação no rodapé durante a demonstração.
- Room é a fonte local dos favoritos e garante persistência entre execuções.
- Hilt concentra a composição das dependências.
- Navigation Compose usa rotas type-safe serializáveis.
- Validação global de conectividade (`NetworkMonitor` / `ConnectivityNetworkMonitor` em `core:domain`) verifica `NET_CAPABILITY_INTERNET` e `NET_CAPABILITY_VALIDATED` em tempo real, exibindo `NoInternetScreen` via `ConnectivityGate` (`core:designsystem`) em qualquer fluxo do app — incluindo bloqueio ao tentar acessar ou modificar favoritos sem internet.
- Componentes reutilizáveis concentram busca, imagem, linha de personagem, favorito, estado offline e estados de loading/erro/vazio.

### Modularização

```text
app                         composição da aplicação, API, Room e navegação
core:domain                 modelos, constantes, contrato CharacterRepository e NetworkMonitor
core:designsystem           componentes Compose reutilizáveis (NoInternetScreen, ConnectivityGate) e cache de imagens
feature:favorites           tela e ViewModel de favoritos
build-logic                 convention plugins compartilhados
```

**Por que modularizar o projeto?**

- **Isolamento de fronteiras e inversão de dependência:** `feature:favorites` é um módulo Gradle real e **não depende de `app`**. Ele conhece apenas os contratos de `core:domain` (`Character`, `CharacterRepository`, `NetworkMonitor`) e a camada visual de `core:designsystem`. Detalhes de infraestrutura como DTOs Retrofit, DAOs Room e rotas de navegação permanecem encapsulados em `app`.
- **Reuso global sem acoplamento:** recursos transversais (design tokens, componentes Compose, estado de rede offline e modelos de domínio) ficam nos módulos `core:*` e são compartilhados de forma consistente tanto por `app` quanto por `feature:favorites` (ou novas features futuras), evitando duplicação de código e de regras de validação.
- **Manutenibilidade e builds incrementais:** alterações internas em uma feature ou na camada de dados não forçam recompilação de módulos independentes, além de impedir dependências circulares em tempo de compilação.

### Convention plugins (`build-logic`)

Os plugins em `build-logic` padronizam a configuração Gradle entre os módulos:

- `tqi.android.application`
- `tqi.android.library`
- `tqi.android.compose`

**Por que usar Convention Plugins?**

- **Eliminação de boilerplate repetitivo:** sem `build-logic`, todos os módulos (`app`, `core:domain`, `core:designsystem`, `feature:favorites`) precisariam repetir `compileSdk`, `minSdk`, `targetSdk`, `compileOptions` (`JavaVersion.VERSION_17`), `jvmTarget` (`JVM_17`), configuração do compilador Compose e runner padrão.
- **Consistência e ponto único de evolução:** atualizar uma versão de SDK, alvo da JVM ou configuração de Compose é feito em um único arquivo de convention plugin, garantindo que novos módulos já nasçam alinhados às convenções do projeto.
- **Version Catalog centralizado:** todas as versões de plugins e bibliotecas ficam no `gradle/libs.versions.toml`, mantendo os `build.gradle.kts` de cada módulo curtos, legíveis e declarativos. A URL da API e o nome do banco são gerados no `BuildConfig`; textos de interface ficam no `strings.xml` do módulo responsável; SQL e rotas Retrofit permanecem junto da implementação.

## Fluxo principal

Ao abrir o app, uma splash simples é exibida por 1,5 segundo. Antes de liberar a navegação, o `ConnectivityViewModel` / `NetworkMonitor` valida se há internet ativa e validada; caso esteja desligada ou sem acesso real à internet, a tela global `NoInternetScreen` é exibida com opções de tentar novamente e abrir configurações de conexão. A rota inicial cria `CharactersViewModel`, que observa a busca com debounce de 300 ms. A primeira consulta chama `GET /character?page=1`; ao aproximar do final, o Paging 3 solicita a próxima página. O clique na linha navega para `DetailsRoute(id)`, e a tela de detalhes chama `GET /character/{id}`. Favoritar grava ou remove o personagem no Room (mediante validação de rede ativa), refletindo na lista, nos detalhes e na aba de favoritos via `Flow`.

## Tratamento de falhas

- **Sem conexão ou internet desligada:** `ConnectivityNetworkMonitor` monitora `ConnectivityManager` continuamente e bloqueia o acesso/uso tanto das telas remotas quanto de `Favorites` enquanto não houver rede validada, retomando o estado anterior (e refazendo retry automático de telas em erro) assim que a conexão volta.
- **Erros de API/Paginação:** o `CharacterPagingSource` diferencia 404 de uma busca sem resultados, 429 de rate limit e demais erros HTTP. Erros da primeira página exibem retry; falhas de páginas seguintes ficam no rodapé para retry do append.

## Estratégia de testes (Unitários e UI)

O projeto combina **testes unitários puros** e **testes de UI em Compose na JVM (Robolectric + MockK)** para cobrir regras de negócio, rede, estado e renderização de interface com feedback rápido:

- **Por que testes unitários de dados, domínio e ViewModel?**
  - Validam na JVM, em milissegundos, regras determinísticas que não dependem de interface gráfica: comportamento de paginação (`CharacterPagingSourceTest` — delay de 1,5s entre páginas, cancelamento de coroutine, tratamento de 404/429), mapeamento DTO/Room/Domain (`CharacterRepositoryImplTest`), validação de internet real vs. rede sem validação (`ConnectivityNetworkMonitorTest`) e bloqueio de mutação offline em favoritos (`FavoritesViewModelTest`).
  - Usam fakes em memória (`FakeApi`) e mocks (`MockK`) em vez de rede real para evitar flakiness, latência e rate limit da API externa durante a suíte.
- **Por que testes de UI Compose com Robolectric + MockK (em vez de testes instrumentados pesados em emulador)?**
  - Os testes de interface (`CharactersScreenTest`, `DetailsScreenTest`, `FavoritesScreenTest`, `MainNavigationTest`, `ConnectivityGateTest`) usam `createComposeRule()` sobre **Robolectric (Android 15 / API 35)** e `MockK`.
  - Isso permite testar a árvore real de composables, semântica, textos, cliques, digitação, navegação entre abas e transições online/offline **diretamente na JVM, sem precisar subir emulador** — mantendo execução rápida, determinística e fácil de rodar em CI.
  - Por utilizarem `androidx.compose.ui:ui-test-manifest` em `debugImplementation` (para não incluir a activity de teste no APK de `release`), a suíte deve ser executada na variante `debug` (`testDebugUnitTest`).

## Como executar

Abra o diretório no Android Studio com JDK 17 ou superior e execute a configuração `app`. O projeto usa Gradle Kotlin DSL, Version Catalog e KSP.

Para rodar todos os testes unitários e de UI (Robolectric) em todos os módulos pelo terminal:

```bash
./gradlew testDebugUnitTest
```

> **Nota no Android Studio:** execute os testes usando uma configuração **Gradle** (ex.: `:app:testDebugUnitTest` ou aba **Gradle > Tasks > verification > testDebugUnitTest**) em vez do runner `JUnit` direto da IDE, pois o projeto utiliza AGP + KSP + Hilt (`transformDebugClassesWithAsm`) para compor o classpath de `debug`.

## Escopo deliberado

Não foi criada uma camada de use case apenas para delegar chamadas. Também não há banco local de personagens: a API é a fonte para a listagem e o Room guarda apenas o estado que precisa sobreviver ao encerramento do app, os favoritos.
