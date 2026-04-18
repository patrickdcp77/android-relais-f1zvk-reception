# Checklist QA - Relais F1ZVK Tracker

## ✅ Avant de Déployer

Utilisez cette checklist pour valider la version avant mise en production.

---

## 🔧 Compilation et Build

- [ ] `./gradlew clean` s'exécute sans erreur
- [ ] `./gradlew assembleDebug` réussit
- [ ] `./gradlew assembleRelease` réussit (si applicable)
- [ ] Aucun warning de compilation (à part deprecated API si nécessaire)
- [ ] APK généré dans `app/build/outputs/apk/`

### Commandes:
```bash
cd /home/patrick/relais_f1zvk
./gradlew clean assembleDebug
```

---

## 📱 Déploiement

### Android Emulator
```bash
# List available devices
emulator -list-avds

# Start emulator
emulator -avd <device_name>

# Install APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Launch app
adb shell am start -n com.example.relais_f1zvk/.MainActivity
```

### Vérification Permissions
- [ ] App peut accéder à Internet (essai MAP)
- [ ] Permissions de localisation demandées
- [ ] App en veille/arrière-plan: pas de crash

---

## 🗺️ Fonctionnalités - Vue Carte

### Initial Load
- [ ] Carte s'affiche
- [ ] Centrée sur Achères-la-Forêt
- [ ] Tuiles OpenStreetMap visibles
- [ ] Zoom par défaut: ~10 (vue régionale)

### Interaction
- [ ] Pan (glisser) fonctionne
- [ ] Zoom avant/arrière (pinch) fonctionne
- [ ] Marqueurs visibles sur la carte
- [ ] Clic sur marqueur affiche info

### Marqueur Relais
- [ ] Visible sur la carte
- [ ] Position correcte (48.8156, 2.0333)
- [ ] Titre: "F1ZVK - Achères-la-Forêt"
- [ ] Description: "Fréquence: 145.550 MHz"

---

## ➕ Ajouter un Radioamateur

### Test 1: Interface
- [ ] Cliquer "Ajouter" affiche le dialog
- [ ] 3 champs: indicatif, lat, lon
- [ ] Boutons "Ajouter" et "Annuler"
- [ ] Fermer dialog avec "Annuler" fonctionne

### Test 2: Données Valides
```
Indicatif: F5XYZ
Latitude:  48.850
Longitude: 2.350
```
- [ ] Clique "Ajouter"
- [ ] Nouveau marqueur apparaît sur carte
- [ ] Distance calculée et affichée
- [ ] Dialog se ferme

### Test 3: Validation
- [ ] Laisser champs vides → "Ajouter" désactivé (ou error)
- [ ] Latitude invalide (ex: "abc") → error
- [ ] Longitude invalide → error
- [ ] Latitude > 90 → devrait être rejeté (amélioration future)

### Test 4: Calcul Distance
```
Pour Paris (48.851, 2.349):
Distance attendue: ~7-8 km de F1ZVK
```
- [ ] Distance affichée est raisonnable
- [ ] Format: "Distance: X.X km"

### Test 5: Multiples Ajouts
- [ ] Ajouter 5 radioamateurs différents
- [ ] Chaque nouveau apparaît sur la carte
- [ ] Aucun n'écrase les autres
- [ ] Tous visibles ensemble

---

## 📋 Vue Liste

### Affichage
- [ ] Onglet "Liste (N)" affiche le bon compteur
- [ ] Liste affiche tous les RA ajoutés
- [ ] Chaque entrée affiche:
  - [ ] Indicatif
  - [ ] Distance (km)
  - [ ] Latitude
  - [ ] Longitude

### Performance
- [ ] Scroll fluide avec 10+ entries
- [ ] Scroll fluide avec 50+ entries
- [ ] Pas de crash avec 100+ entries

### Synchronisation
- [ ] Ajouter en vue carte → apparaît immédiatement en liste
- [ ] Switcher onglets → données conservées
- [ ] Compteur en haut se met à jour

---

## 🎨 Interface Utilisateur

### Layout
- [ ] Pas de crash lors de rotation écran (portrait/landscape)
- [ ] Boutons accessibles et cliquables
- [ ] Texte lisible (taille police OK)
- [ ] Couleurs Material Design 3 appliquées

### Navigation
- [ ] Onglet "Carte" → MapScreen affiché
- [ ] Onglet "Liste" → ListView affichée
- [ ] Switch fluide entre onglets
- [ ] État préservé lors du switch

### Responsive
- [ ] Test sur écran petit (4 pouces)
- [ ] Test sur écran moyen (5-6 pouces)
- [ ] Test sur écran grande (7+ pouces)
- [ ] Test sur tablette (si possible)

---

## 🔍 Cas Limites

### Données Extrêmes
- [ ] Latitude: -90.0 (Pôle sud)
- [ ] Latitude: +90.0 (Pôle nord)
- [ ] Longitude: -180.0 (antim. Int date)
- [ ] Longitude: +180.0 (antim. Int date)
- [ ] Distances correctement calculées

### Performance Stress
- [ ] Ajouter 100 radioamateurs
- [ ] Ajouter 1000 radioamateurs (test limite)
- [ ] App ne crash pas
- [ ] Peut ralentir mais reste utilisable
- [ ] Zoom fonctionne encore

### Format Décimal
- [ ] Nombre de décimales varié:
  - [ ] 48 (pas de décimales)
  - [ ] 48.8 (1 décimale)
  - [ ] 48.81 (2 décimales)
  - [ ] 48.8156 (4 décimales)
  - [ ] 48.81563214 (beaucoup)
- [ ] Toutes converties correctement

---

## 📊 Calculs

### Distance Haversine
```
Test: F1ZVK (48.8156, 2.0333) vers Paris (48.8566, 2.3522)
Distance attendue: ~28-30 km
Tolérance: ±5%
```
- [ ] Distance affichée: ~28-30 km
- [ ] Formule correcte (voir doc technique)

### Exemples de Test
| De | À | Attendu | Actuels |
|----|---|---------|---------|
| F1ZVK | F1ZVK | 0.0 | ? |
| F1ZVK | Paris | ~28 | ? |
| F1ZVK | Lyon | ~390 | ? |
| F1ZVK | Marseille | ~660 | ? |
| F1ZVK | Bordeaux | ~515 | ? |

---

## 🔐 Sécurité et Permissions

- [ ] App demande permission INTERNET
- [ ] App demande permission LOCATION (fine)
- [ ] App demande permission LOCATION (coarse)
- [ ] App fonctionne si permissions refusées (graceful)
- [ ] Pas de crash si permission révoquée

---

## ♿ Accessibilité

- [ ] Contraste suffisant (texte sur fond)
- [ ] Taille minimum texte: 14sp
- [ ] Boutons suffisamment grands (48dp min)
- [ ] Labels pour TextField
- [ ] Navigation au clavier fonctionne

---

## 🌐 Réseau

### Sans Internet
- [ ] Carte ne charge pas les tuiles (attendu)
- [ ] Pas de crash critique
- [ ] Message d'erreur acceptable

### Internet Lent
- [ ] Tuiles de carte se chargent progressivement
- [ ] App reste responsive
- [ ] Pas de timeout

### Connexion Instable
- [ ] Switch WiFi ↔ Données: OK
- [ ] Pas de crash lors du changement
- [ ] Carte se met à jour

---

## 📊 Données

### Sauvegarde
- [ ] Ajouter 5 RA
- [ ] Fermer app complètement
- [ ] Relancer app
- [ ] RA devraient être toujours là (si persistance ajoutée)
- [ ] Note actuelle: données EN MÉMOIRE (vont être perdues)

---

## 🐛 Problèmes Connus (Version 1.0)

- ⚠️ Pas de persistance (données perdues au redémarrage)
- ⚠️ Pas de suppression de RA (impossible d'effacer)
- ⚠️ Pas d'édition de position
- ⚠️ Pas de validation de plage de lat/lon
- ⚠️ Pas d'export de données

**Note**: Ces limitations seront adressées en v1.1+

---

## 📝 Test Report Template

```
=== QA Report v1.0 ===
Date: YYYY-MM-DD
Testeur: [Nom]
Build: app-debug.apk
Device: [Modèle]
OS: Android [Version]

PASS/FAIL:
- Compilation: [   ]
- Carte: [   ]
- Ajout RA: [   ]
- Liste: [   ]
- UI: [   ]
- Calculs: [   ]

Issues:
1. [Description]
2. [Description]

Notes:
[Observations générales]
```

---

## 🎯 Critères d'Acceptation

Pour marquer comme **READY FOR RELEASE**, tous les cases doivent être ✅:

- [ ] Build compilation: ✅ SUCCESS
- [ ] Aucun crash: ✅ NO CRASHES
- [ ] Carte: ✅ FUNCTIONAL
- [ ] Ajout RA: ✅ WORKING
- [ ] Liste: ✅ SYNCHRONIZED
- [ ] UI: ✅ NO LAYOUT ISSUES
- [ ] Distance: ✅ ACCURATE
- [ ] Performance: ✅ ACCEPTABLE

---

**Version**: 1.0
**Dernière mise à jour**: 2026-04-18
**Status de Checklist**: À UTILISER AVANT CHAQUE RELEASE

