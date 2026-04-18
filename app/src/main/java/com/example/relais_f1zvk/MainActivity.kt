package com.example.relais_f1zvk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.relais_f1zvk.model.Radioamateur
import com.example.relais_f1zvk.ui.components.AddRadioamateurDialog
import com.example.relais_f1zvk.ui.components.RadioamateursList
import com.example.relais_f1zvk.ui.map.MapScreen
import com.example.relais_f1zvk.ui.theme.Relais_f1zvkTheme
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(this, androidx.preference.PreferenceManager.getDefaultSharedPreferences(this))
        enableEdgeToEdge()
        setContent {
            Relais_f1zvkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RelaisTrackerApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun RelaisTrackerApp(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: RelaisViewModel = viewModel(factory = RelaisViewModelFactory(context))
    val selectedTab = remember { mutableStateOf(0) }
    // Position choisie sur la carte via appui long
    val pendingGeoPoint = remember { mutableStateOf<GeoPoint?>(null) }
    // Radioamateur sélectionné via clic sur marqueur carte (dialogue d'information)
    val selectedRadioamateur = remember { mutableStateOf<Radioamateur?>(null) }
    // 2e étape: confirmation explicite de suppression
    val showDeleteRadioamateurConfirm = remember { mutableStateOf(false) }
    val showClearConfirm = remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab.value) {
            Tab(
                selected = selectedTab.value == 0,
                onClick = { selectedTab.value = 0 },
                text = { Text("Carte") }
            )
            Tab(
                selected = selectedTab.value == 1,
                onClick = { selectedTab.value = 1 },
                text = { Text("Liste (${viewModel.radioamateurs.size})") }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab.value) {
                0 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        MapScreen(
                            relais = viewModel.relais.value,
                            radioamateurs = viewModel.radioamateurs,
                            context = context,
                            onMapLongPress = { geoPoint ->
                                pendingGeoPoint.value = geoPoint
                            },
                            onRadioamateurMarkerClick = { selectedRa ->
                                selectedRadioamateur.value = selectedRa
                                showDeleteRadioamateurConfirm.value = false
                            },
                            modifier = Modifier.weight(1f)
                        )
                        // Indication pour l'utilisateur
                        Text(
                            text = "Appui long: ajouter un RA | Clic sur un point RA: voir distance",
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        )
                    }
                }
                1 -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        RadioamateursList(
                            radioamateurs = viewModel.radioamateurs,
                            relais = viewModel.relais.value,
                            onDelete = { id -> viewModel.removeRadioamateur(id) },
                            modifier = Modifier.weight(1f)
                        )
                        if (viewModel.radioamateurs.isNotEmpty()) {
                            Button(
                                onClick = { showClearConfirm.value = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text("Tout effacer")
                            }
                        }
                    }
                }
            }

            // Dialog d'information après sélection d'un RA sur la carte
            selectedRadioamateur.value?.let { selectedRa ->
                val distanceKm = selectedRa.distanceKm(viewModel.relais.value)
                if (!showDeleteRadioamateurConfirm.value) {
                    AlertDialog(
                        onDismissRequest = { selectedRadioamateur.value = null },
                        title = { Text("Détails radioamateur") },
                        text = {
                            Text(
                                "Indicatif: ${selectedRa.indicatif}\n" +
                                        String.format("Distance au relais: %.1f km\n", distanceKm) +
                                        String.format("Position: %.5f, %.5f", selectedRa.latitude, selectedRa.longitude)
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showDeleteRadioamateurConfirm.value = true
                            }) {
                                Text("Supprimer...", color = Color.Red)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { selectedRadioamateur.value = null }) {
                                Text("Fermer")
                            }
                        }
                    )
                }
            }

            // 2e confirmation: suppression d'un RA depuis son point sur la carte
            if (showDeleteRadioamateurConfirm.value && selectedRadioamateur.value != null) {
                val selectedRa = selectedRadioamateur.value!!
                AlertDialog(
                    onDismissRequest = { showDeleteRadioamateurConfirm.value = false },
                    title = { Text("Confirmer la suppression") },
                    text = { Text("Supprimer ${selectedRa.indicatif} ?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.removeRadioamateur(selectedRa.id)
                            showDeleteRadioamateurConfirm.value = false
                            selectedRadioamateur.value = null
                        }) {
                            Text("Supprimer", color = Color.Red)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteRadioamateurConfirm.value = false }) {
                            Text("Annuler")
                        }
                    }
                )
            }

            // Dialog d'ajout déclenché par l'appui long sur la carte
            pendingGeoPoint.value?.let { geoPoint ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    AddRadioamateurDialog(
                        latitude = geoPoint.latitude,
                        longitude = geoPoint.longitude,
                        onAddRadioamateur = { indicatif ->
                            viewModel.addRadioamateur(indicatif, geoPoint.latitude, geoPoint.longitude)
                            pendingGeoPoint.value = null
                        },
                        onDismiss = { pendingGeoPoint.value = null }
                    )
                }
            }

            // Dialog de confirmation pour effacer tout
            if (showClearConfirm.value) {
                AlertDialog(
                    onDismissRequest = { showClearConfirm.value = false },
                    title = { Text("Confirmer la suppression") },
                    text = { Text("Supprimer tous les radioamateurs enregistrés ?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.clearAll()
                            showClearConfirm.value = false
                        }) { Text("Supprimer", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearConfirm.value = false }) { Text("Annuler") }
                    }
                )
            }
        }
    }
}