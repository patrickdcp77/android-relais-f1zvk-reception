# Guide d'utilisation - Relais F1ZVK Tracker

## 📱 Vue d'ensemble

L'application **Relais F1ZVK Tracker** permet aux radioamateurs français de suivre la couverture géographique du relais radio F1ZVK situé à Achères-la-Forêt (Île-de-France).

## 🚀 Lancer l'application

Après le lancement, vous verrez deux onglets en haut de l'écran:
- **Carte** 🗺️ - Vue cartographique du relais et des radioamateurs
- **Liste** 📋 - Liste détaillée de tous les radioamateurs enregistrés

## 🗺️ Utilisation de la Carte

### Navigation
- **Zoom avant/arrière**: Utilisez le geste de pincement (deux doigts) ou les boutons de zoom
- **Déplacement**: Faites glisser avec un seul doigt pour vous déplacer sur la carte

### Marqueurs
- **Relais F1ZVK**: Marqueur principal avec l'indicatif "F1ZVK - Achères-la-Forêt"
- **Radioamateurs**: Points de couleur avec l'indicatif et la distance en km
- **Cliquer sur un marqueur**: Affiche les détails (indicatif, distance)

### Exemple de lecture
```
Vous voyez: "F5XYZ - Distance: 45.2 km"
Signification: Le radioamateur avec l'indicatif F5XYZ est reçu 
               à environ 45.2 km du relais
```

## 📋 Utilisation de la Liste

La liste affiche tous les radioamateurs enregistrés avec:
- **Indicatif**: Le callsign (ex: F5ABC)
- **Distance**: Distance en km depuis le relais
- **Latitude/Longitude**: Coordonnées GPS précises

Les radioamateurs sont affichés dans l'ordre d'ajout.

## ➕ Ajouter un Radioamateur

### Situation
Vous écoutez le relais et vous reçevez un radioamateur. Vous noter sa position GPS.

### Procédure
1. Cliquez sur le bouton **"+ Ajouter un radioamateur"** (en bas)
2. Une fenêtre de dialogue apparaît avec 3 champs à remplir:

#### 1️⃣ Indicatif
- Entrez l'indicatif de la station (ex: F5XYZ, F1ABC, etc.)
- Exemple: `F5ZXY`

#### 2️⃣ Latitude
- Entrez la latitude en décimales
- Utilisez le point `.` comme séparateur décimal (pas la virgule)
- Exemples valides:
  - `48.8156` (Achères-la-Forêt)
  - `48.851` (Paris)
  - `-33.865` (Sydney)

#### 3️⃣ Longitude
- Entrez la longitude en décimales
- Utilisez le point `.` comme séparateur décimal
- Exemples valides:
  - `2.0333` (Achères-la-Forêt)
  - `2.349` (Paris)
  - `151.211` (Sydney)

### Confirmation
- **Ajouter**: Valide et enregistre le radioamateur
- **Annuler**: Ferme le dialogue sans enregistrer

### Après l'ajout
- Le radioamateur apparaît immédiatement sur la carte
- La liste est mise à jour avec le nouvel enregistrement
- Le compteur dans l'onglet "Liste" s'incrémente

## 🌍 Trouver les Coordonnées GPS

### Avec un téléphone Android
- Utiliser Google Maps
- Appuyer longtemps sur le lieu
- Copier les coordonnées affichées
- Format: latitude, longitude

### Avec un GPS dédié
- La plupart des GPS affichent automatiquement lat/lon
- Format: DDM (Degrés Décimaux Minutes) ou DD (Degrés Décimaux)
- Convertir si nécessaire en degrés décimaux

### Avec Google Maps en ligne
- Entrer l'adresse
- Cliquer sur les coordonnées en bas
- Elles sont copiées automatiquement

### Exemple de conversion
```
Format DMM: 48° 48' 56" N, 2° 2' 0" E
Format DD:  48.8156, 2.0333
```

## 📊 Analyser les Données

### Vue d'ensemble
En observant la carte avec plusieurs radioamateurs, vous pouvez identifier:

1. **Zone de couverture**
   - Où sont les plus proches radioamateurs?
   - Où sont les plus lointains?
   - Y a-t-il des directions préférentielles?

2. **Rayons de couverture**
   - Nord/Sud/Est/Ouest: Observe les distances
   - Présence d'obstacles naturels?
   - Effet de l'urbanisation?

3. **Densité de trafic**
   - Les zones avec plus de points
   - Les heures de pointe

### Exemple d'analyse
```
Si vous voyez:
- 5 radioamateurs à ~30 km au nord
- 2 radioamateurs à ~50 km au sud
- 1 radioamateur à ~100 km à l'est

Conclusion: Meilleure couverture vers le nord
```

## 🔧 Astuces Pratiques

### Géolocalisation précise
- Utilisez Google Maps offline si pas de réseau
- Attendez que le GPS se stabilise (2-3 secondes minimum)
- Vérifiez l'adresse affichée pour confirmer

### Indicatifs
- Notez l'indicatif exactement comme entendu
- Respectez la casse (MAJUSCULES ou minuscules selon les conventions)
- Exemples français courants: F1xxx, F2xxx, F3xxx, F5xxx, F6xxx, F8xxx

### Bonnes pratiques
- Enregistrez les positions pendant les QSO
- Vérifiez les coordonnées avant confirmation
- Notez les anomalies (distance anormale, etc.)

## ❓ Dépannage

### La carte ne charge pas
- Vérifiez la connexion internet
- L'application télécharge les tuiles d'OpenStreetMap
- Les premières cartes prennent du temps

### Erreur de coordonnées
- Utilisez le format **degrés décimaux** (ex: 48.8156)
- Pas d'espaces inutiles
- Utilisez `.` et non `,` comme séparateur décimal
- La latitude doit être entre -90 et 90
- La longitude doit être entre -180 et 180

### Les marqueurs ne s'affichent pas
- Vérifiez que les coordonnées sont valides
- La carte peut avoir besoin d'être zoomée
- Essayez de zoomer sur la zone du radioamateur

### Application lente
- La performance dépend du nombre de points
- Plus vous ajoutez de radioamateurs, plus l'application peut ralentir
- Décharger l'application de ce point devrait aider

## 📝 Notes

- Les données sont conservées en mémoire (pas de sauvegarde automatique)
- Redémarrer l'application réinitialise les données
- Une sauvegarde sur le disque peut être ajoutée dans les futures versions

## 🎯 Cas d'usage

### Scénario 1: Tester la couverture d'un relais
```
Vous écoutez pendant 2 heures
- Vous relevez 15 radioamateurs
- Vous créez 15 points sur la carte
- Vous voyez une couverture principalement vers le nord
- Distance max reçue: 120 km
```

### Scénario 2: Analyser avant une sortie terrain
```
Vous préparez une expédition radio
- Vous consultez la liste existante
- Vous voyez quelles zones sont bien couvertes
- Vous planifiez d'aller dans une zone moins couverte
- Vous notez la distance de chaque point
```

### Scénario 3: Suivre un évènement radio
```
Pendant un week-end radio (Field Day, etc.)
- Les radioamateurs arrivent toute la journée
- Vous ajoutez chaque nouveau callsign
- Vous voyez la carte se remplir en temps réel
- Vous identifiez les zones concentrant plus de participants
```

## 📞 Support

Pour toute question ou problème:
- Consultez ce guide d'utilisation
- Vérifiez les permissions Android (localisation, internet)
- Assurez-vous d'utiliser la dernière version de l'application

---

**Bon tracking! 73 de F1ZVK**

