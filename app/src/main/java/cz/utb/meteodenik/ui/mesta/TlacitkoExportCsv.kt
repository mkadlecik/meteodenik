package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TlacitkoExportCsv(mesta: List<MestoSPocasim>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    TextButton(onClick = {
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                runCatching { CsvExport.vytvorCsv(context, mesta) }
            }.getOrNull()
            if (uri == null) {
                Toast.makeText(context, context.getString(R.string.export_selhal), Toast.LENGTH_SHORT).show()
            } else {
                context.startActivity(
                    Intent.createChooser(CsvExport.sdilejIntent(uri), context.getString(R.string.export_chooser))
                )
            }
        }
    }) {
        Text(text = stringResource(R.string.export_csv))
    }
}
