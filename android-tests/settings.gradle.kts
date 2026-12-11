// Test project for the Android Java code of the plugin. It is not part of the published plugin.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("https://nexus-https.handpoint.ninja/repository/maven-public/")
            // The same property names as src/android/pax.gradle.
            credentials {
                username = providers.gradleProperty("MAVEN_USER").orNull
                password = providers.gradleProperty("MAVEN_PASSWORD").orNull
            }
            // Ask this repository only for the SDK, so that no other request carries the login.
            content {
                includeGroupAndSubgroups("com.handpoint.api")
            }
        }
    }
}

rootProject.name = "android-tests"

// Test-only stand-ins for the Cordova classes. See cordova-stubs/build.gradle.kts.
include(":cordova-stubs")
