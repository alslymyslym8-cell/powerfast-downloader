package com.powerfast.downloader.ui.theme

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.powerfast.downloader.R
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

/** C-0234. Keep Android's locale order whenever a supported language is present. */
internal fun supportedLocaleContext(context: Context): Context {
    val supported = context.resources.getXml(R.xml.locales_config).use { parser ->
        buildSet {
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                    val tag = parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")
                    if (tag != null) add(Locale.forLanguageTag(tag).language)
                }
            }
        }
    }
    val locales = context.resources.configuration.locales
    if ((0 until locales.size()).any { locales[it].language in supported }) return context
    // Unqualified resources are Arabic. English is the product fallback for an unsupported locale.
    val fallback = Configuration().apply { setLocales(LocaleList(Locale.ENGLISH)) }
    return context.createConfigurationContext(fallback)
}
