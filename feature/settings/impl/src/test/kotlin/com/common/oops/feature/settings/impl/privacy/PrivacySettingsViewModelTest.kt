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
package com.common.oops.feature.settings.impl.privacy

import com.common.oops.core.data.telemetry.TelemetryRepository
import com.common.oops.core.data.test.repository.TestUserDataRepository
import com.common.oops.core.model.data.CookieBannerMode
import com.common.oops.core.model.data.HttpsOnlyMode
import com.common.oops.core.model.data.TrackingProtectionLevel
import com.common.oops.core.model.telemetry.TelemetryChangeSource
import com.common.oops.core.testing.util.TestDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PrivacySettingsViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private class FakeTelemetryRepository : TelemetryRepository {
        val enabledFlow = MutableStateFlow(true)
        var lastSource: TelemetryChangeSource? = null

        override val sharingEnabled: Flow<Boolean> = enabledFlow
        override val pendingWorkSignal: Flow<Unit> = emptyFlow()

        override suspend fun setSharingEnabled(enabled: Boolean, source: TelemetryChangeSource) {
            lastSource = source
            enabledFlow.value = enabled
        }

        override suspend fun flush() = Unit
        override suspend fun clearQueue() = Unit
        override fun requestFlush() = Unit
        override suspend fun isUploadActive(): Boolean = false
        override suspend fun nextRetryDelayMs(): Long? = null
    }

    @Test
    fun `ad block, tracking protection, https only, cookie banners, gpc, screenshots, and usage data persist`() = runTest {
        val repository = TestUserDataRepository()
        val telemetryRepository = FakeTelemetryRepository()
        val viewModel = PrivacySettingsViewModel(repository, telemetryRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val initial = repository.userData.first()
        assertTrue(initial.adBlockEnabled)
        assertFalse(initial.blockPrivateScreenshotsEnabled)
        assertEquals(CookieBannerMode.REJECT_ALL, initial.cookieBannerModeNormal)
        assertEquals(CookieBannerMode.REJECT_ALL, initial.cookieBannerModePrivate)
        assertTrue(viewModel.uiState.value.shareUsageDataEnabled)

        viewModel.onToggleAdBlock(false)
        viewModel.onSelectTrackingProtectionLevel(TrackingProtectionLevel.STANDARD)
        viewModel.onSelectHttpsOnlyMode(HttpsOnlyMode.PRIVATE_TABS)
        viewModel.onToggleCookieBanners(false)
        viewModel.onToggleGlobalPrivacyControl(false)
        viewModel.onToggleBlockPrivateScreenshots(true)
        viewModel.onToggleShareUsageData(false)

        val updated = repository.userData.first()
        assertFalse(updated.adBlockEnabled)
        assertEquals(TrackingProtectionLevel.STANDARD, updated.trackingProtectionLevel)
        assertEquals(HttpsOnlyMode.PRIVATE_TABS, updated.httpsOnlyMode)
        assertEquals(CookieBannerMode.DISABLED, updated.cookieBannerModeNormal)
        assertEquals(CookieBannerMode.DISABLED, updated.cookieBannerModePrivate)
        assertFalse(updated.globalPrivacyControlEnabled)
        assertTrue(updated.blockPrivateScreenshotsEnabled)
        assertFalse(telemetryRepository.enabledFlow.value)
        assertEquals(TelemetryChangeSource.SETTINGS, telemetryRepository.lastSource)
        assertFalse(viewModel.uiState.value.shareUsageDataEnabled)

        viewModel.onToggleCookieBanners(true)
        val reEnabled = repository.userData.first()
        assertEquals(CookieBannerMode.REJECT_ALL, reEnabled.cookieBannerModeNormal)
        assertEquals(CookieBannerMode.REJECT_ALL, reEnabled.cookieBannerModePrivate)
    }
}
