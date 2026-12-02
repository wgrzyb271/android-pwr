package pl.pwr.dioda.screens

import androidx.compose.runtime.Composable

@Composable
fun RemoteScreen(onBack: () -> Unit) {
    ScreenLayout(
        title = "Pilot",
        subtitle = "zapis stanu diody do /led",
        onBack = onBack
    ) {
    }
}
