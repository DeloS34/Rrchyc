package app.scriptly.data

import android.content.Context
import app.scriptly.domain.Script
import app.scriptly.domain.ScriptRepository
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Scripts live as plain `.js` files in filesDir/scripts — easy to export, diff and back up. */
class FileScriptRepository(private val ctx: Context) : ScriptRepository {
    private val dir = File(ctx.filesDir, "scripts").apply { mkdirs() }
    private fun clean(n: String) = n.replace(Regex("[/\\\\:*?\"<>|]"), "_").trim().ifEmpty { "Untitled" }

    override fun list() = dir.listFiles { f -> f.extension == "js" }.orEmpty()
        .map { Script(it.nameWithoutExtension, it.readText(), it.lastModified()) }
        .sortedByDescending { it.modifiedAt }

    override fun get(name: String) = File(dir, "${clean(name)}.js").takeIf { it.exists() }
        ?.let { Script(name, it.readText(), it.lastModified()) }

    override fun save(script: Script) { File(dir, "${clean(script.name)}.js").writeText(script.source) }
    override fun delete(name: String) { File(dir, "${clean(name)}.js").delete() }

    /** `importModule("Foo")` resolves to script Foo.js (module.exports pattern). */
    override fun readModule(name: String) = get(name)?.source
    override fun importText(name: String, text: String) = save(Script(name, text, 0))

    override fun exportZip(out: OutputStream) = ZipOutputStream(out).use { z ->
        list().forEach { z.putNextEntry(ZipEntry("${it.name}.js")); z.write(it.source.toByteArray()); z.closeEntry() }
    }

    fun seedExamples() {
        if (list().isNotEmpty()) return
        ctx.assets.list("examples")?.forEach { f ->
            save(Script(f.removeSuffix(".js"), ctx.assets.open("examples/$f").bufferedReader().readText(), 0))
        }
    }
}
