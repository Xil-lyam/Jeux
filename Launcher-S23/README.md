# Launcher S23 — iOS Edition

Prototype Android natif en Kotlin + Jetpack Compose, inspiré de l'esthétique iOS.

## Inclus
- Déclaration comme application d'accueil Android (HOME).
- Liste et lancement des applications installées.
- Recherche d'applications.
- Dock inférieur avec raccourcis.
- Mode sombre / clair.
- Bibliothèque d'applications.
- Panneau rapide intégré avec raccourcis vers les réglages Android.
- Geste vertical pour ouvrir la bibliothèque et le panneau rapide.

## Compilation
Depuis ce dossier avec Gradle et Android SDK installés :

```bash
gradle :app:assembleDebug
```

APK : `app/build/outputs/apk/debug/app-debug.apk`

## À venir
Widgets Android interactifs, packs d'icônes, gestes configurables et animations supplémentaires.

Le panneau rapide est une interface propre au launcher ; il ne remplace pas le panneau système Android.
