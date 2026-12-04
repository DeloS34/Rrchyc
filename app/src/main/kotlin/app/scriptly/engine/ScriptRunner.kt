package app.scriptly.engine

import android.content.Context
import app.cash.quickjs.QuickJs
import app.scriptly.domain.Script
import app.scriptly.domain.ScriptRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScriptRunner(private val ctx: Context, private val repo: ScriptRepository) {
    data class Result(val output: String, val widgetJson: String?, val error: String?)

    private val prelude by lazy { ctx.assets.open("runtime/scriptable.js").bufferedReader().readText() }

    suspend fun run(script: Script, inWidget: Boolean = false): Result = withContext(Dispatchers.Default) {
        val logs = StringBuilder()
        var widget: String? = null
        val bridge = AndroidBridge(ctx, repo, { logs.appendLine(it) }, { widget = it })
        val js = QuickJs.create()
        try {
            js.set("__native", NativeBridge::class.java, bridge)
            js.evaluate("globalThis.config = { runsInWidget: $inWidget, scriptName: ${org.json.JSONObject.quote(script.name)} };")
            js.evaluate(prelude, "scriptable.js")
            // Scripts run inside an async function => top-level `await` works like in Scriptable.
            js.evaluate("(async () => {\n${script.source}\n})().catch(e => console.error(String(e)));", "${script.name}.js")
            Result(logs.toString().trim(), widget, null)
        } catch (e: Exception) {
            Result(logs.toString().trim(), widget, e.message)
        } finally { js.close() }
    }
}
