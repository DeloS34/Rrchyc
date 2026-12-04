package app.scriptly.engine

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.*
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.LocationManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.CalendarContract
import app.scriptly.domain.ScriptRepository
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class AndroidBridge(
    private val ctx: Context,
    private val repo: ScriptRepository,
    private val onLog: (String) -> Unit,
    private val onWidget: (String) -> Unit,
) : NativeBridge {

    private fun err(m: String) = JSONObject().put("error", m).toString()
    private fun granted(p: String) = ctx.checkSelfPermission(p) == PackageManager.PERMISSION_GRANTED

    override fun log(msg: String) = onLog(msg)
    override fun setWidget(json: String) = onWidget(json)

    override fun httpRequest(url: String, method: String, headersJson: String, body: String): String = try {
        val c = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method; connectTimeout = 15_000; readTimeout = 15_000
            val h = JSONObject(headersJson); h.keys().forEach { setRequestProperty(it, h.getString(it)) }
            if (body.isNotEmpty()) { doOutput = true; outputStream.use { it.write(body.toByteArray()) } }
        }
        val code = c.responseCode
        val text = (if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
        JSONObject().put("status", code).put("body", text).toString()
    } catch (e: Exception) { JSONObject().put("status", 0).put("body", "").put("error", e.message).toString() }

    override fun deviceInfo(): String {
        val b = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
        val scale = b?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val st = b?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val night = ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        return JSONObject()
            .put("model", Build.MODEL).put("systemVersion", Build.VERSION.RELEASE)
            .put("battery", level.toDouble() / scale)
            .put("charging", st == BatteryManager.BATTERY_STATUS_CHARGING || st == BatteryManager.BATTERY_STATUS_FULL)
            .put("dark", night).put("locale", Locale.getDefault().toLanguageTag()).toString()
    }

    override fun clipboardGet(): String =
        ctx.getSystemService(ClipboardManager::class.java).primaryClip?.getItemAt(0)?.text?.toString().orEmpty()

    override fun clipboardSet(text: String) {
        ctx.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("scriptly", text))
    }

    override fun notify(title: String, body: String) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("scripts", "Scripts", NotificationManager.IMPORTANCE_DEFAULT))
        nm.notify(System.currentTimeMillis().toInt(), Notification.Builder(ctx, "scripts")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(body).build())
    }

    @SuppressLint("MissingPermission")
    override fun location(): String {
        if (!granted(Manifest.permission.ACCESS_COARSE_LOCATION)) return err("location permission not granted")
        val lm = ctx.getSystemService(LocationManager::class.java)
        val l = lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
            ?: return err("no location available")
        return JSONObject().put("latitude", l.latitude).put("longitude", l.longitude).toString()
    }

    override fun calendarEvents(fromMs: Double, toMs: Double): String {
        if (!granted(Manifest.permission.READ_CALENDAR)) return err("calendar permission not granted")
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon()
            .also { ContentUris.appendId(it, fromMs.toLong()); ContentUris.appendId(it, toMs.toLong()) }.build()
        val arr = JSONArray()
        ctx.contentResolver.query(uri, arrayOf("title", "begin", "end", "eventLocation"), null, null, "begin ASC")?.use { c ->
            while (c.moveToNext()) arr.put(JSONObject().put("title", c.getString(0) ?: "").put("start", c.getLong(1))
                .put("end", c.getLong(2)).put("location", c.getString(3) ?: ""))
        }
        return arr.toString()
    }

    private fun sandbox(n: String) = File(ctx.filesDir, "data").apply { mkdirs() }.let { File(it, n.replace(Regex("[/\\\\]"), "_")) }
    override fun readFile(name: String) = sandbox(name).takeIf { it.exists() }?.readText().orEmpty()
    override fun writeFile(name: String, content: String) { sandbox(name).writeText(content) }
    override fun readModule(name: String) = repo.readModule(name).orEmpty()

    override fun openUrl(url: String) {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
