package com.example.apkhub

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun GitHubSettingsDialog(onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val current = remember { GitHubSettings.load(ctx) }
    var owner by remember { mutableStateOf(current?.owner ?: "") }
    var token by remember { mutableStateOf(current?.token ?: "") }
    var org by remember { mutableStateOf(current?.org ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إعدادات GitHub") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(owner, { owner = it }, label = { Text("اسم المستخدم") }, singleLine = true)
                OutlinedTextField(org, { org = it }, label = { Text("اسم المنظمة (اختياري)") }, singleLine = true)
                OutlinedTextField(
                    token, { token = it },
                    label = { Text("Token (repo + workflow)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                GitHubSettings.save(ctx, owner, token, org)
                onDismiss()
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
fun BuildDialog(project: String, onDismiss: () -> Unit, vm: BuildViewModel = viewModel()) {
    val logs by vm.logs.collectAsState()
    val running by vm.running.collectAsState()
    var started by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) listState.animateScrollToItem(logs.lastIndex)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("بناء $project") },
        text = {
            if (!started) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("اختر وجهة الرفع:")
                    TextButton(onClick = { started = true; vm.build(project, toOrg = false, isPublic = true) }) {
                        Text("المستودع العام (حسابي)")
                    }
                    TextButton(onClick = { started = true; vm.build(project, toOrg = true, isPublic = true) }) {
                        Text("مستودع المنظمة")
                    }
                }
            } else {
                Column {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp)
                    ) {
                        items(logs) { Text(it, fontSize = 12.sp) }
                    }
                    if (running) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (running) "إخفاء" else "إغلاق") }
        }
    )
}
