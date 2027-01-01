pluginManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/") // Google's copy of Maven Central, which often answers CI with 429
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/") // Google's copy of Maven Central, which often answers CI with 429
        mavenCentral()
        maven("https://jitpack.io") {
            content { includeGroup("com.github.adaptech-cz.Tesseract4Android") }
            metadataSources { artifact() }
        }
        ivy("https://raw.githubusercontent.com/tesseract-ocr/tessdata_fast/87416418657359cb625c412a48b6e1d6d41c29bd/") {
            content { includeGroup("tessdata") }
            patternLayout { artifact("[artifact].[ext]") }
            metadataSources { artifact() }
        }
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
include(":protocols-core") // D-109: FTP/FTPS/SFTP/WebDAV engines + Metalink, pure JVM (Directive §4.2)
include(":media-core")   // D-109 / Directive §10: pure-JVM container inspection, subtitle conversion, container policy
include(":media")        // D-109 / Directive §10: Android — MediaApi (Media3 Transformer, MediaMuxer, MediaCodec), media info sheet, convert dialog
include(":mdm-bridge")    // Client for the Mister Download Manager engine (automation API over loopback), pure JVM
include(":mdm-engine")    // The MDM engine as a native library (libpfmdm.so) + MdmNative
include(":mdm")           // The MDM engine in the app: engine host (lifetime, polling) + MdmScreen
