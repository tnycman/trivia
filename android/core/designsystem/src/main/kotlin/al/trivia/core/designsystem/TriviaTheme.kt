package al.trivia.core.designsystem

import al.trivia.core.designsystem.generated.TokensLight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/** Material 3 colours from the semantic design tokens (light; dark follows once its pairs are mapped). */
@Composable
fun TriviaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightScheme, content = content)
}

private val lightScheme = lightColorScheme(
    primary = TokensLight.themePrimary,
    onPrimary = TokensLight.themeOnPrimary,
    secondaryContainer = TokensLight.themeSurface,
    onSecondaryContainer = TokensLight.themeText,
    background = TokensLight.themeBg,
    onBackground = TokensLight.themeText,
    surface = TokensLight.themeBg,
    onSurface = TokensLight.themeText,
    surfaceVariant = TokensLight.themeSurface,
    onSurfaceVariant = TokensLight.themeTextMuted,
    outline = TokensLight.themeBorder,
    error = TokensLight.themeWrong,
    onError = TokensLight.themeOnWrong,
)
