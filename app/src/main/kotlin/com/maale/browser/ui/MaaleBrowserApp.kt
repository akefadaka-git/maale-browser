package com.maale.browser.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.maale.browser.AddressInput
import com.maale.browser.AddressInputResolver
import com.maale.browser.engine.gecko.GeckoViewBrowserEngine
import com.maale.browser.engine.gecko.GeckoViewBrowserSession
import kotlinx.coroutines.launch

@Composable
fun MaaleBrowserApp() {
    val context = LocalContext.current
    val engine = remember(context) { GeckoViewBrowserEngine(context.applicationContext) }
    val scope = rememberCoroutineScope()

    var address by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Starting GeckoView…") }
    var session by remember { mutableStateOf<GeckoViewBrowserSession?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }

    LaunchedEffect(engine) {
        runCatching { engine.createSession() }
            .onSuccess { created ->
                created.setNavigationStateListener { back, forward ->
                    canGoBack = back
                    canGoForward = forward
                }
                session = created
                status = "Ready"
            }
            .onFailure { error ->
                status = "Browser engine initialization failed: ${error.message ?: "unknown error"}"
            }
    }

    DisposableEffect(session) {
        onDispose {
            session?.closeFromUi()
        }
    }

    fun navigate() {
        when (val input = AddressInputResolver.resolve(address)) {
            AddressInput.Empty -> status = "Enter a website address."
            is AddressInput.Navigate -> {
                val activeSession = session
                if (activeSession == null) {
                    status = "Browser engine is not ready."
                } else {
                    scope.launch {
                        runCatching { activeSession.loadUrl(input.url) }
                            .onSuccess { status = "Loading ${input.url}" }
                            .onFailure { status = "Navigation failed: ${it.message ?: "unknown error"}" }
                    }
                }
            }
            is AddressInput.Search -> {
                status = "Search provider is not configured. No search request was sent."
            }
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "MAALE Browser",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Explore beyond boundaries.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Enter website address") }
                    )
                    Button(onClick = ::navigate, enabled = session != null) {
                        Text("Go")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { scope.launch { session?.goBack() } },
                        enabled = canGoBack
                    ) { Text("Back") }
                    Button(
                        onClick = { scope.launch { session?.goForward() } },
                        enabled = canGoForward
                    ) { Text("Forward") }
                    Button(
                        onClick = { scope.launch { session?.reload() } },
                        enabled = session != null
                    ) { Text("Reload") }
                }
                Text(status, style = MaterialTheme.typography.bodySmall)
                val activeSession = session
                if (activeSession != null) {
                    AndroidView(
                        factory = { viewContext -> activeSession.createView(viewContext) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        onRelease = { activeSession.releaseView() }
                    )
                } else {
                    Text(
                        text = "Browser surface unavailable until the engine initializes.",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
