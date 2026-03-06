pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Google AI Edge SDK (Gemini Nano on-device)
        maven {
            url = uri("https://storage.googleapis.com/android_model_stubs/releases/")
            content {
                includeGroupByRegex("com\\.google\\.ai\\.edge.*")
            }
        }
    }
}

rootProject.name = "ConstatValidator"
include(":app")
