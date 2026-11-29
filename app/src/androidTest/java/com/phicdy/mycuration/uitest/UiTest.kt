package com.phicdy.mycuration.uitest

import android.app.Activity
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.uiautomator.UiDevice
import com.phicdy.mycuration.data.preference.PreferenceHelper
import com.phicdy.mycuration.deleteAll
import com.phicdy.mycuration.repository.Database
import com.squareup.spoon.Spoon
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import java.io.File

abstract class UiTest {

    internal fun setup(activity: Activity) {
        PreferenceHelper.setUp(activity)
        PreferenceHelper.setReviewed()
        deleteAllData()
    }

    internal open fun tearDown() {
        deleteAllData()
    }

    private fun deleteAllData() {
        val db = Database(
                AndroidSqliteDriver(
                        schema = Database.Schema,
                        context = ApplicationProvider.getApplicationContext(),
                        name = "rss_manage"
                )
        )
        deleteAll(db)
    }

    internal fun takeScreenshot(device: UiDevice) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.externalCacheDir, System.currentTimeMillis().toString() + ".png")
        device.takeScreenshot(file)
        try {
            Spoon.save(context, file)
        } catch (ignored: Exception) {
        }
    }

    internal fun takeScreenshot(device: UiDevice, fileName: String) {
        if (fileName.isBlank()) {
            takeScreenshot(device)
            return
        }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.externalCacheDir, "$fileName.png")
        device.takeScreenshot(file)
        try {
            Spoon.save(context, file)
        } catch (ignored: Exception) {
        }
    }
}
