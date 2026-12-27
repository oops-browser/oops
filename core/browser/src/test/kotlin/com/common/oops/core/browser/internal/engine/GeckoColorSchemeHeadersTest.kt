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
import org.junit.Test
import org.mozilla.geckoview.GeckoRuntimeSettings
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GeckoColorSchemeHeadersTest {

    @Test
    fun `toGeckoColorScheme maps all DarkThemeConfig entries`() {
        assertEquals(
            GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM,
            GeckoColorSchemeHeaders.toGeckoColorScheme(DarkThemeConfig.FOLLOW_SYSTEM),
        )
        assertEquals(
            GeckoRuntimeSettings.COLOR_SCHEME_LIGHT,
            GeckoColorSchemeHeaders.toGeckoColorScheme(DarkThemeConfig.LIGHT),
        )
        assertEquals(
            GeckoRuntimeSettings.COLOR_SCHEME_DARK,
            GeckoColorSchemeHeaders.toGeckoColorScheme(DarkThemeConfig.DARK),
        )
    }

    @Test
    fun `resolveEffectiveDarkTheme honors explicit overrides and system night mode`() {
        assertTrue(
            GeckoColorSchemeHeaders.resolveEffectiveDarkTheme(
                preferredColorScheme = GeckoRuntimeSettings.COLOR_SCHEME_DARK,
                systemUiMode = Configuration.UI_MODE_NIGHT_NO,
            ),
        )
        assertFalse(
            GeckoColorSchemeHeaders.resolveEffectiveDarkTheme(
                preferredColorScheme = GeckoRuntimeSettings.COLOR_SCHEME_LIGHT,
                systemUiMode = Configuration.UI_MODE_NIGHT_YES,
            ),
        )
        assertTrue(
            GeckoColorSchemeHeaders.resolveEffectiveDarkTheme(
                preferredColorScheme = GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM,
                systemUiMode = Configuration.UI_MODE_NIGHT_YES,
            ),
        )
        assertFalse(
            GeckoColorSchemeHeaders.resolveEffectiveDarkTheme(
                preferredColorScheme = GeckoRuntimeSettings.COLOR_SCHEME_SYSTEM,
                systemUiMode = Configuration.UI_MODE_NIGHT_NO,
            ),
        )
    }

    @Test
    fun `headersFor attaches client hint only for https URLs and reuses singleton maps`() {
        val dark1 = GeckoColorSchemeHeaders.headersFor("https://www.google.com/search?q=test", isDarkTheme = true)
        val dark2 = GeckoColorSchemeHeaders.headersFor("HTTPS://example.com/", isDarkTheme = true)
        assertEquals(mapOf("Sec-CH-Prefers-Color-Scheme" to "dark"), dark1)
        assertTrue(dark1 === dark2)

        val light1 = GeckoColorSchemeHeaders.headersFor("https://www.google.com/search?q=test", isDarkTheme = false)
        val light2 = GeckoColorSchemeHeaders.headersFor("https://example.org/", isDarkTheme = false)
        assertEquals(mapOf("Sec-CH-Prefers-Color-Scheme" to "light"), light1)
        assertTrue(light1 === light2)

        assertNull(GeckoColorSchemeHeaders.headersFor("http://example.com/", isDarkTheme = true))
        assertNull(GeckoColorSchemeHeaders.headersFor("about:blank", isDarkTheme = true))
        assertNull(GeckoColorSchemeHeaders.headersFor("data:text/html,hi", isDarkTheme = false))
    }
}
