# 🔍 ScanSain

Scanner de QR codes pour Android — **100% privé**, **sans publicité**, **sans collecte de données**.

![Android](https://img.shields.io/badge/Android-8.0%2B-green)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1-blue)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

## ✨ Fonctionnalités

- 📷 Scan de QR codes en temps réel via la caméra
- 🔗 Détection automatique des liens (http/https)
- 📋 Copie du contenu dans le presse-papier
- 🌐 Ouverture dans le navigateur par défaut (après confirmation de l'utilisateur)
- 🎯 Détection des QR codes, Aztec et Data Matrix

## 🛡️ Garanties de confidentialité

- ✅ **Aucune permission Internet** → l'app ne peut rien envoyer nulle part
- ✅ **Analyse QR 100% locale** → le modèle ML Kit est embarqué dans l'APK, aucune image n'est envoyée à un serveur
- ✅ **Aucune bibliothèque de tracking** (pas de Firebase Analytics, Crashlytics)
- ✅ **Aucun SDK publicitaire**
- ✅ **Permission minimale** : uniquement la caméra
- ✅ **Code source 100% ouvert**

### 🔎 Où vérifier

- [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml) → pas de `INTERNET`
- [`app/build.gradle.kts`](app/build.gradle.kts) → aucune dépendance de tracking
- [`app/src/main/java/com/scansain/app/QrCodeAnalyzer.kt`](app/src/main/java/com/scansain/app/QrCodeAnalyzer.kt) → l'analyse utilise ML Kit bundled (local)

## 📥 Installation

### Option 1 — Télécharger l'APK

1. Va dans l'onglet [**Releases**](../../releases)
2. Télécharge `app-release.apk`
3. Ouvre-le sur ton Android et autorise l'installation

### Option 2 — Compiler depuis le code source

```bash
git clone https://github.com/Youboubou/ScanSain.git
cd ScanSain
```

Ouvre le projet dans Android Studio → attends la synchro Gradle → ▶️ Run.

## 🛠️ Stack technique

- **Langage** : Kotlin
- **UI** : Jetpack Compose + Material 3
- **Caméra** : CameraX
- **Détection QR** : ML Kit Barcode Scanning (bundled, 100% local)
- **Cible** : Android 8.0+ (API 26)

## 📄 Licence

MIT — voir [LICENSE](LICENSE)
