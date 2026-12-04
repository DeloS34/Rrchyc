package app.scriptly

import android.app.Application
import app.scriptly.data.FileScriptRepository
import app.scriptly.domain.ScriptRepository
import app.scriptly.widget.WidgetWorker

class ScriptlyApp : Application() {
    lateinit var repo: ScriptRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        repo = FileScriptRepository(this).also { it.seedExamples() }
        WidgetWorker.schedule(this)
    }

    companion object { lateinit var instance: ScriptlyApp }
}
