package com.ofit.app.settings
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

import com.ofit.app.ui.theme.remoteTextField
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ofit.app.ui.MenuButton

/**
 * Bring your own key: video-to-workout runs on the user's own Gemini account instead of the shared
 * one (user decision 2026-11-24: new AI work needs the user's own key; no paid plan for now).
 */
@Composable
fun AiKeyScreen(secrets: SecretStore, onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val hasKey by secrets.hasGeminiKey.collectAsStateWithLifecycle()
    val hasYouTube by secrets.hasYouTubeKey.collectAsStateWithLifecycle()
    val useServer by secrets.useServer.collectAsStateWithLifecycle()
    var youtubeInput by remember { mutableStateOf("") }
    var youtubeError by remember { mutableStateOf<String?>(null) }
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var checkResult by remember { mutableStateOf<Pair<Int, List<Any>>?>(null) }
    val checkScope = androidx.compose.runtime.rememberCoroutineScope()
    val uri = LocalUriHandler.current

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        com.ofit.app.ui.ScreenHeader(stringResource(R.string.screen_keys_services), stringResource(R.string.screen_keys_services_sub), onBack = onBack)

        // OpenFit needs no server: off, the tablet does everything with the keys below and reads the
        // community library straight from the project's public repository (user 2026-11-24).
        Card(Modifier.widthIn(max = 1000.dp).fillMaxWidth()) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.ai_key_use_server), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (useServer) {
                            stringResource(R.string.ai_key_server_on_desc)
                        } else {
                            stringResource(R.string.ai_key_server_off_desc)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xCCFFFFFF),
                    )
                }
                androidx.compose.material3.Switch(checked = useServer, onCheckedChange = { secrets.setUseServer(it) })
            }
            // Self-hosting: point OpenFit at your own copy of backend/ (everything in it is free to run yourself).
            if (useServer) {
                val serverUrl by secrets.serverUrl.collectAsStateWithLifecycle()
                var draft by remember(serverUrl) { mutableStateOf(serverUrl) }
                var bad by remember { mutableStateOf(false) }
                Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.ai_key_server_address), fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(R.string.ai_key_server_address_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xB3FFFFFF),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it; bad = false },
                            singleLine = true,
                            isError = bad,
                            supportingText = if (bad) { { Text(stringResource(R.string.ai_key_server_invalid)) } } else null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            modifier = Modifier.weight(1f).remoteTextField(),
                        )
                        Button(onClick = { bad = !secrets.setServerUrl(draft) }, enabled = draft.trim() != serverUrl) { Text(stringResource(R.string.action_save)) }
                        if (serverUrl != com.ofit.protocol.ServerUrl.DEFAULT) {
                            TextButton(onClick = { secrets.setServerUrl(null) }) { Text(stringResource(R.string.ai_key_use_openfit)) }
                        }
                    }
                }
            }
        }

        Card(Modifier.widthIn(max = 1000.dp).fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.ai_key_turn_videos), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.ai_key_gemini_desc),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    stringResource(R.string.ai_key_gemini_privacy),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xB3FFFFFF),
                )
            }
        }

        Card(Modifier.widthIn(max = 1000.dp).fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (hasKey) {
                    val key = secrets.geminiKey()
                    Text(
                        if (key != null) stringResource(R.string.ai_key_saved, SecretStore.masked(key)) else stringResource(R.string.ai_key_not_readable),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { secrets.clearGeminiKey() }) { Text(stringResource(R.string.ai_key_remove)) }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(R.string.ai_key_replace), style = MaterialTheme.typography.labelLarge)
                }
                Text(stringResource(R.string.ai_key_how_to_get), style = MaterialTheme.typography.titleMedium)
                KeyStep("1", stringResource(R.string.ai_key_step_1))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { uri.openUri(AI_STUDIO_URL) }) { Text(stringResource(R.string.ai_key_open_studio)) }
                    Text("aistudio.google.com/app/apikey", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                KeyStep("2", stringResource(R.string.ai_key_step_2))
                KeyStep("3", stringResource(R.string.ai_key_step_3))
                KeyStep("4", stringResource(R.string.ai_key_step_4))
                KeyStep("5", stringResource(R.string.ai_key_step_5))
                Text(
                    stringResource(R.string.ai_key_keep_private),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xB3FFFFFF),
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.trim(); error = null },
                    label = { Text(stringResource(R.string.ai_key_gemini_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = error != null,
                    supportingText = { error?.let { Text(it) } },
                    modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth().remoteTextField(),
                )
                Button(
                    onClick = {
                        val typed = input
                        if (secrets.setGeminiKey(typed)) {
                            input = ""
                            // Ask Google whether the key works, so a key Google refuses is caught now,
                            // not halfway through making a workout.
                            checkResult = R.string.ai_key_checking to emptyList()
                            checkScope.launch { checkResult = checkGeminiKey(typed) }
                        } else {
                            error = context.getString(R.string.ai_key_invalid_format)
                        }
                    },
                    enabled = input.isNotBlank(),
                ) { Text(stringResource(R.string.ai_key_save_key)) }
                checkResult?.let { (res, args) -> Text(stringResource(res, *args.toTypedArray()), style = MaterialTheme.typography.bodyMedium) }
            }
        }

        // YouTube, for search and video length without the server.
        Card(Modifier.widthIn(max = 1000.dp).fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.youtube_key_description), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.youtube_key_details), style = MaterialTheme.typography.bodyMedium)
                Button(onClick = { uri.openUri(YOUTUBE_API_URL) }) { Text(stringResource(R.string.youtube_key_title)) }
                if (hasYouTube) {
                    val key = secrets.youtubeKey()
                    Text(if (key != null) stringResource(R.string.ai_key_saved, SecretStore.masked(key)) else stringResource(R.string.ai_key_not_readable))
                    OutlinedButton(onClick = { secrets.clearYouTubeKey() }) { Text(stringResource(R.string.youtube_key_remove)) }
                }
                OutlinedTextField(
                    value = youtubeInput,
                    onValueChange = { youtubeInput = it.trim(); youtubeError = null },
                    label = { Text(stringResource(R.string.youtube_key_label)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    isError = youtubeError != null,
                    supportingText = { youtubeError?.let { Text(it) } },
                    modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth().remoteTextField(),
                )
                Button(
                    onClick = {
                        if (secrets.setYouTubeKey(youtubeInput)) youtubeInput = ""
                        else youtubeError = context.getString(R.string.youtube_key_error)
                    },
                    enabled = youtubeInput.isNotBlank(),
                ) { Text(stringResource(R.string.youtube_key_save)) }
            }
        }

        // The project owner only: removing community workouts at once.
        val hasOwner by secrets.hasOwnerToken.collectAsState()
        var ownerInput by remember { mutableStateOf("") }
        var ownerError by remember { mutableStateOf<String?>(null) }
        Card(Modifier.widthIn(max = 1000.dp).fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.owner_token_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.owner_token_desc),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (hasOwner) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.owner_token_saved), fontWeight = FontWeight.SemiBold)
                        OutlinedButton(onClick = { secrets.clearOwnerToken() }) { Text(stringResource(R.string.owner_token_remove)) }
                    }
                } else {
                    OutlinedTextField(
                        value = ownerInput,
                        onValueChange = { ownerInput = it.trim(); ownerError = null },
                        label = { Text(stringResource(R.string.owner_token_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        isError = ownerError != null,
                        supportingText = { ownerError?.let { Text(it) } },
                        modifier = Modifier.widthIn(max = 700.dp).fillMaxWidth().remoteTextField(),
                    )
                    Button(
                        onClick = {
                            if (secrets.setOwnerToken(ownerInput)) ownerInput = ""
                            else ownerError = context.getString(R.string.owner_token_error)
                        },
                        enabled = ownerInput.isNotBlank(),
                    ) { Text(stringResource(R.string.owner_token_save)) }
                }
            }
        }
    }
}

private const val YOUTUBE_API_URL = "https://console.cloud.google.com/apis/library/youtube.googleapis.com"

private const val AI_STUDIO_URL = "https://aistudio.google.com/app/apikey"

@Composable
private fun KeyStep(number: String, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            number,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF111111),
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape)
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/**
 * Ask Google whether a Gemini key works (lists one model; nothing is charged). Returns a line for
 * the runner: it works, or why not.
 */
private suspend fun checkGeminiKey(key: String): Pair<Int, List<Any>> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    runCatching {
        val c = java.net.URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=1").openConnection() as java.net.HttpURLConnection
        c.setRequestProperty("x-goog-api-key", key.trim())
        c.connectTimeout = 15_000
        c.readTimeout = 15_000
        val code = c.responseCode
        c.disconnect()
        when (code) {
            200 -> R.string.ai_key_check_ok to emptyList()
            400, 401, 403 -> R.string.ai_key_check_refused to listOf(code)
            429 -> R.string.ai_key_check_limit to emptyList()
            else -> R.string.ai_key_check_result to listOf(code)
        }
    }.getOrElse { R.string.ai_key_check_no_connection to emptyList() }
}
