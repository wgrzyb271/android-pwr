package pl.pwr.dioda.screens

import androidx.compose.runtime.Composable

@Composable
fun ConnectionScreen(onBack: () -> Unit) {
    ScreenLayout(
        title = "Połączenie",
        subtitle = "Firebase Realtime Database, /.info/connected",
        onBack = onBack
    ) {
    }
}
