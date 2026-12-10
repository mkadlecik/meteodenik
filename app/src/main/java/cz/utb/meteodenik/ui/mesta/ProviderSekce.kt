package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ProviderSekce(
    modifier: Modifier = Modifier,
    viewModel: ProviderTestViewModel = hiltViewModel()
) {
    val vysledek by viewModel.vysledekText.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Test MestaProvider:",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(onClick = { viewModel.nactiVsechna() }) {
                Text("Všechna města")
            }
            Button(onClick = { viewModel.nactiJeden(2L) }) {
                Text("Město č. 2")
            }
            Button(onClick = { viewModel.nactiNeznamou() }) {
                Text("Neznámá cesta")
            }
        }
        if (vysledek.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = vysledek,
                onValueChange = {},
                readOnly = true,
                label = { Text("Výsledek provideru") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
