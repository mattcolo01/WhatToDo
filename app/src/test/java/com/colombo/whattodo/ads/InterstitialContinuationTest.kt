package com.colombo.whattodo.ads

import org.junit.Assert.assertEquals
import org.junit.Test

class InterstitialContinuationTest {
    @Test
    fun missingAdContinuesImmediately() {
        var count = 0
        continueAfterInterstitial { count++ }
        assertEquals(1, count)
    }

    @Test
    fun dismissalOrFailureCallbackContinuesExactlyOnce() {
        lateinit var onAdFinished: () -> Unit
        var count = 0
        continueAfterInterstitial(show = { onAdFinished = it }) { count++ }
        assertEquals(0, count)
        onAdFinished()
        onAdFinished()
        assertEquals(1, count)
    }

    @Test
    fun synchronousShowFailureStillContinues() {
        var count = 0
        continueAfterInterstitial(show = { error("Couldn't show ad") }) { count++ }
        assertEquals(1, count)
    }
}
