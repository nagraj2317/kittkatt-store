plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.sachin.dailynote"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sachin.dailynote"
        minSdk = 26
        targetSdk = 34
        versionCode = 17
        versionName = "17"
    }

    signingConfigs {
        create("fixed") {
            storeFile = file("../keystore/dailynote.p12")
            storePassword = "dailynote"
            keyAlias = "dailynote"
            keyPassword = "dailynote"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("fixed")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("fixed")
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.documentfile:documentfile:1.0.1")
}
