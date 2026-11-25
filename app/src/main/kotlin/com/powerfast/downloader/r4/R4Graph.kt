package com.powerfast.downloader.r4

import com.powerfast.cloud.CloudAdapter
import com.powerfast.cloud.CloudConfig
import com.powerfast.cloud.CloudLink
import com.powerfast.cloud.CloudLinks
import com.powerfast.cloud.DropboxAdapter
import com.powerfast.cloud.GoogleDriveAdapter
import com.powerfast.cloud.OAuthClient
import com.powerfast.cloud.OneDriveAdapter
import com.powerfast.cloud.Providers
import com.powerfast.cloud.TokenStore
import com.powerfast.extractors.ExtractionContext
import com.powerfast.extractors.ExtractionTrace
import com.powerfast.extractors.ExtractorRegistry
import com.powerfast.extractors.declarative.DeclarativeExtractor
import com.powerfast.extractors.declarative.DeclarativeSpec
import com.powerfast.extractors.generic.GenericExtractors
import com.powerfast.plugins.InstalledPlugin
import com.powerfast.plugins.PluginKind
import com.powerfast.plugins.PluginRegistry
import com.powerfast.plugins.PluginState
import com.powerfast.plugins.TrustStore
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.recording.LiveAssessment
import com.powerfast.recording.LiveDetector

/**
 * The single seam between the UI and the R4 modules (plug-ins, extractors, cloud, sources, recording).
 * Nothing is active until [install] is called with the app's HTTP door (OkHttp through :core, so the
 * proxy and TLS rules of the download engine apply), the encrypted token store and the OAuth client IDs
 * from configuration. No Android classes here: this file is plain Kotlin and has JVM-level tests in the
 * modules it wires.
 */
object R4Graph {
    @Volatile var installed: Boolean = false
        private set

    lateinit var http: HttpFetcher
        private set
    lateinit var plugins: PluginRegistry
        private set
    lateinit var extractors: ExtractorRegistry
        private set
    lateinit var cloudConfig: CloudConfig
        private set
    private lateinit var tokens: TokenStore

    @Synchronized
    fun install(http: HttpFetcher, tokens: TokenStore, oauthConfig: Map<String, String>, trust: TrustStore = TrustStore()) {
        this.http = http
        this.tokens = tokens
        cloudConfig = CloudConfig(oauthConfig)
        plugins = PluginRegistry(trust)
        extractors = ExtractorRegistry().also { GenericExtractors.registerAll(it) }
        installed = true
    }

    /** Registers the declarative extractor of an installed, enabled plug-in; returns false when it has none or its spec is invalid. */
    fun activate(plugin: InstalledPlugin): Boolean {
        val m = plugin.manifest
        if (plugin.state != PluginState.ENABLED || m.kind != PluginKind.DECLARATIVE_EXTRACTOR || m.entry == null) return false
        val bytes = plugin.pkg.files[m.entry] ?: return false
        return try {
            val granted = plugins.grants.grantedHosts(m.id)
            extractors.register(DeclarativeExtractor(DeclarativeSpec.parse(String(bytes, Charsets.UTF_8)), m.hostPermissions.filter { it.raw in granted }))
            true
        } catch (e: Exception) {
            plugins.recordFailure(m.id, "bad-spec", e.javaClass.simpleName)
            false
        }
    }

    /** Page analysis for the add-download flow: site plug-ins first, then the generic fallback chain. */
    fun analysePage(url: String, acceptLanguage: String? = null): ExtractionTrace = extractors.extract(ExtractionContext(http, acceptLanguage = acceptLanguage), url)

    /** Is this link a live stream to RECORD rather than a file to download? */
    fun assessLive(url: String, responseHeaders: Map<String, String> = emptyMap()): LiveAssessment = LiveDetector.assess(url, responseHeaders)

    fun recogniseCloudLink(url: String): CloudLink? = CloudLinks.recognise(url)

    /** The adapter of a configured provider, or null when no OAuth client ID was supplied for it. */
    fun cloud(providerId: String): CloudAdapter? {
        val provider = Providers.ALL.firstOrNull { it.id == providerId } ?: return null
        if (!cloudConfig.isConfigured(provider)) return null
        val oauth = OAuthClient(provider, cloudConfig, http, tokens)
        return when (provider.id) {
            Providers.GOOGLE_DRIVE.id -> GoogleDriveAdapter(http, oauth)
            Providers.DROPBOX.id -> DropboxAdapter(http, oauth)
            Providers.ONEDRIVE.id -> OneDriveAdapter(http, oauth)
            else -> null
        }
    }

    fun oauth(providerId: String): OAuthClient? = Providers.ALL.firstOrNull { it.id == providerId && cloudConfig.isConfigured(it) }?.let { OAuthClient(it, cloudConfig, http, tokens) }
}
