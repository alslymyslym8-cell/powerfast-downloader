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
include(":updater")      // Self-update (ADR-015): manifest, verification, PackageInstaller, UI
<<<<<<< HEAD
include(":parity")       // R2b: pure-JVM Android-market parity rules (capture, grabber, naming, lists, backup, ad-block filters)
=======
include(":protocols-core") // D-109: FTP/FTPS/SFTP/WebDAV engines + Metalink, pure JVM (Directive §4.2)
>>>>>>> main
