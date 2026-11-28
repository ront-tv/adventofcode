pluginManagement {
    repositories {
        maven("https://plugins.gradle.org/m2")
        maven("https://repo1.maven.org/maven2/")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://repo1.maven.org/maven2/")
    }
}

rootProject.name = "adventofcode-kotlin-practice"
