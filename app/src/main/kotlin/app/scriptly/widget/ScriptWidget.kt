package app.scriptly.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.*
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider

class ScriptWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val appId = GlanceAppWidgetManager(context).getAppWidgetId(id)
        val model = WidgetModel.parse(WidgetStore.model(context, appId))
        provideContent { Root(model) }
    }
}

@Composable
private fun Root(m: WidgetModel) {
    Column(GlanceModifier.fillMaxSize().background(ColorProvider(Color(m.bg))).padding(14.dp).cornerRadius(22.dp)) {
        ColItems(m.items)
    }
}

@Composable
private fun ColumnScope.ColItems(items: List<WNode>) = items.forEach { n ->
    when (n) {
        is WText -> TextNode(n)
        is WSpacer -> Spacer(if (n.length < 0) GlanceModifier.defaultWeight() else GlanceModifier.height(n.length.dp))
        is WStack -> StackNode(n)
    }
}

@Composable
private fun RowScope.RowItems(items: List<WNode>) = items.forEach { n ->
    when (n) {
        is WText -> TextNode(n)
        is WSpacer -> Spacer(if (n.length < 0) GlanceModifier.defaultWeight() else GlanceModifier.width(n.length.dp))
        is WStack -> StackNode(n)
    }
}

@Composable
private fun StackNode(s: WStack) {
    if (s.horizontal) Row(verticalAlignment = Alignment.CenterVertically) { RowItems(s.items) }
    else Column { ColItems(s.items) }
}

@Composable
private fun TextNode(t: WText) = Text(
    t.text,
    style = TextStyle(color = ColorProvider(Color(t.color)), fontSize = t.size.sp,
        fontWeight = if (t.bold) FontWeight.Bold else FontWeight.Normal),
)
