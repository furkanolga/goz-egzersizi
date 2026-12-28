plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.furkanolga.gozegzersizi"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.furkanolga.gozegzersizi"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Telefon ve tablete dogrudan kurulabilmesi icin gecerli imza kullanilir
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Sifir agir kutuphane: Saf Android SDK ile ~1.5 MB boyutunda ultra hafif APK
}
