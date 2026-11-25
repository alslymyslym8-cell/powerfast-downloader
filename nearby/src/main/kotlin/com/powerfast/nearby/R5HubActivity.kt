package com.powerfast.nearby

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.powerfast.innovations.common.MB
import com.powerfast.innovations.community.UpdateGate
import com.powerfast.innovations.datacost.OperatorMessage
import com.powerfast.innovations.insights.Harvester
import com.powerfast.innovations.insights.RuleParser
import com.powerfast.innovations.reliability.Expiry
import com.powerfast.innovations.reliability.LinkExpiry
import com.powerfast.innovations.share.Qr
import com.powerfast.innovations.share.ShareServer
import com.powerfast.innovations.trust.SpoofGuard
import com.powerfast.innovations.universal.IdentifierBox
import java.io.File
import java.time.LocalDate

/**
 * Team R5 entry screen: offline sharing with a QR code (N-028), phone-to-phone app hand-over and the check of
 * a received copy (N-106), and the zero-data paste tools (N-001, N-017, N-035, N-043, N-046).
 * Plain platform views (no androidx): Arabic by default, RTL-safe (start/end only), 48 dp targets, text for
 * everything the QR shows. The share runs only while this screen is open; nothing is installed or opened here.
 */
class R5HubActivity : Activity() {
    private var server: ShareServer? = null
    private var group: WifiDirectGroup? = null
    private val offered = ArrayList<Pair<File, String>>() // file, display name
    private var offerApp = false
    private var directInfo: WifiDirectGroup.Info? = null

    private lateinit var shareStatus: TextView
    private lateinit var shareQr: ImageView
    private lateinit var directStatus: TextView
    private lateinit var directQr: ImageView
    private lateinit var offeredCount: TextView
    private lateinit var startStop: Button
    private lateinit var toolsInput: EditText
    private lateinit var toolsOutput: TextView

    private fun dp(v: Int): Int = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), resources.displayMetrics).toInt()

    private fun text(resId: Int? = null, heading: Boolean = false): TextView = TextView(this).apply {
        if (resId != null) setText(resId)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, if (heading) 20f else 16f)
        textAlignment = View.TEXT_ALIGNMENT_VIEW_START
        setPadding(0, dp(8), 0, dp(8))
        setTextIsSelectable(!heading)
    }

    private fun button(resId: Int, onClick: () -> Unit): Button = Button(this).apply {
        setText(resId)
        setAllCaps(false)
        minHeight = dp(48)
        minimumHeight = dp(48)
        setOnClickListener { onClick() }
    }

    private fun qrView(): ImageView = ImageView(this).apply {
        contentDescription = getString(R.string.r5_qr_description)
        visibility = View.GONE
        adjustViewBounds = true
        layoutParams = LinearLayout.LayoutParams(dp(240), dp(240)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(8); bottomMargin = dp(8) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPaddingRelative(dp(16), dp(16), dp(16), dp(32)) }
        val wrap = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        fun add(v: View) { if (v.layoutParams == null) v.layoutParams = LinearLayout.LayoutParams(wrap); column.addView(v) }

        add(text(R.string.r5_share_heading, heading = true))
        add(text(R.string.r5_share_explain))
        add(button(R.string.r5_offer_files) { pick(REQ_FILES, multiple = true) })
        add(button(R.string.r5_offer_app) { offerApp = true; shareStatus.setText(R.string.r5_update_notice); refreshCount() })
        offeredCount = text(); add(offeredCount)
        startStop = button(R.string.r5_start_share) { if (server == null) startShare() else stopShare() }; add(startStop)
        shareStatus = text(R.string.r5_share_stopped); add(shareStatus)
        shareQr = qrView(); add(shareQr)
        add(button(R.string.r5_direct_link) { askDirectLink() })
        directStatus = text(); directStatus.visibility = View.GONE; add(directStatus)
        directQr = qrView(); add(directQr)

        add(text(R.string.r5_tools_heading, heading = true))
        add(text(R.string.r5_tools_explain))
        toolsInput = EditText(this).apply {
            setHint(R.string.r5_tools_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            minLines = 3; maxLines = 8; gravity = Gravity.TOP or Gravity.START; minHeight = dp(48)
        }
        add(toolsInput)
        add(button(R.string.r5_analyse) { toolsOutput.text = analyse(toolsInput.text.toString()) })
        add(button(R.string.r5_check_apk) { pick(REQ_APK, multiple = false) })
        toolsOutput = text(); add(toolsOutput)

        setContentView(ScrollView(this).apply { addView(column) })
        refreshCount()
        // Text shared from another app or passed by the host app lands in the paste tools.
        intent?.getStringExtra(Intent.EXTRA_TEXT)?.let { toolsInput.setText(it); toolsOutput.text = analyse(it) }
    }

    override fun onDestroy() {
        stopShare()
        group?.remove()
        super.onDestroy()
    }

    private fun refreshCount() { offeredCount.text = getString(R.string.r5_offered_count, offered.size + if (offerApp) 1 else 0) }

    private fun pick(request: Int, multiple: Boolean) {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
        if (multiple) i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        try { startActivityForResult(i, request) } catch (e: Exception) { toolsOutput.text = e.javaClass.simpleName }
    }

    @Deprecated("Deprecated in the platform; kept because this module uses no androidx")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data == null) return
        val uris = ArrayList<Uri>()
        data.data?.let { uris += it }
        data.clipData?.let { c -> for (k in 0 until c.itemCount) c.getItemAt(k).uri?.let { uris += it } }
        if (uris.isEmpty()) return
        if (requestCode == REQ_FILES) {
            shareStatus.setText(R.string.r5_preparing)
            Thread {
                val copies = uris.mapNotNull { copyToCache(it, "r5share") }
                runOnUiThread { offered += copies; refreshCount(); if (server != null) { stopShare(); startShare() } else shareStatus.setText(R.string.r5_share_stopped) }
            }.start()
        } else if (requestCode == REQ_APK) {
            toolsOutput.setText(R.string.r5_preparing)
            Thread {
                val copy = copyToCache(uris[0], "r5check")
                val message = if (copy == null) getString(R.string.r5_apk_refused, getString(R.string.r5_reason_not_an_app_package)) else checkApk(copy.first)
                copy?.first?.delete()
                runOnUiThread { toolsOutput.text = message }
            }.start()
        }
    }

    /** Copies a picked document into the app cache (the server reads plain files). Returns the file and its display name. */
    private fun copyToCache(uri: Uri, folder: String): Pair<File, String>? = try {
        var name = "file"
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c -> if (c.moveToFirst()) c.getString(0)?.let { name = it } }
        val shown = SpoofGuard.inspect(name).displayName.ifEmpty { "file" }
        val dir = File(cacheDir, folder).apply { mkdirs() }
        val target = File(dir, System.nanoTime().toString() + ".bin")
        val input = contentResolver.openInputStream(uri)
        if (input == null) null else { input.use { i -> target.outputStream().use { o -> i.copyTo(o) } }; target to shown }
    } catch (e: Exception) { null }

    private fun checkApk(apk: File): String {
        val installed = ApkFacts.installed(this) ?: return getString(R.string.r5_apk_refused, getString(R.string.r5_reason_not_an_app_package))
        return when (val v = UpdateGate.check(installed, ApkFacts.candidate(this, apk, null))) {
            is UpdateGate.Verdict.Acceptable -> getString(R.string.r5_apk_ok, v.fromVersion, v.toVersion)
            is UpdateGate.Verdict.Refused -> getString(R.string.r5_apk_refused, v.reasons.joinToString("، ") { getString(reasonText(it)) })
        }
    }

    private fun reasonText(r: UpdateGate.Refusal): Int = when (r) {
        UpdateGate.Refusal.NOT_AN_APP_PACKAGE -> R.string.r5_reason_not_an_app_package
        UpdateGate.Refusal.DIFFERENT_APP -> R.string.r5_reason_different_app
        UpdateGate.Refusal.FOREIGN_SIGNATURE -> R.string.r5_reason_foreign_signature
        UpdateGate.Refusal.DOWNGRADE -> R.string.r5_reason_downgrade
        UpdateGate.Refusal.SAME_VERSION -> R.string.r5_reason_same_version
        UpdateGate.Refusal.HASH_MISMATCH -> R.string.r5_reason_hash_mismatch
        UpdateGate.Refusal.UNSIGNED -> R.string.r5_reason_unsigned
    }

    // ---- offline share ----

    private fun startShare() {
        shareStatus.setText(R.string.r5_preparing)
        val files = ArrayList(offered)
        val withApp = offerApp
        Thread {
            val s = ShareServer(shelfTitle = "PowerFast")
            val error = try {
                for ((f, name) in files) s.offer(f, name)
                if (withApp) s.offer(ApkFacts.ownApk(this), "PowerFast-" + (ApkFacts.installed(this)?.versionCode ?: 0) + ".apk", mimeType = "application/vnd.android.package-archive", kind = "app-update")
                s.start()
                null
            } catch (e: Exception) { s.close(); e.javaClass.simpleName }
            runOnUiThread {
                if (isFinishing || isDestroyed) { s.close(); return@runOnUiThread }
                if (error != null) { shareStatus.text = error; return@runOnUiThread }
                server = s
                startStop.setText(R.string.r5_stop_share)
                showShare()
            }
        }.start()
    }

    private fun showShare() {
        val s = server ?: return
        val addresses = LocalLink.ipv4Addresses()
        if (addresses.isEmpty()) { shareStatus.setText(R.string.r5_no_address); shareQr.visibility = View.GONE; return }
        val urls = addresses.map { s.url(it.host) }
        shareStatus.text = getString(R.string.r5_share_running) + "\n" + urls.joinToString("\n") { "⁦$it⁩" } + "\n" + getString(R.string.r5_share_code, "⁦" + s.accessCode + "⁩")
        showQr(shareQr, urls[0])
    }

    private fun stopShare() {
        server?.close()
        server = null
        if (::startStop.isInitialized) { startStop.setText(R.string.r5_start_share); shareStatus.setText(R.string.r5_share_stopped); shareQr.visibility = View.GONE }
    }

    private fun showQr(view: ImageView, content: String) {
        try {
            val code = Qr.encode(content, levelM = true)
            val quiet = 4; val n = code.size + quiet * 2
            val bmp = Bitmap.createBitmap(n, n, Bitmap.Config.ARGB_8888)
            for (y in 0 until n) for (x in 0 until n) {
                val dark = x >= quiet && y >= quiet && x < n - quiet && y < n - quiet && code.modules[y - quiet][x - quiet]
                bmp.setPixel(x, y, if (dark) Color.BLACK else Color.WHITE)
            }
            view.setImageBitmap(Bitmap.createScaledBitmap(bmp, n * 8, n * 8, false))
            view.visibility = View.VISIBLE
        } catch (e: Qr.TooLongException) {
            view.visibility = View.GONE // the address is shown as text above
        }
    }

    // ---- direct link (Wi-Fi Direct, platform API) ----

    private fun askDirectLink() {
        val permission = LocalLink.wifiDirectPermission()
        if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) { createDirectLink(); return }
        // The reason is shown first; the system dialog follows (asked only now, never at launch).
        directStatus.visibility = View.VISIBLE
        directStatus.setText(R.string.r5_direct_reason)
        requestPermissions(arrayOf(permission), REQ_PERMISSION)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_PERMISSION && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) createDirectLink()
    }

    private fun createDirectLink() {
        val g = group ?: WifiDirectGroup(this).also { group = it }
        g.create { info, error ->
            if (isFinishing || isDestroyed) return@create
            directStatus.visibility = View.VISIBLE
            if (info == null) { directStatus.text = getString(R.string.r5_direct_failed, error ?: "?"); directQr.visibility = View.GONE; return@create }
            directInfo = info
            directStatus.text = getString(R.string.r5_direct_ready, "⁦" + info.networkName + "⁩", "⁦" + info.passphrase + "⁩")
            showQr(directQr, WifiDirectGroup.wifiQr(info))
            if (server != null) showShare()
        }
    }

    // ---- paste tools: pure logic, zero bytes ----

    private fun analyse(input: String): String {
        val textIn = input.trim()
        if (textIn.isEmpty()) return getString(R.string.r5_result_nothing)
        val out = StringBuilder()
        val now = System.currentTimeMillis() / 1000
        val harvest = Harvester.harvest(textIn)
        if (harvest.urls.isNotEmpty()) {
            out.append(getString(R.string.r5_result_links, harvest.urls.size)).append('\n')
            for (s in harvest.series) out.append(getString(R.string.r5_result_series, "⁦" + s.pattern.substringAfterLast('/') + "⁩", s.present.joinToString(","),
                if (s.missing.isEmpty()) getString(R.string.r5_result_none_missing) else s.missing.joinToString(","))).append('\n')
            for (u in harvest.urls.take(20)) {
                val shown = "⁦" + (if (u.length > 60) u.take(57) + "…" else u) + "⁩"
                when (val e = LinkExpiry.fromUrl(u)) {
                    is Expiry.Known -> { val left = e.atEpochSeconds - now
                        out.append(if (left > 0) getString(R.string.r5_result_expiry, left / 60, shown) else getString(R.string.r5_result_expired, shown)).append('\n') }
                    Expiry.Unknown -> out.append(getString(R.string.r5_result_expiry_unknown, shown)).append('\n')
                }
            }
        } else if (!textIn.contains(' ') && !textIn.contains('\n')) {
            val r = IdentifierBox.route(textIn)
            if (r.kind != IdentifierBox.Kind.UNKNOWN) out.append(getString(R.string.r5_result_identifier, r.kind.name, "⁦" + (r.target ?: r.resolver) + "⁩")).append('\n')
        }
        OperatorMessage.parse(textIn, LocalDate.now().toEpochDay())?.let { b ->
            out.append(getString(R.string.r5_result_balance, b.remainingBytes / MB)).append('\n')
            b.expiresAtEpochDay?.let { out.append(getString(R.string.r5_result_balance_expiry, LocalDate.ofEpochDay(it).toString())).append('\n') }
        }
        if (harvest.urls.isEmpty()) RuleParser.parse(textIn)?.let { out.append(getString(R.string.r5_result_rule, "⁦" + RuleParser.describe(it) + "⁩")).append('\n') }
        return if (out.isEmpty()) getString(R.string.r5_result_nothing) else out.toString().trimEnd()
    }

    companion object {
        private const val REQ_FILES = 51
        private const val REQ_APK = 52
        private const val REQ_PERMISSION = 53

        /** The host app opens the hub with this intent; [text] pre-fills the paste tools. */
        fun intent(context: Context, text: String? = null): Intent =
            Intent(context, R5HubActivity::class.java).apply { if (text != null) putExtra(Intent.EXTRA_TEXT, text) }
    }
}
