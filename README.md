# Flora 🌱 — Your Plants, Our Care

Application Android pour entretenir ses plantes : fiches, rappels, journal, suivi de croissance,
identification par photo et conseils selon la météo.

**Technologies :** Kotlin · XML · Material 3 · Room · DataStore · WorkManager · Open-Meteo · Pl@ntNet

## Lancer le projet
1. Ouvrir le dossier avec Android Studio (File > Open), attendre la synchronisation Gradle.
2. (Optionnel) Activer l'identification : créer une clé gratuite sur https://my.plantnet.org puis ajouter
   dans le fichier `local.properties` (à la racine, non versionné) :
   ```
   PLANTNET_API_KEY=votre_cle
   ```
3. Lancer sur un émulateur ou un téléphone (Android 8.0+, API 26).

## Fonctionnalités
Mes Plantes (recherche + filtres) · Fiche plante · Rappels d'entretien (notifications) ·
Suivi de croissance (graphique) · Journal · Diagnostic par photo · Météo locale · Profil et paramètres.

## Limites
- Identification indicative, météo et identification nécessitent internet.
- Les notifications WorkManager peuvent avoir quelques minutes de décalage.

## Auteurs
Guesmi Ranya · Ben Hamed Chaima · Zouaoui Ichrak
