package cz.utb.meteodenik.ui.mesta

import android.content.ContentUris
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _vysledekText = MutableStateFlow("")
    val vysledekText: StateFlow<String> = _vysledekText.asStateFlow()

    fun nactiVsechna() {
        viewModelScope.launch {
            val typ = klient.typ(MestaKontrakt.URI_MESTA)
            Log.d("Provider", "Typ seznamu: $typ")
            runCatching {
                val seznam = klient.precti(MestaKontrakt.URI_MESTA)
                val text = seznam.joinToString("\n") { mesto ->
                    val teplotaStr = mesto.teplota?.let { String.format("%.1f °C", it) } ?: "bez měření"
                    "${mesto.id}: ${mesto.nazev} ($teplotaStr)"
                }
                _vysledekText.value = text.ifEmpty { "Žádná města v databázi" }
            }.onFailure { e ->
                _vysledekText.value = e.message ?: "Chyba při čtení"
            }
        }
    }

    fun nactiJeden(id: Long = 2L) {
        viewModelScope.launch {
            val uri = ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, id)
            val typ = klient.typ(uri)
            Log.d("Provider", "Typ položky: $typ")
            runCatching {
                val seznam = klient.precti(uri)
                val mesto = seznam.firstOrNull()
                if (mesto != null) {
                    val teplotaStr = mesto.teplota?.let { String.format("%.1f °C", it) } ?: "bez měření"
                    _vysledekText.value = "${mesto.id}: ${mesto.nazev} ($teplotaStr)"
                } else {
                    _vysledekText.value = "Město s ID $id nenalezeno"
                }
            }.onFailure { e ->
                _vysledekText.value = e.message ?: "Chyba při čtení"
            }
        }
    }

    fun nactiNeznamou() {
        viewModelScope.launch {
            val neplatneUri = "content://cz.utb.meteodenik.provider/pocasi".toUri()
            runCatching {
                klient.precti(neplatneUri)
            }.onFailure { e ->
                _vysledekText.value = e.message ?: "Neznámé URI"
            }
        }
    }
}
