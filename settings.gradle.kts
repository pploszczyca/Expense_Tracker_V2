pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.android.application" || requested.id.id == "com.android.library") {
                useModule("com.android.tools.build:gradle:9.5.3")
            }
        }
    }
}

listOf(
    ":app",
    ":domain",
    ":useCases",
    ":database",
    ":common:common-kotlin",
    ":common:common-ui",
    ":common:common-test",
    ":features:main",
    ":features:category-settings",
    ":features:expense-statistics",
    ":features:expense-form",
    ":features:settings",
    ":navigation:navigation-contract",
).forEach {
    include(it)
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Expense Tracker V2"
