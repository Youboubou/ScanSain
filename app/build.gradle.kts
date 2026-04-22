plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.scansain.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.scansain.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }
}

// ╔════════════════════════════════════════════════════════════════╗
// ║  DÉPENDANCES : UNIQUEMENT DES BIBLIOTHÈQUES OFFICIELLES        ║
// ║  Aucun tracker, aucune analytics, aucune pub                    ║
// ║                                                                 ║
// ║  ML Kit Barcode : analyse QR 100% EN LOCAL sur le téléphone     ║
// ║  CameraX : bibliothèque caméra officielle Google                ║
// ╚════════════════════════════════════════════════════════════════╝
dependencies {
    // AndroidX de base
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // CameraX — prévisualisation caméra
    implementation(libs.camera.core)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
    implementation(libs.camera.view)

    // ML Kit Barcode Scanning — décodage QR 100% local (modèle embarqué dans l'APK)
    implementation(libs.mlkit.barcode)

    // Accompanist Permissions
    implementation(libs.accompanist.permissions)

    // Outils de développement
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
