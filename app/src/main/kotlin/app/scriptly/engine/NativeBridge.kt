package app.scriptly.engine

/**
 * Everything the JS runtime can call into. QuickJS binds Kotlin *interfaces*,
 * so the surface is kept to primitives/Strings (structured data travels as JSON).
 * The friendly Scriptable-like classes live in assets/runtime/scriptable.js.
 */
interface NativeBridge {
    fun log(msg: String)
    fun httpRequest(url: String, method: String, headersJson: String, body: String): String
    fun deviceInfo(): String
    fun clipboardGet(): String
    fun clipboardSet(text: String)
    fun notify(title: String, body: String)
    fun location(): String
    fun calendarEvents(fromMs: Double, toMs: Double): String
    fun readFile(name: String): String
    fun writeFile(name: String, content: String)
    fun readModule(name: String): String
    fun openUrl(url: String)
    fun setWidget(json: String)
}
