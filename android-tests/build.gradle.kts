import com.android.build.api.dsl.LibraryExtension

plugins {
    id("com.android.library") version "9.2.1"
}

// Same SDK build as src/android/pax.gradle. Keep both in step.
val sdkVersion = "7.1015.0-RC.112-SNAPSHOT"

configure<LibraryExtension> {
    namespace = "com.handpoint.cordova.tests"
    compileSdk = 35
    defaultConfig {
        minSdk = 22
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    sourceSets.getByName("main") {
        // Only the classes that do not need Cordova. Add a folder here for each new class of this kind.
        java.directories.add("../src/android/com/handpoint/cordova/json")
    }
}

dependencies {
    implementation("com.google.code.gson:gson:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("com.handpoint.api:sdk:$sdkVersion") { isChanging = true }
    testImplementation("junit:junit:4.13.2")
}
