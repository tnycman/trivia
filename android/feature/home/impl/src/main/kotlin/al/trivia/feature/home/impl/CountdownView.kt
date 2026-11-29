package al.trivia.feature.home.impl

import al.trivia.core.designsystem.generated.TokensBase
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import java.time.Instant
import kotlinx.coroutines.delay

/** Days, hours, minutes and seconds to the start, ticking each second; "starting" and Join once it is reached. */
@Composable
internal fun CountdownView(startsAt: Instant, onJoin: () -> Unit) {
    val now by produceState(Instant.now()) {
        while (true) {
            delay(1_000)
            value = Instant.now()
        }
    }
    val parts = countdownParts(startsAt, now)
    if (parts == null) {
        Text(
            stringResource(R.string.home_starting),
            fontSize = TokensBase.fontSizeTitle,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
            color = MaterialTheme.colorScheme.primary,
        )
        Button(onClick = onJoin, modifier = Modifier.fillMaxWidth().heightIn(min = TokensBase.touchMin)) {
            Text(stringResource(R.string.home_join))
        }
        return
    }
    Text(stringResource(R.string.home_starts_in), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(horizontalArrangement = Arrangement.spacedBy(TokensBase.spaceMd)) {
        CountdownUnit(parts.days.toString(), stringResource(R.string.home_days))
        CountdownUnit(parts.hours.twoDigits(), stringResource(R.string.home_hours))
        CountdownUnit(parts.minutes.twoDigits(), stringResource(R.string.home_minutes))
        CountdownUnit(parts.seconds.twoDigits(), stringResource(R.string.home_seconds))
    }
}

@Composable
private fun CountdownUnit(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value,
            style = TextStyle(fontFeatureSettings = "tnum"),
            fontSize = TokensBase.fontSizeTimer,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
        )
        Text(label, fontSize = TokensBase.fontSizeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun Int.twoDigits() = toString().padStart(2, '0')
