// Test-only stand-ins for the Cordova classes that the plugin calls. They are not part of the published plugin.
import com.android.build.api.dsl.LibraryExtension

plugins {
    id("com.android.library")
}

configure<LibraryExtension> {
    namespace = "org.apache.cordova.stubs"
    compileSdk = 35
    defaultConfig {
        minSdk = 22
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
