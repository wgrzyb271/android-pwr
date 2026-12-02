package pl.pwr.dioda.screens

import androidx.compose.runtime.Composable

@Composable
fun LampScreen(onBack: () -> Unit) {
    ScreenLayout(
        title = "Lampa",
        subtitle = "odczyt /led i latarka telefonu",
        onBack = onBack
    ) {
    }
}
