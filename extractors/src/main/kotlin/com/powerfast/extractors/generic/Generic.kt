package com.powerfast.extractors.generic

import com.powerfast.extractors.ExtractorRegistry

object GenericExtractors {
    /** The fallback chain, most precise first (B-0274). */
    fun registerAll(registry: ExtractorRegistry) {
        registry.register(FeedExtractor(), generic = true)
        registry.register(JsonLdExtractor(), generic = true)
        registry.register(OpenGraphExtractor(), generic = true)
        registry.register(Html5MediaExtractor(), generic = true)
        registry.register(OEmbedExtractor(), generic = true)
    }
}
