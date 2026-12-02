package pl.pwr.dioda.screens

import androidx.compose.runtime.Composable

@Composable
fun HistoryScreen(onBack: () -> Unit) {
    ScreenLayout(
        title = "Historia",
        subtitle = "ostatnie 20 wpisów z /history",
        onBack = onBack
    ) {
    }
}
