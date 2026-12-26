plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.countapp.sayac"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.countapp.sayac"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    val releaseKeyFile = rootProject.file("keystore.p12")
    val releaseStorePass = System.getenv("SIGNING_STORE_PASSWORD") ?: "countapp123"
    val releaseKeyAlias = System.getenv("SIGNING_KEY_ALIAS") ?: "countkey"
    val releaseKeyPass = System.getenv("SIGNING_KEY_PASSWORD") ?: releaseStorePass

    signingConfigs {
        create("release") {
            if (releaseKeyFile.exists()) {
                storeFile = releaseKeyFile
                storePassword = releaseStorePass
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPass
                storeType = "PKCS12"
            }
        }
    }

    buildTypes {
        release {
            signingConfig = if (releaseKeyFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    testImplementation("junit:junit:4.13.2")
}
