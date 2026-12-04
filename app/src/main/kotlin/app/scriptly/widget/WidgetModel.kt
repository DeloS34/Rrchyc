package app.scriptly.widget

import android.content.Context
import android.graphics.Color
import org.json.JSONArray
import org.json.JSONObject

sealed interface WNode
data class WText(val text: String, val color: Int, val size: Float, val bold: Boolean) : WNode
data class WSpacer(val length: Float) : WNode          // < 0 == flexible
data class WStack(val horizontal: Boolean, val items: List<WNode>) : WNode

data class WidgetModel(val bg: Int, val items: List<WNode>, val refreshMinutes: Int) {
    companion object {
        fun parse(json: String?): WidgetModel = try {
            val o = JSONObject(json!!)
            WidgetModel(Color.parseColor(o.optString("bg", "#1C1C1E")), nodes(o.getJSONArray("items")), o.optInt("refresh", 15))
        } catch (e: Exception) {
            WidgetModel(0xFF1C1C1E.toInt(), listOf(WText("Loading…", 0xFFFFFFFF.toInt(), 13f, false)), 15)
        }

        private fun nodes(a: JSONArray): List<WNode> = (0 until a.length()).map { node(a.getJSONObject(it)) }
        private fun node(o: JSONObject): WNode = when (o.getString("type")) {
            "text" -> WText(o.getString("text"), Color.parseColor(o.optString("color", "#FFFFFF")),
                o.optDouble("size", 14.0).toFloat(), o.optBoolean("bold"))
            "spacer" -> WSpacer(o.optDouble("length", -1.0).toFloat())
            else -> WStack(o.optBoolean("horizontal"), nodes(o.getJSONArray("items")))
        }

        fun errorJson(msg: String): String = JSONObject().put("bg", "#1C1C1E").put("items", JSONArray().put(
            JSONObject().put("type", "text").put("text", msg.take(300)).put("color", "#FF453A").put("size", 12).put("bold", false))).toString()
    }
}

/** appWidgetId -> script name + last rendered model. */
object WidgetStore {
    private fun p(c: Context) = c.getSharedPreferences("widgets", Context.MODE_PRIVATE)
    fun setScript(c: Context, id: Int, name: String) = p(c).edit().putString("script_$id", name).apply()
    fun script(c: Context, id: Int) = p(c).getString("script_$id", null)
    fun setModel(c: Context, id: Int, json: String) = p(c).edit().putString("model_$id", json).apply()
    fun model(c: Context, id: Int) = p(c).getString("model_$id", null)
    fun clear(c: Context, id: Int) = p(c).edit().remove("script_$id").remove("model_$id").apply()
}
