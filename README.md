# Relais F1ZVK - Tracker Radioamateurs

Application Android pour tracker les positions des radioamateurs reçus sur le relais radio F1ZVK situé à Achères-la-Forêt, en France.

## Objectif

Permet aux radioamateurs de noter la position géographique des stations reçues sur le relais F1ZVK pour déterminer :
- La couverture géographique du relais
- La distance d'accessibilité des différents radioamateurs
- La répartition des stations par zone géographique

## Fonctionnalités

### 🗺️ Carte OpenStreetMap
- Affichage d'une carte centrée sur le relais F1ZVK (Achères-la-Forêt)
- Le relais est marqué sur la carte
- Chaque radioamateur enregistré apparaît comme un point sur la carte
- Distance en kilomètres affichée pour chaque radioamateur

### 📋 Liste des Radioamateurs
- Vue détaillée de tous les radioamateurs enregistrés
- Affichage de l'indicatif, des coordonnées GPS et de la distance depuis le relais
- Calcul automatique de la distance via la formule de Haversine

### ➕ Ajout de Radioamateurs
- Dialog pour enregistrer un nouveau radioamateur reçu
- Saisie de l'indicatif
- Saisie des coordonnées GPS (latitude/longitude)

## Technologies

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Carte**: OpenStreetMap (Osmdroid)
- **Architecture**: MVVM avec ViewModel
- **Minimum SDK**: API 24
- **Target SDK**: API 36

## Structure du Projet

```
app/src/main/java/com/example/relais_f1zvk/
├── MainActivity.kt                 # Point d'entrée de l'application
├── RelaisViewModel.kt              # Gestion de l'état et des données
├── model/
│   └── Relais.kt                   # Modèles Relais et Radioamateur
├── ui/
│   ├── map/
│   │   └── MapScreen.kt            # Affichage de la carte
│   ├── components/
│   │   ├── AddRadioamateurDialog.kt # Dialog d'ajout
│   │   └── RadioamateursList.kt     # Liste des RA
│   └── theme/
│       ├── Theme.kt
│       ├── Color.kt
│       └── Type.kt
```

## Paramètres du Relais

- **Indicatif**: F1ZVK
- **Position**: 48.8156°N, 2.0333°E (Achères-la-Forêt, France)
- **Fréquence**: 145.550 MHz

## Installation

1. Cloner le projet
2. Ouvrir avec Android Studio
3. Compiler et déployer sur un émulateur ou appareil Android (API 24+)

## Permissions Requises

- `INTERNET` - Pour charger les tuiles de la carte
- `ACCESS_FINE_LOCATION` - Pour la géolocalisation
- `ACCESS_COARSE_LOCATION` - Pour la géolocalisation approximative
- `ACCESS_NETWORK_STATE` - Pour vérifier l'état du réseau

## Utilisation

1. **Vue Carte**:
   - Zoom et pan pour explorer la couverture du relais
   - Cliquez sur les marqueurs pour voir les détails

2. **Vue Liste**:
   - Consultez tous les radioamateurs enregistrés
   - Voyez la distance de chaque OM au relais

3. **Ajouter un RA**:
   - Cliquez sur "Ajouter un radioamateur"
   - Saisissez l'indicatif, latitude et longitude
   - Cliquez sur "Ajouter"

## Calcul de Distance

La distance entre le relais et chaque radioamateur est calculée en utilisant la formule de Haversine:
- **Rayon terrestre**: 6371 km
- Conversion en radians de la latitude/longitude
- Calcul de la distance orthodromique (distance à la surface de la sphère)

## Architecture

- **MVVM**: Le ViewModel gère l'état des relais et radioamateurs
- **Compose**: Interface entièrement déclarative
- **State Management**: État réactif avec `mutableStateOf` et `mutableStateListOf`

## Notes de Développement

- La carte utilise Osmdroid avec les tuiles Mapnik d'OpenStreetMap
- Les données sont stockées en mémoire (pas de persistance pour l'instant)
- La localisation utilisateur pourrait être ajoutée pour une intégration GPS en temps réel

## Futures Améliorations

- [ ] Persistance des données (SQLite/Room)
- [ ] Export des données en CSV/KML
- [ ] Intégration GPS en temps réel
- [ ] Affichage des zones de couverture prédites
- [ ] Animation des traces
- [ ] Support des multiples relais
- [ ] Historique des positions

