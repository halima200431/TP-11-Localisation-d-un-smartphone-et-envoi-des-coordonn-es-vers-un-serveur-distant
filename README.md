# TP 11 — Localisation d’un smartphone et envoi des coordonnées vers un serveur distant

## Démo

Ce projet est une application Android de géolocalisation permettant de récupérer la position d’un smartphone puis d’envoyer les coordonnées vers un serveur distant développé en PHP/MySQL.

L’objectif principal est de comprendre comment une application mobile peut communiquer avec un backend afin d’enregistrer des données de localisation dans une base de données.

---

## Objectif du TP

L’application permet de :

- récupérer la latitude et la longitude du smartphone ;
- afficher les informations de localisation dans l’interface Android ;
- envoyer les coordonnées vers un serveur PHP avec une requête HTTP POST ;
- enregistrer les données dans une base MySQL ;
- stocker la date d’envoi et l’identifiant du téléphone.

---

## Architecture du projet

Le projet est composé de deux parties principales :

### Partie Android

Elle contient :

- les permissions de localisation ;
- la récupération de la position GPS ;
- l’affichage des coordonnées ;
- l’envoi des données au serveur avec Volley.

### Partie serveur

Elle contient :

- une base de données MySQL ;
- une classe métier `Position` ;
- une classe de connexion PDO ;
- un service d’insertion des données ;
- un script PHP `createPosition.php` qui reçoit les données envoyées par l’application.

---

## Fonctionnement général

Le fonctionnement du système est le suivant :

1. Le smartphone récupère une nouvelle position GPS.
2. L’application extrait la latitude, la longitude, l’altitude et la précision.
3. Les données sont affichées dans l’interface Android.
4. Une requête HTTP POST est envoyée vers le serveur.
5. Le script PHP reçoit les paramètres.
6. Les données sont insérées dans la table `position`.

---

## Technologies utilisées

### Côté mobile

- Android Studio
- Java
- LocationManager
- Volley
- Permissions Android

### Côté serveur

- PHP
- MySQL
- PDO
- phpMyAdmin
- XAMPP / WAMP / Laragon

---

## DEMO



https://github.com/user-attachments/assets/618049aa-857c-4f29-98b1-6cf6ef04547e



## Structure du backend PHP

```text
localisation/
│
├── classe/
│   └── Position.php
│
├── connexion/
│   └── Connexion.php
│
├── dao/
│   └── IDao.php
│
├── service/
│   └── PositionService.php
│
└── createPosition.php
