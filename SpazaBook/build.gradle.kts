plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.androidx.navigation.safeargs) apply false
    // KSP for Room annotation processing. Declaration pattern from:
// Android Developers, [s.a.]. Migrate from kapt to KSP. [online] Available at: <https://developer.android.com/build/migrate-to-ksp> [Accessed 27 October 2026].
    alias(libs.plugins.ksp) apply false
}
