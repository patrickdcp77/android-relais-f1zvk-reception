package com.example.relais_f1zvk

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.relais_f1zvk.data.RadioamateurRepository
import com.example.relais_f1zvk.model.Radioamateur
import com.example.relais_f1zvk.model.Relais

class RelaisViewModel(private val repository: RadioamateurRepository) : ViewModel() {
    private val _relais = mutableStateOf(
        Relais(
            indicatif = AppConstants.RELAIS_INDICATIF,
            latitude = AppConstants.RELAIS_LATITUDE,
            longitude = AppConstants.RELAIS_LONGITUDE,
            nom = AppConstants.RELAIS_NOM,
            frequence = AppConstants.RELAIS_FREQUENCE
        )
    )
    val relais = _relais

    private val _radioamateurs = mutableStateListOf<Radioamateur>()
    val radioamateurs = _radioamateurs

    init {
        // Charger les données sauvegardées au démarrage
        _radioamateurs.addAll(repository.loadAll())
    }

    fun addRadioamateur(indicatif: String, latitude: Double, longitude: Double) {
        val ra = Radioamateur(
            id = System.currentTimeMillis().toString(),
            indicatif = indicatif.uppercase(),
            latitude = latitude,
            longitude = longitude
        )
        _radioamateurs.add(ra)
        repository.saveAll(_radioamateurs.toList())
    }

    fun removeRadioamateur(id: String) {
        _radioamateurs.removeAll { it.id == id }
        repository.saveAll(_radioamateurs.toList())
    }

    fun clearAll() {
        _radioamateurs.clear()
        repository.clear()
    }

    fun getRadioamateurs(): List<Radioamateur> = _radioamateurs.toList()
}
