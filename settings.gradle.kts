rootProject.name = "SecureVault"

pluginManagement {
    repositories {
        google()
        maven { url = uri("https://maven.google.com") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        maven { url = uri("https://maven.google.com") }
        mavenCentral()
    }
}

include(":androidApp")
include(":shared")
include(":core:platform")
include(":core:storage")
include(":core:network")
include(":core:security")
