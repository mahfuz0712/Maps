plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Bump ONLY this when you release (tag the GitHub release with the same number, e.g. v1.0.1)
val metadata = groovy.json.JsonSlurper().parse(file("../metadata.json")) as Map<*, *>
val appVersionName = metadata["version"] as String
require(Regex("^\\d+\\.\\d+\\.\\d+$").matches(appVersionName)) { "metadata.json version must use MAJOR.MINOR.PATCH" }

android {
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("RELEASE_KEYSTORE_PATH") ?: "missing-release.keystore")
            storePassword = System.getenv("RELEASE_STORE_PASSWORD") ?: ""
            keyAlias = System.getenv("RELEASE_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("RELEASE_KEY_PASSWORD") ?: ""
        }
    }
    namespace = "com.mux.android.maps"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mux.android.maps"
        minSdk = 21          // Android 5.0 Lollipop
        targetSdk = 34
        versionName = appVersionName
        versionCode = appVersionName.split(".").let { it[0].toInt() * 10000 + it[1].toInt() * 100 + it[2].toInt() }
    }

    // Same debug key on every CI build, so a new APK installs over the old one as an update
    val ks = file("debug.keystore")
    if (ks.exists()) {
        signingConfigs {
            getByName("debug") {
                storeFile = ks
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
isMinifyEnabled = false
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    // OpenStreetMap map view (no Google services). Tiles, overlays and the offline tile cache.
    implementation("org.osmdroid:osmdroid-android:6.1.18")
}
