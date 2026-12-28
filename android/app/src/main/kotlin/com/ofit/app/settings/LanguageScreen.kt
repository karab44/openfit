package com.ofit.app.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ofit.app.R
import com.ofit.app.ui.ScreenHeader

/**
 * A language offered in [LanguageScreen]. [tag] is the BCP-47 tag persisted in
 * [AppSettings.language]; the empty string means "follow system".
 */
private data class LanguageOption(val tag: String, val labelRes: Int)

private val languageOptions = listOf(
    LanguageOption("", R.string.language_follow_system),
    LanguageOption("en", R.string.language_english),
    LanguageOption("de", R.string.language_german),
    LanguageOption("es", R.string.language_spanish),
    LanguageOption("fr", R.string.language_french),
    LanguageOption("it", R.string.language_italian),
    LanguageOption("pt", R.string.language_portuguese),
    LanguageOption("nl", R.string.language_dutch),
    LanguageOption("pl", R.string.language_polish),
    LanguageOption("sv", R.string.language_swedish),
    LanguageOption("tr", R.string.language_turkish),
)

/**
 * Lets the user pick the app's display language. The selection is persisted via
 * [AppSettings.setLanguage]; [com.ofit.app.MainActivity] observes the setting and
 * recreates itself with the chosen locale.
 */
@Composable
fun LanguageScreen(settings: AppSettings, onBack: () -> Unit) {
    val language by settings.language.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            title = stringResource(R.string.language_title),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .selectableGroup()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            languageOptions.forEachIndexed { index, option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = language == option.tag,
                            onClick = { settings.setLanguage(option.tag) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = language == option.tag,
                        onClick = { settings.setLanguage(option.tag) }
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(option.labelRes),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                if (index < languageOptions.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}