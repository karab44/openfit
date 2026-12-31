package com.ofit.app.ui

import androidx.compose.material.icons.automirrored.filled.DirectionsRun

import androidx.compose.material.icons.filled.Code

import androidx.compose.foundation.layout.width

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.clickable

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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.ofit.app.R

/** The legal text, kept in step with DISCLAIMER.md in the repository.
 *  Titles and bodies are string resources (titleRes to bodyRes), so the
 *  screen follows the system language (or an in-app language choice). */
object Legal {
    /** Bump when the text changes, so everyone sees and accepts it again. */
    const val VERSION = 2

    val sections: List<Pair<Int, Int>> = listOf(
        R.string.legal_risk_title to R.string.legal_risk_body,
        R.string.legal_equipment_safety_title to R.string.legal_equipment_safety_body,
        R.string.legal_health_title to R.string.legal_health_body,
        R.string.legal_your_equipment_title to R.string.legal_your_equipment_body,
        R.string.legal_not_affiliated_title to R.string.legal_not_affiliated_body,
        R.string.legal_trademarks_title to R.string.legal_trademarks_body,
        R.string.legal_third_party_content_title to R.string.legal_third_party_content_body,
    )
}

/** Shown before anything else until accepted (per tablet, per text version). */
@Composable
fun DisclaimerGate(onAccept: () -> Unit) {
    var agreed by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val scrollFocus = remember { FocusRequester() }
    val checkboxFocus = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var controlsFocused by remember { mutableStateOf(false) }
    // A D-pad / remote has no swipe: verticalScroll alone never takes focus and
    // handles no keys, so up/down would only move between the checkbox and the
    // button. Take focus on entry (retrying: a request before layout silently
    // fails) and scroll on up/down from a preview handler, which fires whether
    // the column, a control, or nothing yet has focus. While a control is
    // focused, up/down is left to normal focus movement instead.
    LaunchedEffect(Unit) {
        repeat(20) {
            if (scrollFocus.requestFocus()) return@LaunchedEffect
            kotlinx.coroutines.delay(50)
        }
    }
    // A Surface, so text takes the theme's light-on-dark colour (it was black on dark without one).
    // The whole screen scrolls vertically: a fillMaxSize column with verticalScroll, like LegalScreen,
    // so the checkbox and button stay reachable on small screens instead of being centred/clipped.
    androidx.compose.material3.Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .focusRequester(scrollFocus)
                .focusable()
                .onPreviewKeyEvent { e ->
                    if (controlsFocused || e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val step = with(density) { 240.dp.toPx() }
                    when (e.key) {
                        Key.DirectionDown -> {
                            if (scrollState.canScrollForward) {
                                scope.launch { scrollState.scrollTo((scrollState.value + step).toInt().coerceIn(0, scrollState.maxValue)) }
                                true
                            } else {
                                // At the bottom: hand focus to the checkbox so it can be ticked.
                                runCatching { checkboxFocus.requestFocus() }
                                true
                            }
                        }
                        Key.DirectionUp -> {
                            if (scrollState.canScrollBackward) {
                                scope.launch { scrollState.scrollTo((scrollState.value - step).toInt().coerceIn(0, scrollState.maxValue)) }
                                true
                            } else {
                                false
                            }
                        }
                        else -> false
                    }
                }
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 900.dp).fillMaxWidth()) {
                Text(stringResource(R.string.misc_openfit), color = MaterialTheme.colorScheme.primary, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.legal_before_you_start), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(16.dp))
                LegalSections()
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x14FFFFFF))
                        .padding(end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = agreed, onCheckedChange = { agreed = it }, modifier = Modifier.focusRequester(checkboxFocus).onFocusChanged { controlsFocused = it.isFocused })
                    Text(stringResource(R.string.legal_safety_acknowledgment))
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = onAccept, enabled = agreed, modifier = Modifier.fillMaxWidth().onFocusChanged { controlsFocused = it.isFocused }) { Text(stringResource(R.string.legal_agree_continue)) }
            }
        }
    }
}

/** Menu → About & legal. */
@Composable
fun LegalScreen(versionName: String, buildTime: String, onBack: () -> Unit, updater: com.ofit.app.settings.AppUpdater? = null) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        com.ofit.app.ui.ScreenHeader(stringResource(R.string.screen_about_legal), stringResource(R.string.screen_about_legal_sub), onBack = onBack)
        Spacer(Modifier.height(12.dp))
        // Two columns on the tablet (Lane 1b "exciting screen" pass): the app and support on the
        // left, safety and legal on the right, so the whole width is used.
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                AboutCard(versionName, buildTime)
                updater?.let { UpdatesCard(it) }
                DonateCard()
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0x3334D399), Color(0x0FFFFFFF))))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(stringResource(R.string.legal_no_ads), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF4ADE80))
                    Text(
                        "OpenFit never shows ads. YouTube's own player may show YouTube's ads on some videos; OpenFit can't " +
                            "remove those under YouTube's terms, but they can never change your workout: while the video is stopped " +
                            "for an ad, the workout holds at its current speed and incline. For no ads at all, use a video file on the tablet or no video.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    "Credits: protocol knowledge from public projects including DavisGoglin/treadmill, ianchi/ifit, " +
                        "mikepugh/NordicFTMS and cagnulein's QZ; layout ideas from NuvioMobile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0x99FFFFFF),
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.legal_safety_and_legal), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                LegalSections()
            }
        }
    }
}

@Composable
private fun LegalSections() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Legal.sections.forEach { (titleRes, bodyRes) ->
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x0FFFFFFF))
                    .padding(16.dp),
            ) {
                Text(stringResource(titleRes), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(stringResource(bodyRes), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Where OpenFit's source lives. */
const val GITHUB_URL = "https://github.com/ionflarelabs/openfit"

/** Donation addresses (user request 2026-11-24); also in README.md. */
const val DONATE_BITCOIN = "bc1qh82ncrxc0pjszjugmk29gpyswnd0cfsklwr800"
const val DONATE_ETHEREUM = "0x16979A3283Ff840C2dD12Ea30d0e40a9508f81DA"

/** Support OpenFit: the Bitcoin and Ethereum addresses, each to copy or to open in a wallet app. */
@Composable
private fun DonateCard() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    Column(
        Modifier
            .widthIn(max = 1000.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1A1A1A))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(R.string.legal_support_openfit), fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "OpenFit is free and has no ads. If it helps your training, a donation keeps it going.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xCCFFFFFF),
        )
        listOf(
            Triple("Bitcoin", DONATE_BITCOIN, "bitcoin:$DONATE_BITCOIN"),
            Triple("Ethereum", DONATE_ETHEREUM, "ethereum:$DONATE_ETHEREUM"),
        ).forEach { (coin, address, uri) ->
            androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(coin, fontWeight = FontWeight.SemiBold)
                    Text(
                        address,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xCCFFFFFF),
                    )
                }
                androidx.compose.material3.OutlinedButton(onClick = {
                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(address))
                    android.widget.Toast.makeText(context, context.getString(R.string.coin_address_copied, coin), android.widget.Toast.LENGTH_SHORT).show()
                }) { Text(stringResource(R.string.action_copy)) }
                androidx.compose.material3.OutlinedButton(onClick = {
                    val opened = runCatching {
                        context.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(uri))
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    }.isSuccess
                    if (!opened) android.widget.Toast.makeText(context, context.getString(R.string.coin_no_wallet, coin), android.widget.Toast.LENGTH_LONG).show()
                }) { Text(stringResource(R.string.action_open_wallet)) }
            }
        }
    }
}

/** About: what OpenFit is, its version and licence, and links to the source on GitHub. */
@Composable
private fun AboutCard(versionName: String, buildTime: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    fun open(url: String) {
        runCatching {
            context.startActivity(
                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
    androidx.compose.foundation.layout.Row(
        Modifier
            .widthIn(max = 1000.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                androidx.compose.ui.graphics.Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.35f), Color(0xFF1A1A1A)),
                ),
            )
            .padding(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(accent),
            contentAlignment = Alignment.Center,
        ) {
            androidx.compose.material3.Icon(
                androidx.compose.material.icons.Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = null,
                tint = Color(0xFF0D0D0D),
                modifier = Modifier.size(56.dp),
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.misc_openfit), fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text(
                "Open treadmill control: run your treadmill from your own workouts and videos. " +
                    "Version $versionName · Built $buildTime · free software under the GNU GPL v3.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xCCFFFFFF),
            )
            Text(GITHUB_URL.removePrefix("https://"), style = MaterialTheme.typography.bodyMedium, color = accent)
            Spacer(Modifier.height(6.dp))
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                androidx.compose.foundation.layout.Row(
                    Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFFF5F7F8))
                        .clickable { open(GITHUB_URL) }
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        androidx.compose.material.icons.Icons.Filled.Code,
                        contentDescription = null,
                        tint = Color(0xFF0D0D0D),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_view_github), color = Color(0xFF0D0D0D), fontWeight = FontWeight.Bold)
                }
                androidx.compose.material3.OutlinedButton(
                    onClick = { open("$GITHUB_URL/issues") },
                    modifier = Modifier.height(52.dp),
                ) { Text(stringResource(R.string.library_report_problem)) }
            }
        }
    }
}

/** Updates (user requests 2026-11-24/25): the version and a check now; installing only on the runner's tap. */
@Composable
private fun UpdatesCard(updater: com.ofit.app.settings.AppUpdater) {
    val state by updater.state.collectAsState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Column(
        Modifier
            .widthIn(max = 1000.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF1A1A1A))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(stringResource(R.string.misc_updates), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(
            "This is version ${updater.currentVersion}. New versions come from the project's GitHub releases, " +
                "are checked against their published checksum, and are installed only when you tap Update and confirm, " +
                "never during a workout.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xCCFFFFFF),
        )
        if (updater.isDevelopmentBuild) {
            Text(
                "This is a development build, signed differently from releases: install a release from GitHub once to get updates here.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFFFC857),
            )
        }
        val line = when (val s = state) {
            com.ofit.app.settings.AppUpdater.State.Idle -> null
            com.ofit.app.settings.AppUpdater.State.Checking -> "Checking…"
            com.ofit.app.settings.AppUpdater.State.UpToDate -> "OpenFit is up to date."
            is com.ofit.app.settings.AppUpdater.State.Available -> "Version ${s.release.version} is available."
            is com.ofit.app.settings.AppUpdater.State.Downloading -> "Downloading ${s.release.version}…"
            is com.ofit.app.settings.AppUpdater.State.Installing -> "Installing ${s.release.version}: OpenFit restarts when it's done."
            is com.ofit.app.settings.AppUpdater.State.Failed -> s.message
        }
        line?.let { Text(it, fontWeight = FontWeight.SemiBold) }
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            androidx.compose.material3.OutlinedButton(
                onClick = { scope.launch { updater.check() } },
                enabled = state !is com.ofit.app.settings.AppUpdater.State.Checking,
            ) { Text(stringResource(R.string.heart_rate_check_now)) }
            (state as? com.ofit.app.settings.AppUpdater.State.Available)?.let { a ->
                androidx.compose.material3.Button(onClick = { updater.install(a.release) }) { Text(stringResource(R.string.misc_update_to, a.release.version)) }
            }
        }
    }
}
