package com.phicdy.mycuration.license

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.phicdy.mycuration.resource.MyCurationTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LicenseScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `when back arrow is tapped then navigates up`() {
        var isNavigatedUp = false
        composeRule.setContent {
            MyCurationTheme { LicenseScreen(onNavigateUp = { isNavigatedUp = true }) }
        }

        composeRule.onNodeWithText(context.getString(R.string.license)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(context.getString(R.string.navigate_up)).performClick()

        assertThat(isNavigatedUp).isTrue()
    }
}
