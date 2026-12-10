package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistorieSekce(
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.nactiHistorii() },
                enabled = !stav.nacitaSe
            ) {
                Text("Načti historii")
            }
        }

        if (stav.nacitaSe) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        val chyba = stav.chyba
        if (chyba != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Chyba: $chyba",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (stav.hodnoty.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Historie 7 dnů: " + stav.hodnoty.joinToString(", ") { String.format("%.1f °C", it) },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
