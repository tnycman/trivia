package al.trivia.app

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat

private val languages = listOf(AppLanguage.ALBANIAN to R.string.language_sq, AppLanguage.ENGLISH to R.string.language_en)

/** In-app picker (UF-11); the choice also shows in the system's per-app language setting. */
@Composable
internal fun LanguageSwitch(modifier: Modifier = Modifier) {
    val english = LocalConfiguration.current.locales[0].language == AppLanguage.ENGLISH
    SingleChoiceSegmentedButtonRow(modifier) {
        languages.forEachIndexed { index, (tag, label) ->
            SegmentedButton(
                selected = (tag == AppLanguage.ENGLISH) == english,
                onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag)) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = languages.size),
            ) { Text(stringResource(label)) }
        }
    }
}
