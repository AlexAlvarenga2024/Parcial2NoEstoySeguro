plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services") // 🔥 Plugin de Firebase
}

android {
    namespace = "sv.edu.ues.dam135.parcialdam235"
    compileSdk = 36

    defaultConfig {
        applicationId = "sv.edu.ues.dam135.parcialdam235"
        minSdk = 26
        targetSdk = 36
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
}

dependencies {
    // 🔥 Firebase BOM (controla las versiones de Firebase automáticamente)
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))

    // 🔹 Firebase core
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")

    // 🌍 Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")

    // 🎨 Material Design
    implementation("com.google.android.material:material:1.12.0")

    // ⚙️ AndroidX
    implementation(libs.appcompat)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
}
