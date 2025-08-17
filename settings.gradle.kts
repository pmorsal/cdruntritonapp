pluginManagement {
    repositories {
        google()
        mavenCentral() // Aquí está el SDK de PayPal
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CDRuntriton"
include(":app")



 