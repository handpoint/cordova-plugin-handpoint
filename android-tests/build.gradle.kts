import com.android.build.api.dsl.LibraryExtension

plugins {
    id("com.android.library") version "9.2.1"
}

// The versions come from src/android/pax.gradle, so that the tests run against what the plugin ships.
// Use -PsdkVersion=<version> to test another SDK build, for example if the pinned build is not on Nexus.
val paxGradle = file("../src/android/pax.gradle").readText()
fun paxVersion(pattern: String): String =
    Regex(pattern).find(paxGradle)?.groupValues?.get(1) ?: error("pax.gradle has no match for $pattern")
val sdkVersion = providers.gradleProperty("sdkVersion").orNull
    ?: paxVersion("""com\.handpoint\.api:sdk:([^'"]+)""")
val kotlinxVersion = paxVersion("""kotlinx-serialization-json:([^'"]+)""")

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
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinxVersion")
    implementation("com.handpoint.api:sdk:$sdkVersion") { isChanging = true }
    testImplementation("junit:junit:4.13.2")
}
