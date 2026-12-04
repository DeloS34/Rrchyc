package app.scriptly.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.scriptly.ScriptlyApp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScriptListScreen(onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    val vm: ScriptsViewModel = viewModel(factory = viewModelFactory { initializer { ScriptsViewModel(ScriptlyApp.instance.repo) } })
    val scripts by vm.scripts.collectAsState()
    var toDelete by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.refresh() }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val text = ctx.contentResolver.openInputStream(it)?.bufferedReader()?.readText().orEmpty()
            vm.import((it.lastPathSegment ?: "Imported").substringAfterLast('/').removeSuffix(".js"), text)
        }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let { ctx.contentResolver.openOutputStream(it)?.use(vm::export) }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(Modifier.statusBarsPadding().padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Scripts", fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton({ importer.launch("*/*") }) { Text("Import") }
                TextButton({ exporter.launch("scriptly-backup.zip") }) { Text("Export") }
            }
            LazyVerticalGrid(GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 110.dp)) {
                items(scripts, key = { it.name }) { s ->
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.height(130.dp).combinedClickable(onClick = { onOpen(s.name) }, onLongClick = { toDelete = s.name })) {
                        Column(Modifier.padding(16.dp)) {
                            Text(s.name, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(6.dp))
                            Text(s.source.lineSequence().firstOrNull().orEmpty(), fontFamily = FontFamily.Monospace, fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        FloatingActionButton({ onOpen(vm.create()) }, shape = CircleShape, containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(24.dp)) { Text("+", fontSize = 28.sp, color = androidx.compose.ui.graphics.Color.White) }
    }
    toDelete?.let { n ->
        AlertDialog(onDismissRequest = { toDelete = null }, title = { Text("Delete “$n”?") },
            confirmButton = { TextButton({ vm.delete(n); toDelete = null }) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ toDelete = null }) { Text("Cancel") } })
    }
}

