package com.colombo.whattodo

import android.content.Context
import android.net.ConnectivityManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Run on a disposable device with networking disabled so test ads cannot fill. */
@RunWith(AndroidJUnit4::class)
class OfflineAddFindTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Test
    fun canSaveAndFindWhenAdsCannotLoad() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        assumeTrue("Run on a disposable device without a network connection",
            connectivity != null && connectivity.activeNetwork == null)
        context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
            .edit().putBoolean("first_launch", false).commit()
        val name = "Offline activity ${System.nanoTime()}"
        val add = context.getString(R.string.add_activity)
        val find = context.getString(R.string.find_activity)
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNodeWithText(add).performClick()
            compose.onNode(hasSetTextAction()).performTextInput(name)
            compose.onNodeWithText(context.getString(R.string.save_activity))
                .performScrollTo().performClick()

            // The Add screen closes after the save even when no interstitial can show.
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText(find).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText(find).performClick()
            compose.onNodeWithContentDescription(context.getString(R.string.collapse))
                .performScrollTo().performClick()

            // A missing banner must not prevent previously saved data appearing.
            compose.waitUntil(10_000) {
                compose.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText(name).assertIsDisplayed()
        }
    }
}
