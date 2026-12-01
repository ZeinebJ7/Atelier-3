# Atelier 3 – Communication Synchrone avec Eureka et OpenFeign

## Présentation du projet

Ce projet consiste à mettre en place une architecture microservices basée sur **Spring Boot**, **Spring Cloud**, **Eureka** et **OpenFeign**.

Le microservice `CANDITATURE` permet de gérer les candidatures à des offres d'emploi. Il communique avec les microservices `CANDIDAT` et `JOB` de manière synchrone grâce à OpenFeign et à la découverte de services via Eureka.

## Architecture

| Microservice | Port | Rôle |
|---|---:|---|
| Eureka Server | 8761 | Registre et découverte des services |
| CANDIDAT | 8081 / 8099 | Gestion des candidats |
| JOB | 8082 | Gestion des offres d'emploi |
| CANDITATURE | 8085 | Gestion des candidatures |

**Communication :**

- `CANDITATURE` utilise `CandidatClient` pour communiquer avec `CANDIDAT`.
- `CANDITATURE` utilise `JobClient` pour communiquer avec `JOB`.
- Les services sont identifiés par leur nom Eureka, sans URL fixe dans les clients Feign.
- Spring Cloud LoadBalancer permet de répartir les appels entre les instances disponibles.

## Technologies utilisées

- Java 17
- Spring Boot
- Spring Cloud
- Spring Cloud Netflix Eureka
- Spring Cloud OpenFeign
- Spring Data JPA
- MySQL / H2
- Maven
- Resilience4j

## Fonctionnalités réalisées

### 1. Gestion des candidatures

Le microservice CANDITATURE permet :

- D'ajouter une candidature.
- De consulter toutes les candidatures.
- De filtrer les candidatures par candidat ou par offre.
- De consulter une candidature avec les informations du candidat et du job.
- De modifier une candidature.
- De supprimer une candidature.

### 2. Règles métier

Lors de la création d'une candidature :

- Le candidat doit exister.
- L'offre d'emploi doit exister.
- L'offre doit être disponible.
- Un candidat ne peut pas postuler deux fois à la même offre.
- La date de candidature ne doit pas être dans le futur.

### 3. Gestion des erreurs

Les erreurs sont traitées avec des réponses HTTP adaptées :

| Situation | Code HTTP |
|---|---:|
| Création réussie | 201 |
| Ressource introuvable | 404 |
| Conflit métier | 409 |
| Requête invalide | 400 |
| Service distant indisponible | 503 |
| Erreur de passerelle | 502 |

### 4. Bonus réalisés

- **Resilience4j :** mécanisme de fallback pour gérer l'indisponibilité d'un service distant.
- **Custom Feign ErrorDecoder :** transformation des erreurs distantes en exceptions métier.
- **Load Balancing Round Robin :** utilisation de deux instances du service CANDIDAT.

## Démarrage du projet

Démarrer les composants dans l'ordre suivant :

1. Démarrer les bases de données nécessaires.
2. Démarrer le serveur Eureka.
3. Démarrer le microservice CANDIDAT.
4. Démarrer le microservice JOB.
5. Démarrer le microservice CANDITATURE.

Dashboard Eureka :

`http://localhost:8761`

## Principaux endpoints

Base URL :

`http://localhost:8085/mic3/candidature`

| Méthode | Endpoint | Description |
|---|---|---|
| GET | `/applications` | Consulter les candidatures |
| GET | `/applications/{id}` | Consulter une candidature |
| POST | `/applications` | Créer une candidature |
| PUT | `/applications/{id}` | Modifier une candidature |
| DELETE | `/applications/{id}` | Supprimer une candidature |
| GET | `/candidat/{id}` | Consulter un candidat via Feign |

## Tests

Les tests et scénarios couvrent notamment :

- Création d'une candidature avec succès.
- Détection des candidatures en double.
- Vérification de la disponibilité d'un job.
- Vérification de l'existence du candidat.
- Gestion de l'indisponibilité d'un service distant.
- Vérification des appels OpenFeign.
- Vérification du démarrage du contexte Spring.


Les captures d'écran des tests et du fonctionnement de l'architecture microservices sont disponibles dans le dossier suivant :

backend/backend/documentation/images/

 
## Auteur

**Zeineb J7**

Projet réalisé dans le cadre de l'atelier AWD – Année universitaire 2026-2027.
