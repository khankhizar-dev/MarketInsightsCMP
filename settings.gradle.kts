pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS); repositories { google(); mavenCentral() } }
rootProject.name = "MarketInsightsCMP"
include(":composeApp", ":core:common", ":core:network", ":core:designsystem", ":domain", ":data", ":feature:market", ":feature:research", ":feature:execution")
