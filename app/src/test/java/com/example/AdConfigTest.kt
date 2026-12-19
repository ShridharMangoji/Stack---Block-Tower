package com.example

import com.example.game.AdConfig
import com.example.game.InterstitialFrequencyPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdConfigTest {
    @Test
    fun debugBuild_usesOfficialGoogleTestUnitIds() {
        assertEquals(AdConfig.TEST_BANNER, AdConfig.bannerUnitId(isDebug = true))
        assertEquals(AdConfig.TEST_APP_OPEN, AdConfig.appOpenUnitId(isDebug = true))
        assertEquals(AdConfig.TEST_INTERSTITIAL, AdConfig.interstitialUnitId(isDebug = true))
        assertEquals(AdConfig.TEST_REWARDED_INTERSTITIAL, AdConfig.rewardedInterstitialUnitId(isDebug = true))
        assertEquals(AdConfig.TEST_REWARDED, AdConfig.rewardedUnitId(isDebug = true))
    }

    @Test
    fun releaseBuild_usesConfiguredProductionAdMobIds() {
        assertEquals("ca-app-pub-6160291948538914~4479504624", AdConfig.APP_ID)
        assertEquals("ca-app-pub-6160291948538914/2009932575", AdConfig.bannerUnitId(isDebug = false))
        assertEquals("ca-app-pub-6160291948538914/9696850904", AdConfig.appOpenUnitId(isDebug = false))
        assertEquals("ca-app-pub-6160291948538914/6133010418", AdConfig.interstitialUnitId(isDebug = false))
        assertEquals("ca-app-pub-6160291948538914/7254520390", AdConfig.rewardedInterstitialUnitId(isDebug = false))
        assertEquals("ca-app-pub-6160291948538914/4287932931", AdConfig.rewardedUnitId(isDebug = false))
    }

    @Test
    fun interstitialFrequencyPolicy_respectsSessionCountAndCooldown() {
        val policy = InterstitialFrequencyPolicy(minGamesBetweenAds = 3, cooldownMs = 90_000L)

        policy.recordSessionEnded()
        assertFalse(policy.shouldShow(nowMs = 1_000L))
        policy.recordSessionEnded()
        assertFalse(policy.shouldShow(nowMs = 2_000L))
        policy.recordSessionEnded()
        assertTrue(policy.shouldShow(nowMs = 3_000L))

        policy.markShown(nowMs = 3_000L)
        repeat(3) { policy.recordSessionEnded() }
        // Still inside 90s cooldown
        assertFalse(policy.shouldShow(nowMs = 40_000L))
        // After cooldown expires
        assertTrue(policy.shouldShow(nowMs = 94_000L))
    }
}
