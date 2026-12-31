package com.meferes.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen(onLaunch = { packageName ->
            packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
        }) }
    }
}

private data class AppEntry(val label: String, val packageName: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LauncherScreen(onLaunch: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by remember { mutableStateOf("") }
    var showApps by remember { mutableStateOf(false) }
    val apps = remember {
        context.packageManager.getInstalledApplications(0)
            .mapNotNull { info ->
                val launch = context.packageManager.getLaunchIntentForPackage(info.packageName)
                if (launch == null || info.packageName == context.packageName) null
                else AppEntry(context.packageManager.getApplicationLabel(info).toString(), info.packageName)
            }.sortedBy { it.label.lowercase() }
    }
    val visible = apps.filter { it.label.contains(query, ignoreCase = true) }
    MaterialTheme {
        Scaffold { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("MEFERES", style = MaterialTheme.typography.headlineLarge)
                Text("LAUNCHER", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(24.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("رصيد Coins", style = MaterialTheme.typography.titleMedium)
                        Text("$ 0", style = MaterialTheme.typography.headlineMedium)
                        Text("نسخة تأسيسية — سيتم ربط نظام العملات بالاستعمال الفعلي في المراحل التالية.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(onClick = { showApps = !showApps }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showApps) "إخفاء التطبيقات" else "التطبيقات")
                }
                if (showApps) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("ابحث عن تطبيق") }, singleLine = true)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(columns = GridCells.Adaptive(104.dp), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(visible, key = { it.packageName }) { app ->
                            Card(onClick = { onLaunch(app.packageName) }, modifier = Modifier.padding(4.dp)) {
                                Box(Modifier.fillMaxWidth().height(76.dp).padding(6.dp), contentAlignment = Alignment.Center) {
                                    Text(app.label, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
