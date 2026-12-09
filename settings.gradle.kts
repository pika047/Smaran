pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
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

rootProject.name = "Smaran"

include(":app")
include(":core:model")
include(":core:domain")
include(":core:data")
include(":core:security")
include(":core:ui")
include(":core:reminders")
include(":core:calendar")
include(":core:drive")
include(":feature:today")
include(":feature:notes")
include(":feature:upcoming")
include(":feature:occasions")
include(":feature:notebook")
include(":feature:backup")
include(":feature:settings")
