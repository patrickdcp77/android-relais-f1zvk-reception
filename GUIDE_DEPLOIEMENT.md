# Guide de Déploiement - Relais F1ZVK Tracker

## 📋 Prérequis

- [x] Android Studio 2024.1+ installé
- [x] SDK Android 24-36 installé
- [x] Java 11+ disponible
- [x] Gradle 9.3.1+
- [x] Connexion Internet

---

## 🔨 1. Build Debug (Développement)

### Compiler l'APK debug

```bash
cd /home/patrick/relais_f1zvk
./gradlew clean assembleDebug
```

**Résultat**: `app/build/outputs/apk/debug/app-debug.apk`

### Installation sur émulateur/appareil

```bash
# Lister les devices disponibles
adb devices

# Installer APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Lancer l'app
adb shell am start -n com.example.relais_f1zvk/.MainActivity
```

---

## 🚀 2. Build Release (Production)

### Configuration Keystore

**Important**: Avant de builder une release, créer une clé de signature.

#### Créer un nouveau keystore (une seule fois)

```bash
keytool -genkey -v -keystore release.keystore -alias relais_f1zvk \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass [PASSWORD] -keypass [PASSWORD]
```

Remplacer `[PASSWORD]` par un mot de passe sécurisé (min 6 caractères).

#### Copier le keystore

```bash
cp release.keystore /home/patrick/relais_f1zvk/app/
```

### Configurer Gradle pour signing

Éditer `app/build.gradle.kts`:

```gradle
signingConfigs {
    release {
        storeFile = file("release.keystore")
        storePassword = "YOUR_PASSWORD"
        keyAlias = "relais_f1zvk"
        keyPassword = "YOUR_PASSWORD"
    }
}

buildTypes {
    release {
        signingConfig = signingConfigs.release
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

### Build Release

```bash
cd /home/patrick/relais_f1zvk
./gradlew clean assembleRelease
```

**Résultat**: `app/build/outputs/apk/release/app-release.apk`

---

## 📦 3. Distribution

### Option A: Google Play Store

#### 1. Créer un compte développeur
- Aller sur https://play.google.com/console
- Créer un compte et accepter les conditions
- Payer les frais ($25 une seule fois)

#### 2. Créer une application
- Cliquer "Créer une application"
- Entrer le nom: "Relais F1ZVK Tracker"
- Sélectionner catégorie: "Outils" ou "Cartes et navigation"
- Completer le formulaire

#### 3. Uploader l'APK
- Aller dans "Version de test interne"
- Cliquer "Créer une version"
- Uploader `app-release.apk`
- Remplir:
  - Version name: 1.0
  - Release notes: "Version initiale"

#### 4. Test et Publication
- Inviter testeurs
- Attendre approbation (24-48h)
- Publier en production

### Option B: Distribution Directe

#### 1. GitHub Releases
```bash
git tag v1.0
git push origin v1.0
# Upload APK via GitHub interface
```

#### 2. Distribution par Email
- Envoyer `app-release.apk` directement

#### 3. Site Web Personnel
- Héberger APK sur site web
- Créer QR code vers le fichier

### Option C: F-Droid (Distribution Open Source)

```bash
# Créer fork sur GitHub
git clone https://github.com/f-droid/fdroiddata.git
cd fdroiddata
# Ajouter définition dans metadata/com.example.relais_f1zvk.yml
git push
# Soumettre pull request
```

---

## ✅ Vérification Avant Publication

### Checklist
- [ ] Build compilation: SUCCESS
- [ ] APK signé correctement
- [ ] Taille raisonnable (< 50MB attendu)
- [ ] Version incremented (1.0, 1.1, etc)
- [ ] Changelog complété
- [ ] Permissions justifiées
- [ ] Tests QA complétés

### Taille APK
```bash
ls -lh app/build/outputs/apk/release/app-release.apk
# Expected: ~10-15 MB
```

### Vérification Signature
```bash
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
# Should show: jar verified
```

---

## 🔄 Mise à Jour (v1.1+)

### Version Bumping

Éditer `app/build.gradle.kts`:

```gradle
android {
    // ...
    defaultConfig {
        // ...
        versionCode = 2  // Incrémenter
        versionName = "1.1"  // Nouvelle version
    }
}
```

### Changelog pour v1.1

```markdown
## v1.1 (2026-05-20)
- Ajout persistance des données
- Export en CSV
- Suppression de radioamateurs
- Améliorations de performance
```

### Build et Upload

```bash
./gradlew clean assembleRelease
# Upload app-release.apk dans Play Store
```

---

## 🐛 Dépannage

### Issue: APK trop grand
```bash
# Vérifier ProGuard est activé dans release build
isMinifyEnabled = true
isShrinkResources = true
```

### Issue: Signing error
```bash
# Vérifier keystore existe
ls -la app/release.keystore

# Vérifier password correct
keytool -list -v -keystore app/release.keystore
```

### Issue: Build fails
```bash
# Clean complet
./gradlew clean

# Vérifier dépendances
./gradlew dependencies

# Rebuild
./gradlew assembleRelease
```

### Issue: App crashes au lancement
```bash
# Vérifier logs
adb logcat | grep relais_f1zvk

# Redémarrer ADB
adb kill-server
adb start-server
```

---

## 📱 Installation sur Appareil Physique

### Via USB

```bash
# Activer débogage USB
# Paramètres > À propos du téléphone > Appuyer 7x sur numéro de build
# Paramètres > Options de développement > Débogage USB

# Connecter via USB
adb devices  # Should show device

# Installer
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Via QR Code (si hébergé)

```bash
# Générer QR code vers le lien de download
# Scanner avec caméra téléphone
# Installer depuis navigateur
```

### Via Play Store (si publié)

```bash
# Rechercher "Relais F1ZVK" sur Play Store
# Installer
```

---

## 📊 Suivi Post-Lancement

### Métriques à Surveiller

1. **Téléchargements**
   - Nombre total
   - Tendance quotidienne

2. **Installations**
   - Nombre actif
   - Retention rate

3. **Crashes**
   - Nombre et fréquence
   - Stack traces

4. **Évaluations**
   - Note moyenne (viser 4+ étoiles)
   - Commentaires utilisateurs

5. **Engagement**
   - Temps moyen par session
   - Fréquence d'utilisation

### Outils Play Store
- Console Play Store: https://play.google.com/console
- Statistiques temps réel
- Crash reporting
- Feedback utilisateurs

---

## 🔐 Sécurité

### Avant Publication

- [ ] Pas de clés API hardcodées
- [ ] Pas de données sensibles en clair
- [ ] ProGuard activé
- [ ] Pas de logs de debug en production

### Certificat de sécurité

- [ ] APK signé avec certificat valide
- [ ] Pas de signature auto-signée sur Play Store
- [ ] Certificat gardé sécurisé (pas sur GitHub!)

### Permissions

- [ ] Justifiées dans la description
- [ ] Minimales nécessaires
- [ ] Expliquées à l'utilisateur

---

## 📞 Support Post-Lancement

### Canaux Support

1. **Play Store Comments**
   - Répondre aux utilisateurs
   - Adresser bugs reportés

2. **GitHub Issues**
   - Si code open-source
   - Bug reports et features requests

3. **Email Support**
   - Ajouter adresse email dans Play Store
   - Support utilisateurs directs

### Processus Update

1. Recevoir feedback utilisateur
2. Créer issue/PR
3. Fixer le bug
4. Tester complètement
5. Version bump
6. Upload nouvelle version
7. Notifier utilisateurs

---

## 📅 Roadmap Post-v1.0

```
v1.0 (Initial Release)
├── Carte interactive
├── Ajout radioamateurs
├── Vue liste
└── Calcul distances

v1.1 (Septembre 2026)
├── Persistance données
├── Export CSV
├── Suppression RA
└── Perf improvements

v2.0 (Janvier 2027)
├── GPS en temps réel
├── Multi-relais
├── Historique
└── Statistiques

v3.0 (TBD)
├── ML predictions
├── Cloud sync
├── Interface web
└── Stats avancées
```

---

## 🎓 Apprentissages

### Documenter
- Garder les docs à jour
- Version changelog
- Architecture docs

### Tester
- User testing avant release
- Beta testing si possible
- Load testing

### Feedback
- Écouter utilisateurs
- Adapter rapidement
- Itération rapide

---

**Bonne chance pour le déploiement ! 🚀**

Si vous avez des questions: consultez README.md ou DOCUMENTATION_TECHNIQUE.md

---

**Document version**: 1.0
**Dernière mise à jour**: 2026-04-18

