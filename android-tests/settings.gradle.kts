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
            url = uri("http://nexus.handpoint.ninja:8081/repository/maven-public/")
            // The Nexus of Handpoint has no HTTPS address yet. src/android/pax.gradle uses the same address.
            isAllowInsecureProtocol = true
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
