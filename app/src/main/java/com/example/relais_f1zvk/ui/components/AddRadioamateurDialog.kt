package com.example.relais_f1zvk.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddRadioamateurDialog(
    latitude: Double,
    longitude: Double,
    onAddRadioamateur: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatif = remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    // Mettre le focus sur le champ indicatif à l'ouverture
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Card(
        modifier = modifier.fillMaxWidth().padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Nouveau radioamateur",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = String.format("Position: %.5f, %.5f", latitude, longitude),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            OutlinedTextField(
                value = indicatif.value,
                onValueChange = { indicatif.value = it.uppercase() },
                label = { Text("Indicatif (ex: F5XYZ)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Button(
                    onClick = {
                        if (indicatif.value.isNotBlank()) {
                            onAddRadioamateur(indicatif.value.trim())
                        }
                    },
                    enabled = indicatif.value.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ajouter")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Annuler")
                }
            }
        }
    }
}
