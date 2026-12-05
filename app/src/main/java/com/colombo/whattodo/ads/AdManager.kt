package com.colombo.whattodo.ads

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.colombo.whattodo.BuildConfig
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdManager(private val context: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false
    private val interstitialAdUnitId = if (BuildConfig.DEBUG) {
        "ca-app-pub-3940256099942544/1033173712"
    } else {
        "ca-app-pub-5545966595390113/6923248953"
    }
    private val bannerAdUnitId = if (BuildConfig.DEBUG) {
        "ca-app-pub-3940256099942544/6300978111"
    } else {
        "ca-app-pub-5545966595390113/7784612902"
    }

    init {
        MobileAds.initialize(context) {
            // The SDK's initialization callback is not guaranteed to be on the main thread.
            android.os.Handler(android.os.Looper.getMainLooper()).post { loadInterstitialAd() }
        }
    }

    private fun loadInterstitialAd() {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(
            context,
            interstitialAdUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    isLoadingInterstitial = false
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    isLoadingInterstitial = false
                }
            }
        )
    }

    // Both callers are on the main thread. An ad is optional and is never reused.
    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit) {
        val ad = interstitialAd
        if (ad == null || activity.isFinishing || activity.isDestroyed) {
            val mayRetry = !activity.isFinishing && !activity.isDestroyed
            continueAfterInterstitial(onFinished = onAdDismissed)
            if (mayRetry) loadInterstitialAd()
            return
        }
        interstitialAd = null
        continueAfterInterstitial(
            show = { finish ->
                ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                    override fun onAdDismissedFullScreenContent() = finish()
                    override fun onAdFailedToShowFullScreenContent(adError: AdError) = finish()
                }
                ad.show(activity)
            },
            onFinished = {
                onAdDismissed()
                loadInterstitialAd()
            }
        )
    }

    @Composable
    fun BannerAd(onAdLoaded: () -> Unit = {}) {
        val notifyLoaded = rememberUpdatedState(onAdLoaded)
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = bannerAdUnitId
                    adListener = object : AdListener() {
                        override fun onAdLoaded() = notifyLoaded.value()
                    }
                    loadAd(AdRequest.Builder().build())
                }
            },
            modifier = Modifier.fillMaxWidth(),
            onRelease = { it.destroy() }
        )
    }
}
