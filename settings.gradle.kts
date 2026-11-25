pluginManagement {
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

rootProject.name = "PowerFastDownloader"

include(":core")
include(":model")
include(":downloads")
include(":discovery")
include(":browser")
include(":app")
include(":spikes")
include(":torrent")
include(":streams-core") // R1b: pure-JVM HLS/DASH parsing, DRM refusal, segment downloader
include(":streams")      // R1b: Android — StreamsApi, Media3 merge, quality picker
// Team R3 (desktop parity): pure-JVM feature packages, Kotlin stdlib only.
include(":r3-common")
include(":archive")
include(":links")
include(":grabber")
include(":rules")
