import java.util.Properties

plugins {
    id("com.android.application")
    kotlin("android")
    kotlin("plugin.compose")
}

// Yayın (Play Store) imzası: proje kök klasöründeki keystore.properties dosyasından okunur.
// Bu dosya ve .jks anahtarı ASLA paylaşılmamalı / git'e eklenmemeli.
val imzaDosyasi = rootProject.file("keystore.properties")
val imzaAyarlari = Properties().apply {
    if (imzaDosyasi.exists()) imzaDosyasi.inputStream().use { load(it) }
}

android {
    namespace = "com.ozbereketbal.uygulama"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.ozbereketbal.uygulama"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1.0"
    }

    signingConfigs {
        // Deneme (debug) sürümü her bilgisayarda/bulutta aynı anahtarla imzalansın ki
        // yeni APK eskisinin üstüne kurulabilsin.
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (imzaDosyasi.exists()) {
            create("yayin") {
                storeFile = rootProject.file(imzaAyarlari.getProperty("storeFile"))
                storePassword = imzaAyarlari.getProperty("storePassword")
                keyAlias = imzaAyarlari.getProperty("keyAlias")
                keyPassword = imzaAyarlari.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Kodu küçültür ve kullanılmayan kaynakları atar: ~17 MB -> birkaç MB
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            if (imzaDosyasi.exists()) {
                signingConfig = signingConfigs.getByName("yayin")
            }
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

dependencies {
    implementation(project(":shared"))

    val composeBom = platform("androidx.compose:compose-bom:2024.11.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
