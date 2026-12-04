package app.scriptly.domain

import java.io.OutputStream

data class Script(val name: String, val source: String, val modifiedAt: Long)

interface ScriptRepository {
    fun list(): List<Script>
    fun get(name: String): Script?
    fun save(script: Script)
    fun delete(name: String)
    fun readModule(name: String): String?
    fun importText(name: String, text: String)
    fun exportZip(out: OutputStream)
}
