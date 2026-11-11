plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    jvmToolchain(21)

    androidLibrary {
        namespace = "com.force.fractals.shared"
        compileSdk = 36
        minSdk = 24
        // Con el plugin android-kotlin-multiplatform-library, Compose Resources solo se empaqueta
        // en el APK si se habilitan los recursos de Android; si no, falla en runtime con
        // MissingResourceException (composeResources/.../strings.commonMain.cvr).
        androidResources { enable = true }
    }

    jvm("desktop")

    // iOS: targets DECLARADOS, sin implementación (no hay iosMain ni punto de entrada).
    // Cuando se aborde, bastará con crear `src/iosMain` y un `MainViewController`.
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.material.icons.core)
            api(libs.compose.material3)

            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)

            implementation(project.dependencies.platform(libs.koin.bom))
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }

        // Los tests corren en JVM (JUnit5 + MockK + Turbine): cubren el código común.
        val desktopTest by getting {
            dependencies {
                implementation(libs.junit5.api)
                implementation(libs.junit5.params)
                runtimeOnly(libs.junit5.engine)
                implementation(libs.mockk)
                implementation(libs.turbine)
                implementation(libs.kotlinx.coroutines.test)
                implementation(project.dependencies.platform(libs.koin.bom))
                implementation(libs.koin.test)
                implementation(libs.koin.test.junit5)
                implementation(libs.compose.ui.test)
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

compose.resources {
    packageOfResClass = "com.force.fractals.resources"
    publicResClass = false
    generateResClass = auto
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
