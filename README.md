# Gestion d'équipe de sport — API REST (R5.05)

Backend d'une application SaaS de gestion d'équipes de sport, redéveloppé avec Spring Boot à partir d'un prototype PHP. Plusieurs équipes cohabitent : chaque entraîneur gère uniquement la sienne.

## Fonctionnalités

- Inscription et connexion par JWT
- Gestion des joueurs et des commentaires de l'entraîneur (avec historique)
- Gestion des matchs et de leurs résultats
- Feuilles de match : titulaires, remplaçants, postes, évaluations
- Statistiques de l'équipe et des joueurs

## Rôles

| Rôle | Droits |
|---|---|
| `ENTRAINEUR` | Gère son équipe (joueurs, matchs, feuilles de match, commentaires, statistiques) et consulte le calendrier de toutes les équipes |
| `JOUEUR` | Consulte le calendrier et les résultats de toutes les équipes |
| Non connecté | Inscription et connexion uniquement |

## Technologies

Java 21, Spring Boot 4.1 (Web, Data JPA, Security), JJWT, MySQL, Maven.

## Installation

Prérequis : JDK 21, MySQL (démarré) et Postman.

### 1. Cloner le projet

```bash
git clone https://github.com/Jeremyiut/R5.05_Programmation_Avancee
```

### 2. Créer la base et son utilisateur (une seule fois)

Se connecter à MySQL avec un compte administrateur (`mysql -u root -p`), puis :

```sql
CREATE DATABASE IF NOT EXISTS gestion_equipe_sport CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS 'entraineur'@'localhost' IDENTIFIED BY '$iutinfo';
GRANT ALL PRIVILEGES ON gestion_equipe_sport.* TO 'entraineur'@'localhost';
```

Ce compte MySQL sert à l'application pour accéder à la base. Il est distinct des comptes de l'application. Ce mot de passe est réservé au développement local. Pour en utiliser un autre, modifier aussi `spring.datasource.password` dans `src/main/resources/application.properties`.

### 3. Lancer l'application

Exécuter à la racine du projet:

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Au premier démarrage, les tables sont créées automatiquement. L'API écoute sur `http://localhost:8080`.

### 4. Charger le jeu de données

**Attention : ce script efface toutes les données actuelles de la base.**

Depuis la racine du projet :

```bash
mysql --default-character-set=utf8mb4 -u entraineur -p gestion_equipe_sport
```

Puis, dans le client MySQL :

```sql
source DonneesTest/reset_et_jeu_de_donnees_TP3.sql
```

La commande `source` évite les problèmes d'accents rencontrés avec PowerShell. MySQL Workbench fonctionne aussi.

Le script crée 2 équipes, 24 joueurs, 17 matchs (passés et à venir, avec des dates calculées à partir du jour d'exécution), des feuilles de match, des commentaires et ces comptes :

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `coach_tfc` | `motdepasse123` | Entraîneur (Toulouse FC) |
| `coach_lens` | `motdepasse123` | Entraîneur (RC Lens) |
| `joueur_demo` | `motdepasse123` | Joueur |

## Tests avec Postman

1. **Import** du fichier `DonneesTest/R5-05_Collection_Postman_TP3.json`.
2. Lancer **Run collection** (l'application doit tourner et le jeu de données être chargé).

La collection se connecte automatiquement et vérifie l'authentification, les droits par rôle, l'isolation entre équipes et les règles métier. Elle laisse quelques comptes de test à chaque passage : relancer le script SQL pour repartir d'une base propre.

## Utiliser l'API

`POST /auth/login` renvoie un token, valable 1 heure, à envoyer dans l'en-tête `Authorization: Bearer <token>`.

```json
{ "username": "coach_tfc", "password": "motdepasse123" }
```

Inscription (`POST /auth/register`), avec `nomEquipe` obligatoire pour un entraîneur :

```json
{ "username": "coach", "password": "motdepasse123", "role": "ENTRAINEUR", "nomEquipe": "Mon équipe" }
```

| Route | Méthodes | Accès |
|---|---|---|
| `/auth/register`, `/auth/login` | POST | Public |
| `/equipes` | GET | Connecté |
| `/matchs` (filtre `?equipeId=`), `/matchs/{id}` | GET | Connecté |
| `/matchs`, `/matchs/{id}` | POST, PUT, PATCH, DELETE | Entraîneur |
| `/matchs/{id}/resultat` | PUT | Entraîneur |
| `/matchs/{id}/selections` | GET, POST | Entraîneur |
| `/matchs/{id}/selections/{selectionId}` | PUT, PATCH, DELETE | Entraîneur |
| `/matchs/{id}/selections/{selectionId}/evaluation` | PUT | Entraîneur |
| `/joueurs`, `/joueurs/{id}` | GET, POST, PUT, PATCH, DELETE | Entraîneur |
| `/joueurs/{id}/commentaires` | GET, POST | Entraîneur |
| `/joueurs/{id}/commentaires/actuel` | GET | Entraîneur |
| `/statistiques/matchs`, `/statistiques/joueurs` | GET | Entraîneur |

## Règles métier principales

- Un match déjà joué ne peut plus être modifié ni supprimé ; seul son résultat peut être saisi ou corrigé.
- Seuls les joueurs actifs peuvent être sélectionnés.
- Une feuille de match accepte au plus 11 titulaires et 7 remplaçants, et n'est plus modifiable après le match.
- Les joueurs sont évalués de 0 à 10, une fois le match joué.
- Un joueur présent sur une feuille de match ne peut pas être supprimé.

## Configuration

Dans `application.properties` :

- `sport.nombre-titulaires` et `sport.nombre-remplacants-max` : quotas de la feuille de match
- `JWT_SECRET` (variable d'environnement) : clé de signature des tokens, à définir pour un potentiel déploiement.
- `r5a05.app.jwtExpirationMs` : durée de vie d'un token

## Étapes du projet (tags Git)

| Tag | Contenu |
|---|---|
| `hello-world` | Initialisation du projet |
| `db-ready` | Connexion à la base de données |
| `authentification` | Authentification obligatoire par JWT |
| `autorisations` | Droits selon le rôle et l'équipe |
