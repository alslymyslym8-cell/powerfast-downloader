package com.powerfast.downloader.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.powerfast.downloader.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UpdateActivity : ComponentActivity() {
    private lateinit var column: LinearLayout
    private lateinit var feedback: TextView
    private lateinit var changeList: TextView
    private lateinit var installButton: Button
    private lateinit var downloadButton: Button
    private lateinit var checkButton: Button
    private var busy = false
    private var raw: String? = null
    private val release get() = raw?.let { runCatching { Release.parse(it) }.getOrNull() }

    private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val selected = release
        if (uri != null && selected != null) install { readApk(this, uri, selected) }
    }
    private fun install(load: suspend () -> java.io.File) = work {
        val apk = try { load() } catch (_: IllegalArgumentException) {
            feedback.setText(R.string.pf_wrong_apk)
            return@work
        }
        val content = FileProvider.getUriForFile(this, "$packageName.updates", apk)
        val request = Intent(Intent.ACTION_INSTALL_PACKAGE)
            .setDataAndType(content, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .putExtra(Intent.EXTRA_RETURN_RESULT, true)
        updatePrefs.edit().putBoolean("awaitingInstaller", true).apply()
        try { installer.launch(request) }
        catch (_: RuntimeException) { showRefusal() }
    }
    private val manifestPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) work {
            val manifest = withContext(Dispatchers.IO) { requireNotNull(contentResolver.openInputStream(uri)).use(::readManifest) }
            Release.parse(manifest)
            raw = manifest
            feedback.setText(R.string.pf_feed_loaded)
        }
    }
    private val installer = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            updatePrefs.edit().remove("awaitingInstaller").remove("refused").apply()
            feedback.setText(R.string.pf_installed)
        } else showRefusal()
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        raw = state?.getString("raw") ?: updatePrefs.getString("manifest", null)
        title = getString(R.string.pf_updates)
        column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val gap = (16 * resources.displayMetrics.density).toInt()
            setPadding(gap, gap, gap, gap)
        }
        setContentView(ScrollView(this).apply { addView(column) })
        val consent = CheckBox(this).apply {
            setText(R.string.pf_check_opt_in)
            isChecked = updatePrefs.getBoolean("enabled", false)
        }
        column.addView(consent)
        checkButton = button(R.string.pf_check_now) {
            work {
                checkRelease(this)
                raw = updatePrefs.getString("manifest", null)
                feedback.setText(R.string.pf_feed_loaded)
            }
        }
        consent.setOnCheckedChangeListener { box, enabled ->
            if (!UpdateCheckJob.enable(this, enabled)) {
                box.isChecked = false
                feedback.setText(R.string.pf_feed_failed)
            }
            refresh()
        }
        changeList = TextView(this)
        column.addView(changeList)
        button(R.string.pf_install_guide) { startActivity(Intent(this, UpdateHelpActivity::class.java)) }
        button(R.string.pf_releases) {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RELEASES))) }
            catch (_: RuntimeException) { feedback.text = RELEASES }
        }
        button(R.string.pf_pick_manifest) { if (!busy) manifestPicker.launch(arrayOf("*/*")) }
        downloadButton = button(R.string.pf_download_apk) {
            val selected = release
            if (selected != null && installerAllowed()) install { downloadApk(this, selected) }
        }
        installButton = button(R.string.pf_pick_apk) {
            if (installerAllowed()) picker.launch(arrayOf("*/*"))
        }
        feedback = TextView(this).apply {
            accessibilityLiveRegion = android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE
            text = state?.getCharSequence("feedback") ?: if (updatePrefs.getBoolean("refused", false))
                getString(R.string.pf_refused) else getString(R.string.pf_update_help)
        }
        column.addView(feedback)
        refresh()
    }

    private fun installerAllowed(): Boolean {
        if (packageManager.canRequestPackageInstalls()) return true
        feedback.setText(R.string.pf_install_help)
        try { startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName"))) }
        catch (_: RuntimeException) { feedback.setText(R.string.pf_install_help) }
        return false
    }

    private fun showRefusal() {
        if (!updatePrefs.getBoolean("awaitingInstaller", false)) return
        updatePrefs.edit().remove("awaitingInstaller").putBoolean("refused", true).apply()
        feedback.setText(R.string.pf_refused)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("update-help", getString(R.string.pf_updates), NotificationManager.IMPORTANCE_DEFAULT))
        val help = PendingIntent.getActivity(this, 0, Intent(this, UpdateHelpActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val notice = NotificationCompat.Builder(this, "update-help").setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(getString(R.string.pf_updates)).setContentText(getString(R.string.pf_refused))
            .setStyle(NotificationCompat.BigTextStyle().bigText(getString(R.string.pf_refused)))
            .setContentIntent(help).setAutoCancel(true).build()
        if (manager.areNotificationsEnabled()) manager.notify(0x504655, notice)
    }

    private fun work(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        refresh()
        lifecycleScope.launch {
            try { action() }
            catch (cancel: CancellationException) { throw cancel }
            catch (_: Exception) { feedback.setText(R.string.pf_feed_failed) }
            finally { busy = false; refresh() }
        }
    }

    private fun refresh() {
        val info = release
        checkButton.isEnabled = !busy && updatePrefs.getBoolean("enabled", false)
        val installed = packageManager.getPackageInfo(packageName, 0).version()
        installButton.isEnabled = !busy && info != null && info.version > installed
        downloadButton.isEnabled = installButton.isEnabled && updatePrefs.getBoolean("enabled", false)
        changeList.text = when {
            info == null -> getString(R.string.pf_no_manifest)
            info.version <= installed -> getString(R.string.pf_current)
            else -> getString(R.string.pf_changes, info.version, info.changes)
        }
    }

    private fun button(label: Int, action: () -> Unit): Button = Button(this).apply {
        setText(label)
        setOnClickListener { action() }
        column.addView(this)
    }

    override fun onSaveInstanceState(state: Bundle) {
        super.onSaveInstanceState(state)
        state.putString("raw", raw)
        state.putCharSequence("feedback", feedback.text)
    }
}
