plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("org.jetbrains.kotlin.plugin.compose")
}

// Signing: if KEYSTORE_PATH is set (GitHub secrets), release is signed with it.
// Otherwise the release build falls back to the debug key so the APK is still installable.
val hasReleaseKey = System.getenv("KEYSTORE_PATH") != null

android {
  namespace = "com.mansibit.hafezi"
  compileSdk = 35

  defaultConfig {
    applicationId = "com.mansibit.hafezi"
    minSdk = 26
    targetSdk = 35
    versionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 16
    versionName = "3.0"
  }

  signingConfigs {
    create("release") {
      if (hasReleaseKey) {
        storeFile = file(System.getenv("KEYSTORE_PATH"))
        storePassword = System.getenv("STORE_PASSWORD")
        keyAlias = System.getenv("KEY_ALIAS")
        keyPassword = System.getenv("KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      signingConfig = if (hasReleaseKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
    }
    debug {
      applicationIdSuffix = ".debug"
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }
}

dependencies {
  implementation(platform("androidx.compose:compose-bom:2024.10.01"))
  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-graphics")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-extended")
  implementation("androidx.activity:activity-compose:1.9.3")
  implementation("androidx.core:core-ktx:1.13.1")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
  implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
  implementation("androidx.navigation:navigation-compose:2.8.4")
  implementation("androidx.media3:media3-exoplayer:1.4.1")
  implementation("androidx.media3:media3-common:1.4.1")
  implementation("androidx.media3:media3-session:1.4.1")
  debugImplementation("androidx.compose.ui:ui-tooling")
}
