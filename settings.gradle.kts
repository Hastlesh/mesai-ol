// Mesai Ol — mesai ve maaş hesabı. Kotlin Multiplatform (Android + iOS), arayüz Compose Multiplatform
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "MesaiOl"
include(":composeApp")
