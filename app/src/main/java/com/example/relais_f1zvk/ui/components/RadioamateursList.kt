package com.example.relais_f1zvk.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.relais_f1zvk.model.Radioamateur
import com.example.relais_f1zvk.model.Relais

@Composable
fun RadioamateursList(
    radioamateurs: List<Radioamateur>,
    relais: Relais,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (radioamateurs.isEmpty()) {
        Card(
            modifier = modifier.padding(16.dp),
            colors = CardDefaults.cardColors()
        ) {
            Text(
                text = "Aucun radioamateur enregistré.\nCommencez par ajouter les OM reçus sur le relais.",
                modifier = Modifier.padding(16.dp)
            )
        }
    } else {
        LazyColumn(modifier = modifier) {
            items(radioamateurs, key = { it.id }) { ra ->
                RadioamateurListItem(ra, relais, onDelete)
            }
        }
    }
}

@Composable
private fun RadioamateurListItem(
    radioamateur: Radioamateur,
    relais: Relais,
    onDelete: (String) -> Unit
) {
    val distance = radioamateur.distanceKm(relais)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ListItem(
                headlineContent = { Text(radioamateur.indicatif) },
                supportingContent = {
                    Text(
                        String.format(
                            "Distance: %.1f km\nLat: %.4f, Lon: %.4f",
                            distance,
                            radioamateur.latitude,
                            radioamateur.longitude
                        )
                    )
                },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onDelete(radioamateur.id) }) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Supprimer ${radioamateur.indicatif}",
                    tint = Color.Red
                )
            }
        }
    }
}
