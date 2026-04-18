package com.example.relais_f1zvk.data

import android.content.Context
import android.content.SharedPreferences
import com.example.relais_f1zvk.model.Radioamateur
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class RadioamateurRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("relais_f1zvk_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_RADIOAMATEURS = "radioamateurs"
    }

    fun loadAll(): List<Radioamateur> {
        val json = prefs.getString(KEY_RADIOAMATEURS, null) ?: return emptyList()
        val type = object : TypeToken<List<Radioamateur>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }

    fun saveAll(radioamateurs: List<Radioamateur>) {
        val json = gson.toJson(radioamateurs)
        prefs.edit().putString(KEY_RADIOAMATEURS, json).apply()
    }

    fun add(radioamateur: Radioamateur) {
        val current = loadAll().toMutableList()
        current.add(radioamateur)
        saveAll(current)
    }

    fun remove(id: String) {
        val current = loadAll().toMutableList()
        current.removeAll { it.id == id }
        saveAll(current)
    }

    fun clear() {
        prefs.edit().remove(KEY_RADIOAMATEURS).apply()
    }
}

