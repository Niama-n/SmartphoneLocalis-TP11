# TP 11 — Localisation d’un smartphone et envoi des coordonnées vers un serveur distant📍

Ce projet constitue une étude approfondie sur la mise en œuvre technique de la géolocalisation en temps réel sur plateforme Android, couplée à une infrastructure de synchronisation de données distante.



## 🎬Vidéo de démonstration

Vous pouvez visualiser le test de l'application ici :
---
https://github.com/user-attachments/assets/2cb14e81-e9e0-4fff-938e-620722094433


## 📝 Présentation du Laboratoire

L'objectif principal de ce lab est de concevoir un système capable de capturer les flux de coordonnées géographiques (Latitude et Longitude) d'un terminal mobile et de les persister de manière asynchrone dans une base de données relationnelle centralisée.

### Architecture Système
Le système repose sur une architecture client-serveur classique :
- **Client Mobile** : Développé sous Android, il assure l'acquisition des données spatiales.
- **Service Backend** : Une API légère développée en PHP servant d'interface entre l'application mobile et le stockage.
- **Couche de Persistance** : Une base de données MySQL structurée pour l'historisation des déplacements.

## 🛠️ Spécifications Techniques

### Composants Android
- **Gestionnaire de Localisation (GPS coordinator)** : Utilisation de `LocationManager` pour orchestrer les mises à jour de position via les fournisseurs GPS et Réseau.
- **Communication Réseau** : Intégration de la bibliothèque **Volley** pour la gestion des requêtes HTTP POST, garantissant une transmission fluide sans bloquer l'interface utilisateur.
- **Sécurité & Permissions** : Implémentation du cycle de vie des permissions Android (Runtime Permissions) pour garantir l'accès aux services de localisation.

### Infrastructure Backend
- **Traitement PHP** : Scripts optimisés pour la réception de payloads JSON/POST et l'insertion SQL sécurisée.
- **Modélisation de Données** :
  ```sql
  CREATE TABLE `position` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `latitude` DOUBLE NOT NULL,
    `longitude` DOUBLE NOT NULL,
    `date_position` DATETIME NOT NULL,
    `imei` VARCHAR(100) NOT NULL
  );
  ```

## 🚀 Guide de Déploiement

### Phase 1 : Configuration du Serveur
1. Initialisez un environnement LAMP/WAMP (comme XAMPP).
2. Créez la base de données `localisation` et exécutez le script SQL ci-dessus.
3. Déployez les scripts PHP dans le répertoire `htdocs/localisation/`.

### Phase 2 : Configuration de l'Application
1. Au sein de `MainActivity.java`, ajustez la variable `remoteApiEndpoint` pour pointer vers l'adresse IP locale de votre machine (ex: `192.168.x.x` ou `10.0.2.2` pour l'émulateur).
2. Compilez le projet sous Android Studio et validez les permissions de localisation au premier lancement.

## 📈 Fonctionnement Logique
L'application écoute les changements de position toutes les 5 secondes ou tous les 5 mètres de déplacement. Chaque nouvelle coordonnée est formatée et transmise instantanément au serveur avec l'identifiant unique de l'appareil (UUID/IMEI) et un horodatage précis.

---
## Réalisé par
Niama Naftaoui
