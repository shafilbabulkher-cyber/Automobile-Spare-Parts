// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Keep your alias for Android
    alias(libs.plugins.android.application) apply false

    // Explicitly set Kotlin to 2.1.0 to support Firebase BoM 33.9.0
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false

    alias(libs.plugins.google.gms.google.services) apply false
}