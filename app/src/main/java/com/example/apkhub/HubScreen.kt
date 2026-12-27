package com.example.apkhub

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubScreen(vm: HubViewModel = viewModel()) {
    val ctx = LocalContext.current
    val apps by vm.apps.collectAsState()
    val progress by vm.progress.collectAsState()
    val message by vm.message.collectAsState()

    var refresh by remember { mutableIntStateOf(0) }
    var showUrlDialog by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    // تحديث حالة التثبيت عند العودة من شاشة التثبيت
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }

    LaunchedEffect(message) {
        message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::addFromUri)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مجمّع التطبيقات") },
                actions = {
                    TextButton(onClick = { showUrlDialog = true }) { Text("من رابط") }
                    TextButton(onClick = {
                        picker.launch(arrayOf("application/vnd.android.package-archive", "application/octet-stream"))
                    }) { Text("من الملفات") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.padding(padding)) {
            progress?.let {
                if (it < 0) LinearProgressIndicator(Modifier.fillMaxWidth())
                else LinearProgressIndicator(progress = { it / 100f }, modifier = Modifier.fillMaxWidth())
            }

            if (apps.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("لا توجد تطبيقات بعد", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "أضف APK من رابط أو من الملفات",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(apps, key = { it.id }) { app ->
                        AppCard(app, refresh, onDelete = { vm.delete(app) })
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = { Text("تحميل APK من رابط") },
            text = {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("https://...") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addFromUrl(url)
                    showUrlDialog = false
                }) { Text("تحميل") }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun AppCard(app: AppEntry, refresh: Int, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    val installed = remember(refresh, app.packageName) {
        ApkTools.installedVersionCode(ctx, app.packageName)
    }
    val needsInstall = installed == null || installed < app.versionCode
    val label = when {
        installed == null -> "تثبيت"
        installed < app.versionCode -> "تحديث"
        else -> "فتح"
    }

    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NameAvatar(app.name, size = 48)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(app.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        "v${app.versionName}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (needsInstall) ApkTools.install(ctx, File(app.filePath))
                        else ApkTools.open(ctx, app.packageName)
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(label) }
                OutlinedButton(onClick = onDelete) { Text("حذف") }
            }
        }
    }
}
