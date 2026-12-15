import com.android.build.api.dsl.CommonExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins { id("org.jetbrains.kotlin.plugin.compose") }

val androidExtension = extensions.getByName("android") as CommonExtension<*, *, *, *, *, *>

androidExtension.buildFeatures { compose = true }

extensions.configure<KotlinAndroidProjectExtension> {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}
