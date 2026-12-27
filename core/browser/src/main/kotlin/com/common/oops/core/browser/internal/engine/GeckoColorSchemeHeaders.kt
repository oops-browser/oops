/*
 * Copyright 2026 Oops Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.common.oops.core.browser.internal.engine

import android.content.res.Configuration
import com.common.oops.core.model.data.DarkThemeConfig
import org.mozilla.geckoview.GeckoRuntimeSettings
import org.mozilla.geckoview.GeckoSession
import java.util.Collections

/**
 * Resolves the effective app color scheme and attaches the `Sec-CH-Prefers-Color-Scheme` client
 * hint header on HTTPS top-level navigations so servers render the matching theme on the first
 * response without waiting for client-side JavaScript or a follow-up cookie write.
 */
internal object GeckoColorSchemeHeaders {
    internal const val HEADER_PREFERS_COLOR_SCHEME = "Sec-CH-Prefers-Color-Scheme"
    internal const val VALUE_DARK = "dark"
    internal const val VALUE_LIGHT = "light"

    private val DARK_HEADERS: Map<String, String> =
        Collections.singletonMap(HEADER_PREFERS_COLOR_SCHEME, VALUE_DARK)
    private val LIGHT_HEADERS: Map<String, String> =
        Collections.singletonMap(HEADER_PREFERS_COLOR_SCHEME, VALUE_LIGHT)

    fun toGeckoColorScheme(darkThemeConfig: DarkThemeConfig): Int = when (darkThemeConfig) {
        DarkThemeConfig.FOLLOW_SYSTEM -> GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM
        DarkThemeConfig.LIGHT -> GeckoRuntimeSettings.COLOR_SCHEME_LIGHT
        DarkThemeConfig.DARK -> GeckoRuntimeSettings.COLOR_SCHEME_DARK
    }

    fun resolveEffectiveDarkTheme(
        preferredColorScheme: Int,
        systemUiMode: Int,
    ): Boolean = when (preferredColorScheme) {
        GeckoRuntimeSettings.COLOR_SCHEME_DARK -> true
        GeckoRuntimeSettings.COLOR_SCHEME_LIGHT -> false
        else -> (systemUiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    fun shouldAttachClientHint(url: String): Boolean = url.startsWith("https://", ignoreCase = true)

    fun headersFor(
        url: String,
        isDarkTheme: Boolean,
    ): Map<String, String>? {
        if (!shouldAttachClientHint(url)) return null
        return if (isDarkTheme) DARK_HEADERS else LIGHT_HEADERS
    }

    fun createLoader(
        url: String,
        isDarkTheme: Boolean,
        flags: Int = 0,
    ): GeckoSession.Loader {
        val loader = GeckoSession.Loader().uri(url)
        if (flags != 0) {
            loader.flags(flags)
        }
        val headers = headersFor(url = url, isDarkTheme = isDarkTheme)
        if (headers != null) {
            loader
                .additionalHeaders(headers)
                .headerFilter(GeckoSession.HEADER_FILTER_UNRESTRICTED_UNSAFE)
        }
        return loader
    }
}
