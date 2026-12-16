package com.example.bloopyblocks.ui.settings


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bloopyblocks.R
import com.example.bloopyblocks.ui.theme.BloopBodyFont
import com.example.bloopyblocks.ui.theme.BloopCream
import com.example.bloopyblocks.ui.theme.BloopDark
import com.example.bloopyblocks.ui.theme.BloopTeal
import com.example.bloopyblocks.ui.theme.BloopTitleFont

// the settings screen, a back arrow, a title, switches for sound, vibration and big text, the language and the theme
@Composable
fun SettingsScreen(
    isSoundOn: Boolean,
    isVibrationOn: Boolean,
    // the picked language, "en" or "es", and what happens when the kid picks one
    language: String = "en",
    onLanguageChange: (String) -> Unit = {},
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    isBigText: Boolean = false,
    onBigTextChange: (Boolean) -> Unit = {},
    theme: String = "system",
    onThemeChange: (String) -> Unit = {},
    onBack: () -> Unit= {}
){
    val backDescription = stringResource(R.string.settings_back)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor())
            .safeDrawingPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ){
        // back arrow, takes the kids back to home
        IconButton(
            onClick = onBack,
            modifier= Modifier.semantics{ contentDescription = backDescription}
        ) {
            Text(text = "←" , fontSize = 28.sp, color = textColor())
        }
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 32.sp,
            fontFamily = BloopTitleFont,
            color = textColor()
        )

        SettingsRow(label = stringResource(R.string.settings_sound), isOn = isSoundOn, onChange = onSoundChange)
        SettingsRow(label = stringResource(R.string.settings_vibration), isOn = isVibrationOn, onChange = onVibrationChange)
        LanguageRow(language = language, onChange = onLanguageChange)
        SettingsRow(label = stringResource(R.string.settings_big_text), isOn = isBigText, onChange = onBigTextChange)
        ThemeRow(theme = theme, onChange = onThemeChange)

    }
}
// one white row, the name on the left and a switch on the right
@Composable
private fun SettingsRow(label: String, isOn: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor(), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontFamily = BloopBodyFont,
            color = textColor(),
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isOn,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = BloopTeal)
        )
    }
}
// one white row with three buttons, the kid picks how the app looks
@Composable
private fun ThemeRow(theme: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor(), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_theme),
            fontSize = 18.sp,
            fontFamily = BloopBodyFont,
            color = textColor(),
            modifier = Modifier.weight(1f)
        )
        LanguageButton(stringResource(R.string.settings_theme_system), theme == "system") { onChange("system") }
        LanguageButton(stringResource(R.string.settings_theme_light), theme == "light") { onChange("light") }
        LanguageButton(stringResource(R.string.settings_theme_dark), theme == "dark") { onChange("dark") }
    }
}
// dark colors for the settings screen, used when the theme is dark
private val DarkBackground = Color(0xFF1E2433)
private val DarkCard = Color(0xFF2C3345)
private val DarkText = Color(0xFFF5F1E8)

// each one checks if the app is dark right now and gives the right color
@Composable
private fun backgroundColor() = if (isSystemInDarkTheme()) DarkBackground else BloopCream

@Composable
private fun cardColor() = if (isSystemInDarkTheme()) DarkCard else Color.White

@Composable
private fun textColor() = if (isSystemInDarkTheme()) DarkText else BloopDark
@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    SettingsScreen(
        isSoundOn = true,
        isVibrationOn = false,
        onSoundChange = {},
        onVibrationChange = {}
    )
}

// one white row for the language, the name on the left and a button for each language on the right
@Composable
private fun LanguageRow(language: String, onChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(cardColor(), RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_language),
            fontSize = 18.sp,
            fontFamily = BloopBodyFont,
            color = textColor(),
            modifier = Modifier.weight(1f)
        )
        LanguageButton(text = "English", isPicked = language == "en", onClick = { onChange("en") })
        LanguageButton(text = "Español", isPicked = language == "es", onClick = { onChange("es") })
    }
}

// one language button, teal when it's the picked one
@Composable
private fun LanguageButton(text: String, isPicked: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 16.sp,
        fontFamily = BloopBodyFont,
        color = if (isPicked) Color.White else textColor(),        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (isPicked) BloopTeal else backgroundColor())            .clickable(onClick = onClick)
            .semantics { selected = isPicked }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}