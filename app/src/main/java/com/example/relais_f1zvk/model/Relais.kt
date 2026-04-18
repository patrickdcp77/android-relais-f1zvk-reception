package com.example.relais_f1zvk.model

import com.example.relais_f1zvk.AppConstants

data class Relais(
    val indicatif: String,
    val latitude: Double,
    val longitude: Double,
    val nom: String,
    val frequence: String = ""
)

data class Radioamateur(
    val id: String,
    val indicatif: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun distanceKm(relais: Relais): Double {
        return calculateDistance(this.latitude, this.longitude, relais.latitude, relais.longitude)
    }

    companion object {
        // Formule de Haversine pour calculer la distance entre deux points
        private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val R = AppConstants.EARTH_RADIUS_KM
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                    Math.sin(dLon / 2) * Math.sin(dLon / 2)
            val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
            return R * c
        }
    }
}

