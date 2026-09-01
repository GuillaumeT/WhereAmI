package fr.troupel.whereami.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MenuScreen(onNewGame: () -> Unit, onOptions: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Menu")
        Button(onClick = onNewGame) {
            Text("Nouvelle Partie")
        }
        Button(onClick = onOptions) {
            Text("Options")
        }
    }
}

@Preview
@Composable
fun MenuScreenPreview() {
    MenuScreen(onNewGame = {}, onOptions = {})
}