package app.scriptly.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.scriptly.domain.Script
import app.scriptly.domain.ScriptRepository
import app.scriptly.engine.ScriptRunner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.OutputStream

private const val TEMPLATE = "// New script\nconst w = new ListWidget();\nw.addText(\"Hello, Android!\");\nScript.setWidget(w);\n"

class ScriptsViewModel(private val repo: ScriptRepository) : ViewModel() {
    private val _scripts = MutableStateFlow(repo.list())
    val scripts: StateFlow<List<Script>> = _scripts
    fun refresh() { _scripts.value = repo.list() }
    fun create(): String {
        var i = 1; while (repo.get("Untitled $i") != null) i++
        return "Untitled $i".also { repo.save(Script(it, TEMPLATE, 0)); refresh() }
    }
    fun delete(name: String) { repo.delete(name); refresh() }
    fun import(name: String, text: String) { repo.importText(name, text); refresh() }
    fun export(out: OutputStream) = repo.exportZip(out)
}

class EditorViewModel(private val repo: ScriptRepository, private val runner: ScriptRunner, val name: String) : ViewModel() {
    var source by mutableStateOf(repo.get(name)?.source.orEmpty()); private set
    var output by mutableStateOf(""); private set
    var running by mutableStateOf(false); private set

    fun onChange(s: String) { source = s; repo.save(Script(name, s, 0)) }   // autosave

    fun run() {
        running = true
        viewModelScope.launch {
            val r = runner.run(Script(name, source, 0))
            output = buildString {
                if (r.output.isNotEmpty()) appendLine(r.output)
                r.error?.let { appendLine("⚠️ $it") }
                if (r.widgetJson != null) append("✓ Widget model built")
            }.ifEmpty { "Done" }
            running = false
        }
    }
}
