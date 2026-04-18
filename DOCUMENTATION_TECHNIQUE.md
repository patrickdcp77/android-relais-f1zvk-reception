# Documentation Technique - Relais F1ZVK Tracker

## Architecture Générale

L'application suit une architecture **MVVM** (Model-View-ViewModel) avec Jetpack Compose pour l'interface utilisateur.

```
┌─────────────────────────────────────────┐
│         MainActivity (Activity)          │
│  (Point d'entrée, configuration osm)    │
└────────────┬────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────┐
│    RelaisTrackerApp (Composable)        │
│  (Gestion des onglets et du dialogue)   │
└────────────┬────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────┐
│      RelaisViewModel (ViewModel)        │
│  (State management, logique métier)     │
└────────────┬────────────────────────────┘
             │
     ┌───────┴───────┐
     ▼               ▼
┌─────────────────┐  ┌──────────────────┐
│   MapScreen     │  │ RadioamateursList│
│   AddRadioamateur│ │                  │
│   Dialog        │  │ RadioamateurList │
│                 │  │ Item             │
└─────────────────┘  └──────────────────┘
```

## Structure des Fichiers

```
app/src/main/
├── java/com/example/relais_f1zvk/
│   ├── MainActivity.kt              # Activité principale
│   ├── RelaisViewModel.kt           # Gestion d'état
│   ├── AppConstants.kt              # Constantes globales
│   ├── model/
│   │   └── Relais.kt               # Data classes: Relais, Radioamateur
│   └── ui/
│       ├── map/
│       │   └── MapScreen.kt        # Affichage OpenStreetMap (Osmdroid)
│       ├── components/
│       │   ├── AddRadioamateurDialog.kt  # Dialog d'ajout
│       │   └── RadioamateursList.kt      # Affichage liste
│       └── theme/
│           ├── Theme.kt
│           ├── Color.kt
│           └── Type.kt
└── res/
    └── values/
        ├── strings.xml
        ├── colors.xml
        └── themes.xml
```

## Composants Clés

### 1. RelaisViewModel

**Responsabilités:**
- Gérer l'état du relais principal
- Maintenir la liste des radioamateurs
- Fournir les opérations CRUD (Create, Read, Update, Delete)

**Structures de données:**
```kotlin
private val _relais = mutableStateOf<Relais>()  // État observable
private val _radioamateurs = mutableStateListOf<Radioamateur>()  // Liste observable
```

**Fonctions principales:**
- `addRadioamateur(indicatif, lat, lon)` - Ajoute un RA
- `removeRadioamateur(id)` - Supprime un RA (future)
- `getRadioamateurs()` - Retourne la liste

### 2. Model (Data Classes)

#### Relais
```kotlin
data class Relais(
    val indicatif: String,      // "F1ZVK"
    val latitude: Double,       // 48.8156
    val longitude: Double,      // 2.0333
    val nom: String,            // "Achères-la-Forêt"
    val frequence: String       // "145.550 MHz"
)
```

#### Radioamateur
```kotlin
data class Radioamateur(
    val id: String,                 // UUID unique
    val indicatif: String,          // Callsign
    val latitude: Double,           // Position
    val longitude: Double,          // Position
    val timestamp: Long             // Moment de l'ajout
)
```

**Méthode utilitaire:**
```kotlin
fun distanceKm(relais: Relais): Double
// Calcule la distance selon la formule de Haversine
```

### 3. MapScreen (Osmdroid)

**Utilisation du AndroidView composable:**
```kotlin
AndroidView(
    factory = { context -> MapView(context).apply { ... } },
    update = { mapView -> ... }
)
```

**Composants affichés:**
- Tuiles OpenStreetMap (Mapnik)
- Marqueur du relais (rouge/spécial)
- Marqueurs des radioamateurs

**Paramètres:**
- Zoom initial: 10 (environs à l'échelle régionale)
- Centre: Achères-la-Forêt
- Multi-touch: Activé

### 4. AddRadioamateurDialog

**Composition:**
- OutlinedTextField pour indicatif
- OutlinedTextField pour latitude (Decimal)
- OutlinedTextField pour longitude (Decimal)
- Boutons Ajouter/Annuler

**Validation:**
- Vérification que les champs ne sont pas vides
- Conversion String → Double avec gestion d'exception
- Aucune validation de plage (à améliorer)

## Flux de Données

### Ajout d'un radioamateur

```
1. Utilisateur clique "Ajouter"
   ↓
2. Dialog apparaît
   ↓
3. Utilisateur remplir (indicatif, lat, lon)
   ↓
4. Click "Ajouter"
   ↓
5. MainAcivty appelle viewModel.addRadioamateur()
   ↓
6. ViewModel crée Radioamateur avec ID unique
   ↓
7. ViewModel ajoute à _radioamateurs (MutableList)
   ↓
8. Compose détecte le changement (State automatique)
   ↓
9. MapScreen et RadioamateursList se rafraîchissent
   ↓
10. Dialog se ferme
```

### Affichage sur la carte

```
MapScreen.update() est appelé quand:
1. Les radioamateurs changent
2. Le relais change
3. La composition est rafraîchie

Le update():
1. Nettoie tous les marqueurs (sauf le relais)
2. Crée de nouveaux Marker pour chaque RA
3. Appelle mapView.invalidate() pour redessiner
```

## Calcul de Distance

**Formule de Haversine:**
```
La distance orthodromique (à la surface d'une sphère) entre deux points
est calculée en utilisant:

R = 6371 km (rayon terrestre)

Δσ = 2 × arcsin(√(sin²(Δφ/2) + cos(φ1) × cos(φ2) × sin²(Δλ/2)))

où:
- φ = latitude
- λ = longitude
- Δφ = différence de latitude
- Δλ = différence de longitude

d = R × Δσ
```

**Avantages:**
- Précis pour les distances courtes à moyennes
- Adapté pour les distances terrestres
- Erreur < 0.5% pour la plupart des usages

## Intégration OpenStreetMap (Osmdroid)

### Configuration

**Dans MainActivity.onCreate():**
```kotlin
Configuration.getInstance().load(
    this,
    PreferenceManager.getDefaultSharedPreferences(this)
)
```

**Dépendances:**
```gradle
implementation 'org.osmdroid:osmdroid-android:6.1.18'
implementation 'androidx.preference:preference-ktx:1.2.1'
```

### Permissions Requises

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### Tuiles Disponibles

L'application utilise `TileSourceFactory.MAPNIK` qui fournit:
- Tuiles OpenStreetMap standard
- Mises à jour régulières
- Libre d'accès
- Gratuit

## État et Réactivité

### State Management avec Compose

**Types d'état utilisés:**

1. **mutableStateOf** (dans ViewModel)
   ```kotlin
   val relais = mutableStateOf<Relais>()
   // Observé dans la composition
   ```

2. **mutableStateListOf** (dans ViewModel)
   ```kotlin
   val radioamateurs = mutableStateListOf<Radioamateur>()
   // Notifiée automatiquement lors d'ajout/suppression
   ```

3. **remember** (Local state dans Composable)
   ```kotlin
   val selectedTab = remember { mutableStateOf(0) }
   // État local à la recomposition
   ```

### Cycle de Recomposition

```
ViewModel state change
    ↓
Compose détecte le changement
    ↓
Fonctions @Composable se re-exécutent
    ↓
Seules les parties concernées se rafraîchissent
    ↓
L'interface se met à jour
```

## Améliorations Futures

### Niveau 1 (court terme)
- [ ] Persistance avec SQLite/Room
- [ ] Export en CSV
- [ ] Suppression de radioamateurs
- [ ] Édition de positions

### Niveau 2 (moyen terme)
- [ ] Intégration GPS en temps réel
- [ ] Zones de couverture calculées
- [ ] Historique des mouvements
- [ ] Support multi-relais
- [ ] Synchronisation cloud

### Niveau 3 (long terme)
- [ ] Machine Learning pour prédicton de couverture
- [ ] API REST pour synchronisation
- [ ] Interface web
- [ ] Statistiques avancées

## Performance

### Optimisations Actuelles
- Utilisation de Compose (rendu efficace)
- State management sans re-rendus inutiles
- Markers mises à jour uniquement si changement

### Points de Surveillance
- Nombre de marqueurs sur la carte
- Fréquence des mises à jour (invalidate)
- Taille de la liste des radioamateurs

### Tests Recommandés
- Avec 100+ radioamateurs
- Avec zoom rapide
- Avec network lent
- Avec RAM limitée

## Debugging

### Logs Recommandés
```kotlin
Log.d("MapScreen", "Adding marker: ${ra.indicatif}")
Log.d("ViewModel", "Total RA: ${radioamateurs.size}")
Log.d("Distance", "RA: ${distance}km from relay")
```

### Tools
- Android Studio Logcat
- Layout Inspector (pour vérifier composition)
- Profiler (pour performance)

## Référence des APIs

### Osmdroid
- `MapView` - Widget principal
- `Marker` - Marqueur sur la carte
- `GeoPoint` - Point géographique (lat/lon)
- `TileSourceFactory` - Source de tuiles

### Jetpack Compose
- `@Composable` - Fonction composable
- `@Modifier` - Modifieur de layout
- `mutableStateOf()` - État observable
- `remember {}` - Mémorisation d'état

### Jetpack ViewModel
- `ViewModel` - Conteneur d'état
- `viewModel()` - Factory pour créer instance

---

**Dernière mise à jour:** 2026-04-18

