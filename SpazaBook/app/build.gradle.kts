plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.services)
    alias(libs.plugins.androidx.navigation.safeargs)
    // KSP for Room annotation processing. Setup adapted from:
// Android Developers, [s.a.]. Migrate from kapt to KSP. [online] Available at: <https://developer.android.com/build/migrate-to-ksp> [Accessed 27 October 2026].
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.spazabook"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.spazabook"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Shared signing key committed to the repo so every build — each teammate's,
    // and the marker's — has the one fingerprint registered in Firebase.
    signingConfigs {
        create("shared") {
            storeFile = file("../keystore/spazabook.jks")
            storePassword = "spazabook"
            keyAlias = "key0"
            keyPassword = "spazabook"
        }
    }
    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("shared")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("shared")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    //for biometric auth
    implementation("androidx.biometric:biometric:1.2.0-alpha05")

    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp
    implementation("com.squareup.okhttp3:logging-interceptor:5.0.0-alpha.11")

    // Google Sign-In
    implementation("com.google.android.gms:play-services-auth:21.2.0")

    // Firebase Auth
    implementation("com.google.firebase:firebase-auth:24.2.0")

    // Tasks API
    implementation("com.google.android.gms:play-services-tasks:18.4.1")

    // Kotlin Standard Library
    implementation("org.jetbrains.kotlin:kotlin-stdlib")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.navigation:navigation-fragment-ktx:2.8.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.8.5")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    // Room (offline cache + sync). Setup adapted from:
// Android Developers, [s.a.]. Migrate from kapt to KSP. [online] Available at: <https://developer.android.com/build/migrate-to-ksp> [Accessed 27 October 2026].
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    testImplementation(libs.mockk)
}
