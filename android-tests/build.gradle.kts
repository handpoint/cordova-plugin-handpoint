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
val cordovaVersion = "15.1.0"
val slf4jVersion = paxVersion("""slf4j-android:([^'"]+)""")
val privateopsVersion = paxVersion("""com\.handpoint\.api:privateops:([^'"]+)""")
val applicationproviderVersion = paxVersion("""com\.handpoint\.api:applicationprovider:([^'"]+)""")

configure<LibraryExtension> {
    namespace = "com.handpoint.cordova.tests"
    compileSdk = 35
    defaultConfig {
        minSdk = 24 // the minimum of the Cordova framework library
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes.getByName("debug") {
        // JaCoCo report: ./gradlew createDebugUnitTestCoverageReport
        enableUnitTestCoverage = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
    sourceSets.getByName("main") {
        // All the Java code of the plugin, so that the coverage report counts every class.
        java.directories.add("../src/android")
    }
}

// plugin.xml does not list these two files, so the plugin never ships them. They do not compile.
tasks.withType<JavaCompile>().configureEach {
    exclude("**/sim/SimOperation.java", "**/sim/SimOperationFactory.java")
}

// A dependency of the SDK brings an Android 4.0 stub jar. It hides the android.jar of the test setup,
// so a call to android.util.Log would throw "Stub!" instead of returning a default value.
configurations.all {
    exclude(group = "com.google.android", module = "android")
}

// Gson reads the Device class with reflection, and that class holds a Charset. Android allows this.
// A JDK 17 test process needs these openings.
tasks.withType<Test>().configureEach {
    jvmArgs(
        "--add-opens=java.base/java.nio.charset=ALL-UNNAMED",
        "--add-opens=java.base/sun.nio.cs=ALL-UNNAMED",
    )
}

dependencies {
    implementation("com.google.code.gson:gson:2.8.5")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:$kotlinxVersion")
    implementation("org.slf4j:slf4j-android:$slf4jVersion")
    implementation("com.handpoint.api:sdk:$sdkVersion") { isChanging = true }
    implementation("com.handpoint.api:privateops:$sdkVersion") { isChanging = true }
    implementation("com.handpoint.api:applicationprovider:$sdkVersion") { isChanging = true }
    // The host app provides Cordova. The version is the cordova-android of the app (hipos-app, 15.x).
    compileOnly("org.apache.cordova:framework:$cordovaVersion")
    testImplementation("org.apache.cordova:framework:$cordovaVersion")
    testImplementation("junit:junit:4.13.2")
    // The real org.json, because the one in android.jar returns default values under isReturnDefaultValues.
    testImplementation("org.json:json:20231013")
    // A fake of the SDK interface Hapi, which has too many methods for a hand-written fake.
    testImplementation("org.mockito:mockito-core:5.25.0")
}
