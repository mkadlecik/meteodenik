package cz.utb.meteodenik.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nactiBitmapu

@Composable
fun VyberObrazkuProMesto(
    ulozenaAdresa: String?,
    onVybrano: (Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vyber = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onVybrano(uri)
        }
    }
    Column(modifier = modifier) {
        Button(onClick = { vyber.launch(arrayOf("image/*")) }) {
            Text(stringResource(R.string.vyber_obrazek))
        }
        if (ulozenaAdresa != null) {
            Spacer(modifier = Modifier.height(8.dp))
            NahledObrazku(uri = ulozenaAdresa.toUri())
        }
    }
}

@Composable
fun NahledObrazku(uri: Uri, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(uri) {
        bitmap = nactiBitmapu(context, uri)
    }

    bitmap?.let { b ->
        Image(
            bitmap = b.asImageBitmap(),
            contentDescription = stringResource(R.string.obrazek_mesta),
            modifier = modifier.size(120.dp),
        )
    }
}
