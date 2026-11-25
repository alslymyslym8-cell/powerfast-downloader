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
include(":protocols-core") // D-109: FTP/FTPS/SFTP/WebDAV engines + Metalink, pure JVM (Directive §4.2)
// R4 (D-105 placement): plug-ins and universal sources — pure JVM modules.
include(":plugins")      // plug-in manifest, signed data-only packages, permissions, hooks, event rules, sandbox broker
include(":extractors")   // generic + declarative extractors (JSON-LD, OpenGraph, HTML5, oEmbed, feeds, M3U), formats, playlists, subtitles, metadata
include(":cloud")        // OAuth 2.0 + PKCE, Drive/Dropbox/OneDrive adapters, tus/S3/Google resumable uploads, relay, sync safety, encrypted backup
include(":sources")      // research/open-data sources via official APIs; thunder, ed2k, IPFS, Gopher, Gemini text, NZB, yEnc parsers
include(":recording")    // live stream detection and RECORD workflows (Icecast recorder, RTSP/SDP analysis, RTMP detection)
include(":drmlab")       // authorized DRM test laboratory (Clear Key, own content and keys only) — JVM only, never a dependency of :app
