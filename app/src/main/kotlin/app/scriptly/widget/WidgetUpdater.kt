package app.scriptly.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.work.*
import app.scriptly.ScriptlyApp
import app.scriptly.engine.ScriptRunner
import java.util.concurrent.TimeUnit

object WidgetUpdater {
    /** Run the widget's script, cache the produced model, ask Glance to redraw. */
    suspend fun update(ctx: Context, appWidgetId: Int) {
        val repo = ScriptlyApp.instance.repo
        val script = WidgetStore.script(ctx, appWidgetId)?.let { repo.get(it) } ?: return
        val res = ScriptRunner(ctx, repo).run(script, inWidget = true)
        WidgetStore.setModel(ctx, appWidgetId, res.widgetJson ?: WidgetModel.errorJson(res.error ?: res.output.ifEmpty { "Script did not call Script.setWidget()" }))
        ScriptWidget().update(ctx, GlanceAppWidgetManager(ctx).getGlanceIdBy(appWidgetId))
    }
}

class WidgetWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val one = inputData.getInt("id", -1)
        val mgr = GlanceAppWidgetManager(applicationContext)
        val ids = if (one >= 0) listOf(one)
        else mgr.getGlanceIds(ScriptWidget::class.java).map { mgr.getAppWidgetId(it) }
        ids.forEach { WidgetUpdater.update(applicationContext, it) }
        return Result.success()
    }

    companion object {
        fun schedule(c: Context) = WorkManager.getInstance(c).enqueueUniquePeriodicWork(
            "widgets", ExistingPeriodicWorkPolicy.KEEP, PeriodicWorkRequestBuilder<WidgetWorker>(15, TimeUnit.MINUTES).build())

        fun runNow(c: Context, id: Int = -1) = WorkManager.getInstance(c).enqueue(
            OneTimeWorkRequestBuilder<WidgetWorker>().setInputData(workDataOf("id" to id)).build())
    }
}
