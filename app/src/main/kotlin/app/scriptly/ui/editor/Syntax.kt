package app.scriptly.ui.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class JsHighlighter(dark: Boolean) : VisualTransformation {
    private val kw = if (dark) Color(0xFFFF7AB2) else Color(0xFFAD3DA4)
    private val str = if (dark) Color(0xFFFF8170) else Color(0xFFD12F1B)
    private val num = if (dark) Color(0xFFD9C97C) else Color(0xFF272AD8)
    private val com = Color(0xFF8E8E93)

    override fun filter(text: AnnotatedString): TransformedText {
        val s = text.text
        val b = AnnotatedString.Builder(s)
        fun paint(r: Regex, c: Color) = r.findAll(s).forEach { b.addStyle(SpanStyle(color = c), it.range.first, it.range.last + 1) }
        paint(NUM, num); paint(KW, kw); paint(STR, str); paint(COM, com)   // later wins
        return TransformedText(b.toAnnotatedString(), OffsetMapping.Identity)
    }

    companion object {
        val KW = Regex("""\b(const|let|var|function|return|if|else|for|while|await|async|new|class|try|catch|true|false|null|of|in)\b""")
        val STR = Regex("""("(\\.|[^"\\])*"|'(\\.|[^'\\])*'|`[^`]*`)""")
        val NUM = Regex("""\b\d+(\.\d+)?\b""")
        val COM = Regex("""//.*|/\*[\s\S]*?\*/""")
    }
}

object ApiCatalog {
    val names = listOf(
        "ListWidget", "addText(", "addSpacer(", "addStack()", "layoutHorizontally()", "backgroundColor", "textColor",
        "Script.setWidget(", "Request", "loadJSON()", "loadString()", "Color.white()", "Color.blue()", "Color.gray()",
        "Font.systemFont(", "Font.boldSystemFont(", "Device.batteryLevel()", "Device.isCharging()", "Device.model()",
        "Pasteboard.paste()", "Pasteboard.copy(", "Notification", "Location.current()", "CalendarEvent.today()",
        "FileManager.local()", "Safari.open(", "importModule(", "console.log(", "presentSmall()", "presentMedium()",
    )
}
