plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.gms.google-services")
    id("kotlin-kapt") // Required for Glide and newer SDKs
}

android {
    namespace = "com.example.automobilepartsapp"
    // Updated to SDK 36
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.automobilepartsapp"
        minSdk = 24
        targetSdk = 36 // Updated to SDK 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // SDK 36 and modern libraries work best with Java 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true // Recommended for modern SDK 36 projects
    }
}

dependencies {
    // --- Android & UI Core (SDK 36 Compatible) ---
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")

    // Enhanced Activity/Fragment support for Android 16
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    // --- Firebase (Updated BoM 33.10.0 for 2026 stability) ---
    implementation(platform("com.google.firebase:firebase-bom:33.10.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")
    implementation("com.google.firebase:firebase-storage")

    // --- Firebase UI & Play Services ---
    implementation("com.firebaseui:firebase-ui-auth:8.0.2")
    // Kept 20.7.0 to prevent the crash we discussed earlier
    implementation("com.google.android.gms:play-services-auth:20.7.0")

    // --- Image Loading (Glide) ---
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.androidx.activity)
    kapt("com.github.bumptech.glide:compiler:4.16.0") // Switched to kapt for Kotlin compatibility

    // --- Testing ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}

configurations.all {
    resolutionStrategy {
        force ("androidx.activity:activity:1.9.3")
        force ("androidx.activity:activity-ktx:1.9.3")
    }
}