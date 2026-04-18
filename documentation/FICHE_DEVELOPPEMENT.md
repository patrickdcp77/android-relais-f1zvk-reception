# Fiche de Developpement - Application Relais F1ZVK

**Date de creation :** 2026-04-19
**Version :** 1.0
**Auteur :** Patrick K.
**Indicatif relais :** F1ZVK - Acheres-la-Foret (48.35831, 2.57222)

---

## 1. Objectif de l'application

Permettre aux radioamateurs d'enregistrer sur une carte OpenStreetMap la position geographique des stations recues sur le relais F1ZVK. Au fil du temps, la carte se peuple de points indiquant les zones de couverture du relais, avec la distance calculee automatiquement entre le relais et chaque radioamateur enregistre.

---

## 2. Environnement technique

| Element           | Valeur                          |
|-------------------|---------------------------------|
| Langage           | Kotlin 2.2.10                   |
| UI Framework      | Jetpack Compose (BOM 2026.02.01)|
| Carte             | Osmdroid 6.1.18 (OpenStreetMap) |
| Architecture      | MVVM                            |
| Persistance       | SharedPreferences + Gson 2.10.1 |
| AGP               | 9.1.1                           |
| SDK min           | API 24 (Android 7.0)            |
| SDK cible         | API 36                          |
| Java              | VERSION_11                      |
| Build system      | Gradle (Kotlin DSL)             |

---

## 3. Structure du projet

```
app/src/main/java/com/example/relais_f1zvk/
|
|-- AppConstants.kt                    Constantes globales (coord relais, zoom, rayon terre)
|-- MainActivity.kt                    Point d'entree, orchestration de l'UI Compose
|-- RelaisViewModel.kt                 ViewModel MVVM : etat et logique metier
|-- RelaisViewModelFactory.kt          Factory pour injecter le repository dans le ViewModel
|
|-- model/
|   |-- Relais.kt                      Data class Relais + data class Radioamateur
|                                      Methode distanceKm() via formule Haversine
|
|-- data/
|   |-- RadioamateurRepository.kt      Persistance SharedPreferences + Gson (CRUD)
|
|-- ui/
|   |-- map/
|   |   |-- MapScreen.kt              Carte osmdroid (AndroidView dans Compose)
|   |                                  Marqueur relais, marqueurs RA, events tactiles
|   |
|   |-- components/
|   |   |-- AddRadioamateurDialog.kt  Dialogue saisie indicatif (position via carte)
|   |   |-- RadioamateursList.kt      Liste des RA avec distance et bouton suppression
|   |
|   |-- theme/
|       |-- Color.kt / Theme.kt / Type.kt   Theme Material3
|
app/src/main/res/drawable/
|-- ic_relais_antenne.xml              Icone vecteur antenne rouge (marqueur relais)
```

---

## 4. Dependances principales

```toml
osmdroid          = "6.1.18"   # Carte OpenStreetMap dans Android
gson              = "2.10.1"   # Serialisation JSON pour la persistance
viewmodel         = "2.8.0"    # Lifecycle ViewModel + Compose integration
preference-ktx    = "1.2.1"   # Configuration osmdroid (UserAgent)
material-icons-extended        # Icones Material (delete, etc.)
```

---

## 5. Architecture MVVM

```
MainActivity (Compose)
    |
    |-- RelaisTrackerApp (Composable)
            |
            |-- RelaisViewModel  <---  RelaisViewModelFactory (injecte Repository)
            |       |-- relais : State<Relais>
            |       |-- radioamateurs : SnapshotStateList<Radioamateur>
            |       |-- addRadioamateur(), removeRadioamateur(), clearAll()
            |
            |-- RadioamateurRepository
                    |-- SharedPreferences + Gson
                    |-- loadAll(), saveAll(), add(), remove(), clear()
```

---

## 6. Fonctionnalites implementees

### 6.1 Carte (onglet "Carte")

- Carte OpenStreetMap centree sur F1ZVK (zoom 10 par defaut)
- **Marqueur relais** : icone antenne rouge vecteur (ic_relais_antenne.xml)
  - Toujours affiche au premier plan (ajoute en dernier dans les overlays)
  - Clic : affiche infos (indicatif, frequence)
- **Marqueurs RA** : marqueur standard osmdroid
  - **Appui long** sur la carte : ouvre le dialogue d'ajout (indicatif uniquement, position capturee automatiquement)
  - **Clic sur un marqueur RA** : ouvre dialogue d'information (distance, position GPS)
    - Depuis ce dialogue : bouton "Supprimer..." avec 2e confirmation obligatoire

### 6.2 Liste (onglet "Liste")

- Affichage de tous les RA enregistres
- Chaque entree : indicatif + distance (km) + lat/lon
- Bouton corbeille individuel par RA
- Bouton "Tout effacer" (avec confirmation) si la liste n'est pas vide

### 6.3 Calcul de distance

Formule de Haversine implementee dans `Radioamateur.distanceKm(relais)` :

```
R = 6371 km
dLat = lat2 - lat1 (radians)
dLon = lon2 - lon1 (radians)
a = sin(dLat/2)^2 + cos(lat1)*cos(lat2)*sin(dLon/2)^2
distance = R * 2 * atan2(sqrt(a), sqrt(1-a))
```

### 6.4 Persistance des donnees

- Stockage : `SharedPreferences` (fichier prive "relais_f1zvk_prefs")
- Format : JSON via Gson (liste de Radioamateur serialisee)
- Chargement automatique au demarrage du ViewModel (bloc `init`)
- Sauvegarde systematique apres chaque ajout ou suppression

---

## 7. Interactions tactiles sur la carte

| Geste                  | Action                                      |
|------------------------|---------------------------------------------|
| Pincement (2 doigts)   | Zoom avant / arriere                        |
| Glisser (1 doigt)      | Deplacement sur la carte                    |
| Appui long (carte)     | Capture position -> dialogue ajout RA       |
| Clic (marqueur RA)     | Dialogue infos : distance + position GPS    |
| Depuis dialogue infos  | Bouton "Supprimer..." -> 2e confirmation    |

---

## 8. Ordre de rendu des overlays osmdroid

```
Index 0 : MapEventsOverlay  (detection appui long / clic)
Index 1..N : Marqueurs RA   (un par radioamateur enregistre)
Index N+1 : Marqueur relais (toujours en dernier = toujours devant)
```

A chaque mise a jour Compose, le `update {}` de `AndroidView` :
1. Supprime tous les overlays sauf l'index 0 (MapEventsOverlay)
2. Recrée les marqueurs RA
3. Recrée le marqueur relais en dernier

---

## 9. Permissions Android

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

Seul `INTERNET` est indispensable pour charger les tuiles de la carte.
La localisation n'est pas utilisee automatiquement (saisie manuelle via carte).

---

## 10. Generation de l'APK

### Build debug (development)

```bash
./gradlew assembleDebug
```

Produit deux fichiers :
- `app/build/outputs/apk/debug/app-debug.apk`  (build standard)
- `app/build/outputs/apk/share/RX_F1ZVK_v1.0.apk`  (copie renommee pour diffusion)

La tache `renameDebugApk` est declenchee automatiquement apres `assembleDebug` via `afterEvaluate { finalizedBy(...) }`.

### Mettre a jour le numero de version

Dans `app/build.gradle.kts` :

```kotlin
val appVersionName = "1.1"   // modifier ici
```

Le nom du fichier APK de partage se met a jour automatiquement.

---

## 11. Donnees du relais

| Champ      | Valeur                  |
|------------|-------------------------|
| Indicatif  | F1ZVK                   |
| Nom        | Acheres-la-Foret        |
| Latitude   | 48.35831                |
| Longitude  | 2.57222                 |
| Frequence  | 145.550 MHz             |

Toutes ces valeurs sont centralisees dans `AppConstants.kt`.

---

## 12. Evolutions possibles

| Priorite | Fonctionnalite                        |
|----------|---------------------------------------|
| Haute    | Export CSV de la liste des RA         |
| Haute    | Affichage de l'azimut (cap relais->RA)|
| Moyenne  | Filtre par distance (> X km)          |
| Moyenne  | Support multi-relais                  |
| Basse    | Synchronisation cloud                 |
| Basse    | Prediction de couverture (ML)         |

---

*Document genere le 2026-04-19 - F1ZVK Tracker v1.0*

