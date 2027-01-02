package com.phicdy.mycuration.setting

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.phicdy.mycuration.feature.util.changeTheme
import com.phicdy.mycuration.license.LicenseActivity
import com.phicdy.mycuration.resource.MyCurationTheme
import com.phicdy.mycuration.tracker.TrackerHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException

@AndroidEntryPoint
class SettingActivity : AppCompatActivity() {

    private val viewModel: SettingViewModel by viewModels()

    private val importDatabaseLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) launchToCompletion { importDatabase(uri) }
        }

    private val exportDatabaseLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument(DATABASE_MIME_TYPE)) { uri ->
            if (uri != null) launchToCompletion { exportDatabase(uri) }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        viewModel.load()
        val actions = Actions()
        setContent {
            MyCurationTheme {
                val uiState by viewModel.uiState.collectAsState()
                uiState?.let {
                    SettingScreen(
                        uiState = it,
                        appVersion = BuildConfig.APP_VERSION_NAME,
                        gitLastCommit = if (BuildConfig.DEBUG) BuildConfig.GIT_LAST_COMMIT else null,
                        actions = actions,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        changeTheme()
    }

    /**
     * Runs [block] to the end even if the screen is closed or recreated. In particular, the app has
     * to be restarted after the database is replaced.
     */
    private fun launchToCompletion(block: suspend () -> Unit) {
        lifecycleScope.launch { withContext(NonCancellable) { block() } }
    }

    private suspend fun importDatabase(uri: Uri) {
        val inputStream = openStream { contentResolver.openInputStream(uri) }
        val isSucceeded = inputStream != null &&
                viewModel.importDatabase(getDatabasePath(DATABASE_NAME), inputStream)
        if (isSucceeded) restartApp() else showToast(R.string.import_db_fail)
    }

    private suspend fun exportDatabase(uri: Uri) {
        val outputStream = openStream { contentResolver.openOutputStream(uri, "wt") }
        val isSucceeded = outputStream != null &&
                viewModel.exportDatabase(getDatabasePath(DATABASE_NAME), outputStream)
        showToast(if (isSucceeded) R.string.export_db_succeed else R.string.export_db_fail)
    }

    private suspend fun <T> openStream(open: () -> T?): T? = withContext(Dispatchers.IO) {
        try {
            open()
        } catch (_: FileNotFoundException) {
            null
        } catch (_: SecurityException) {
            null
        }
    }

    /**
     * The imported database is loaded only when the database connection is opened again,
     * so restart the app process.
     */
    private fun restartApp() {
        val launchComponent = packageManager.getLaunchIntentForPackage(packageName)?.component ?: return
        applicationContext.startActivity(Intent.makeRestartActivityTask(launchComponent))
        Runtime.getRuntime().exit(0)
    }

    private fun showToast(@StringRes message: Int) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    private fun sendSettingEvent(@StringRes setting: Int, value: String) {
        TrackerHelper.sendSettingEvent(getString(setting), value)
    }

    private inner class Actions : SettingActions {

        override fun onNavigateUp() = finish()

        override fun onUpdateIntervalChange(hour: Int) {
            viewModel.setUpdateInterval(hour)
            sendSettingEvent(R.string.change_auto_update_interval, hour.toString())
        }

        override fun onLaunchTabChange(tab: Int) = viewModel.setLaunchTab(tab)

        override fun onAutoUpdateInMainUiChange(isEnabled: Boolean) {
            viewModel.setAutoUpdateInMainUi(isEnabled)
            sendSettingEvent(
                R.string.change_auto_update_in_main_ui_option,
                getString(if (isEnabled) R.string.auto_update_in_main_ui else R.string.not_auto_update_in_main_ui),
            )
        }

        override fun onThemeChange(theme: Int) {
            viewModel.setTheme(theme)
            changeTheme()
        }

        override fun onArticleSortChange(isNewArticleTop: Boolean) {
            viewModel.setNewArticleTop(isNewArticleTop)
            sendSettingEvent(
                R.string.change_aricle_sort,
                getString(if (isNewArticleTop) R.string.article_sort else R.string.not_article_sort),
            )
        }

        override fun onInternalBrowserChange(isInternal: Boolean) {
            viewModel.setInternalBrowser(isInternal)
            sendSettingEvent(
                R.string.change_browser_option,
                getString(if (isInternal) R.string.open_internal else R.string.not_open_internal),
            )
        }

        override fun onExternalBrowserAdjacentChange(isAdjacent: Boolean) =
            viewModel.setExternalBrowserAdjacent(isAdjacent)

        override fun onAllReadBehaviorChange(isAllReadBack: Boolean) {
            viewModel.setAllReadBack(isAllReadBack)
            sendSettingEvent(
                R.string.change_all_read_behavior,
                getString(if (isAllReadBack) R.string.all_read_back else R.string.all_read_not_back),
            )
        }

        override fun onSwipeDirectionChange(direction: Int) {
            viewModel.setSwipeDirection(direction)
            sendSettingEvent(
                R.string.change_swipe_direction,
                resources.getStringArray(R.array.swipe_direction_items)[direction],
            )
        }

        override fun onReviewClick() {
            TrackerHelper.sendButtonEvent(getString(R.string.tap_go_to_google_play_from_setting))
            try {
                startActivity(Intent(Intent.ACTION_VIEW, "market://details?id=$packageName".toUri()))
            } catch (_: ActivityNotFoundException) {
                // Google Play is not installed
            }
        }

        override fun onLicenseClick() {
            startActivity(Intent(this@SettingActivity, LicenseActivity::class.java))
        }

        // SQLite files have no standard MIME type, so allow every file
        override fun onImportDatabaseClick() = importDatabaseLauncher.launch(arrayOf("*/*"))

        override fun onExportDatabaseClick() = exportDatabaseLauncher.launch("$DATABASE_NAME.db")

        override fun onAddTestRssClick() = launchToCompletion { viewModel.addDebugRss() }

        override fun onDeleteAllArticlesClick() = launchToCompletion { viewModel.deleteAllArticles() }
    }

    private companion object {
        const val DATABASE_NAME = "rss_manage"
        const val DATABASE_MIME_TYPE = "application/octet-stream"
    }
}
