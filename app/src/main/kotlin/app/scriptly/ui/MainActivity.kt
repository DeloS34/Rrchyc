package app.scriptly.ui

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.scriptly.ui.screens.EditorScreen
import app.scriptly.ui.screens.ScriptListScreen
import app.scriptly.ui.theme.ScriptlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ScriptlyTheme { App() } }
    }
}

@Composable
private fun App() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "list") {
        composable("list") { ScriptListScreen(onOpen = { nav.navigate("editor/${Uri.encode(it)}") }) }
        composable("editor/{name}") { e ->
            EditorScreen(name = e.arguments?.getString("name").orEmpty(), onBack = { nav.popBackStack() })
        }
    }
}
