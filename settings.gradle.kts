pluginManagement {
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
    }
}

rootProject.name = "Kalc"
include(":app")

// Kraft Foundation — the shared design system, the core utilities, and the standard that
// says how both are to be used. Local composite build, no publishing.
// See github.com/kedharsairam/kraft-foundation.
//
// The fourth app to move. Spacing, type, radius, motion and touch targets come from here;
// the accent, the three-way theme system, and the calculator's own display scales stay local.
includeBuild("../kraft-foundation") {
    dependencySubstitution {
        substitute(module("com.kraft:kraft-ui")).using(project(":kraft-ui"))
        substitute(module("com.kraft:kraft-core")).using(project(":kraft-core"))
    }
}
