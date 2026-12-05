package com.colombo.whattodo.ads

/** An absent, dismissed or failed ad must not hold or repeat the app action. */
internal fun continueAfterInterstitial(
    show: ((finish: () -> Unit) -> Unit)? = null,
    onFinished: () -> Unit,
) {
    var finished = false
    val finish: () -> Unit = {
        if (!finished) {
            finished = true
            onFinished()
        }
    }
    if (show == null) {
        finish()
    } else {
        try {
            show(finish)
        } catch (error: RuntimeException) {
            if (finished) throw error
            finish()
        }
    }
}
