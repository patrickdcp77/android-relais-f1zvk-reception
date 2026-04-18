package com.example.relais_f1zvk

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.relais_f1zvk.data.RadioamateurRepository

class RelaisViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RelaisViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RelaisViewModel(RadioamateurRepository(context)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

