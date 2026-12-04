package app.scriptly.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.scriptly.ScriptlyApp
import app.scriptly.engine.ScriptRunner
import app.scriptly.ui.editor.ApiCatalog
import app.scriptly.ui.editor.JsHighlighter

@Composable
fun EditorScreen(name: String, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val app = ScriptlyApp.instance
    val vm: EditorViewModel = viewModel(key = name, factory = viewModelFactory {
        initializer { EditorViewModel(app.repo, ScriptRunner(app, app.repo), name) }
    })
    var tfv by remember { mutableStateOf(TextFieldValue(vm.source)) }
    val dark = isSystemInDarkTheme()
    val cs = MaterialTheme.colorScheme

    val before = tfv.text.take(tfv.selection.start)
    val word = Regex("[A-Za-z_.]+$").find(before)?.value.orEmpty()
    val suggestions = if (word.length >= 2) ApiCatalog.names.filter { it.startsWith(word, true) && it != word }.take(8) else emptyList()

    fun insert(s: String, replace: Int = 0) {
        val start = tfv.selection.start - replace
        val t = tfv.text.substring(0, start) + s + tfv.text.substring(tfv.selection.end)
        tfv = TextFieldValue(t, TextRange(start + s.length)); vm.onChange(t)
    }

    Column(Modifier.fillMaxSize().background(cs.background).statusBarsPadding().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onBack) { Text("‹ Back", fontSize = 17.sp) }
            Text(name, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1)
            TextButton({
                ctx.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TITLE, "$name.js").putExtra(Intent.EXTRA_TEXT, vm.source), "Share script"))
            }) { Text("Share") }
            Button({ vm.run() }, enabled = !vm.running, shape = RoundedCornerShape(50)) { Text(if (vm.running) "…" else "▶ Run") }
        }
        Surface(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), shape = RoundedCornerShape(18.dp), color = cs.surface) {
            BasicTextField(
                value = tfv, onValueChange = { tfv = it; vm.onChange(it.text) },
                visualTransformation = JsHighlighter(dark),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, lineHeight = 20.sp, color = cs.onSurface),
                cursorBrush = SolidColor(cs.primary),
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            )
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (if (suggestions.isNotEmpty()) suggestions else listOf("{", "}", "(", ")", "=>", "\"", ";", "await ", "const ")).forEach { s ->
                Text(s, fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(cs.surfaceVariant)
                        .clickable { insert(s, if (suggestions.isNotEmpty()) word.length else 0) }.padding(horizontal = 12.dp, vertical = 8.dp))
            }
        }
        if (vm.output.isNotEmpty()) {
            Surface(Modifier.fillMaxWidth().heightIn(max = 160.dp).padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                shape = RoundedCornerShape(18.dp), color = cs.surfaceVariant) {
                Text(vm.output, Modifier.verticalScroll(rememberScrollState()).padding(14.dp),
                    fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        }
    }
}
