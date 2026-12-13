import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// ----- Firma: se leen los datos de la llave desde keystore.properties (no está en GitHub) -----
// Si el archivo no existe (ej: otro compañero sin la llave), el proyecto igual compila en debug.
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        FileInputStream(keystorePropertiesFile).use { load(it) }
    }
}

android {
    namespace = "com.example.appkaiju_grupo10"   // paquete del código: NO cambia
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        // identificador único de la app (el que se registra en Android Developer Console)
        applicationId = "cl.duocuc.grupo10.kaiju.inventario"
        minSdk = 28
        targetSdk = 36
        versionCode = 2          // sube en 1 con cada versión que se distribuye
        versionName = "1.1"      // versión que ve el usuario

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // NUEVO: configuración de firma con la llave .jks
    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
            // NUEVO: la versión release se firma sola con la llave de arriba
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size.class1)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    //dependencias para cambiar de pestañas
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")

    //para los Icons del profileScreen
    implementation("androidx.compose.material:material-icons-extended")
    // Persistencia local con Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Consumo de APIs REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    // Testing
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")        // Kotest: escribir y correr tests
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")      // shouldBe, shouldContain...
    testImplementation("io.mockk:mockk:1.13.12")                      // simular dependencias (API, repositorio)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")  // testear corrutinas
}
// Kotest corre sobre JUnit 5 (JUnit Platform)
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}