# IndustryGuard Smart
### Intelligent Industrial Monitoring & Predictive Maintenance Platform

## 1. Présentation du projet

**IndustryGuard Smart** est une plateforme intelligente de surveillance industrielle basée sur l'Intelligence Artificielle et une architecture microservices.

Elle a pour objectif d'améliorer la surveillance des équipements industriels en exploitant les données issues de leurs capteurs afin de détecter automatiquement les comportements anormaux et d'anticiper les éventuelles défaillances.

Grâce aux techniques de Deep Learning appliquées aux séries temporelles, la plateforme analyse les données opérationnelles des machines et facilite la prise de décision des équipes de maintenance.

Elle propose une interface centralisée permettant de suivre les équipements, consulter les informations de surveillance et gérer les activités selon les rôles des utilisateurs.

## 2. Objectifs

- Surveiller les équipements industriels et leurs paramètres de fonctionnement.
- Collecter et exploiter les données télémétriques.
- Détecter automatiquement les anomalies à l'aide de modèles de Deep Learning.
- Faciliter l'identification des comportements inhabituels des équipements.
- Centraliser les informations dans un tableau de bord.
- Améliorer le suivi et la gestion des activités de maintenance.

## 3. Fonctionnalités principales

### Surveillance des équipements
- Gestion des équipements industriels.
- Consultation des informations et caractéristiques des équipements.
- Suivi des paramètres de fonctionnement.
- Exploitation des données issues des capteurs.

### Détection intelligente des anomalies
- Analyse des séries temporelles industrielles.
- Utilisation de modèles Deep Learning pour la détection des anomalies.
- Traitement des données via le service AI-Inference.
- Identification des comportements inhabituels.

### Tableau de bord
- Interface centralisée de supervision.
- Visualisation des informations relatives aux équipements.
- Accès aux fonctionnalités selon les permissions de l'utilisateur.

### Gestion des utilisateurs et des accès
La plateforme distingue trois rôles principaux :

| Rôle | Responsabilités |
|---|---|
| ADMIN | Administration de la plateforme et gestion des utilisateurs. |
| MAINTENANCE_MANAGER | Supervision des équipements et suivi des activités de maintenance. |
| TECHNICIAN | Consultation des informations nécessaires aux interventions techniques. |

L'authentification et la gestion des rôles sont assurées par Keycloak.

## 4. Architecture technique

IndustryGuard Smart repose sur une architecture microservices permettant de séparer les responsabilités fonctionnelles et de faciliter l'évolution de la plateforme.

### Backend
- **Equipment Service** : gestion des équipements industriels.
- **Telemetry Service** : gestion des données télémétriques.
- **Anomaly Service** : gestion des anomalies détectées.
- **AI-Inference Service** : exécution des modèles d'intelligence artificielle.
- **Gateway Service** : point d'entrée centralisé vers les services backend.

### Frontend
Une application web développée avec Angular permettant l'accès aux fonctionnalités de la plateforme à travers une interface utilisateur centralisée.

### Intelligence Artificielle
La détection des anomalies repose sur des approches de Deep Learning appliquées aux séries temporelles industrielles, notamment :
- CNN 1D
- TCN (Temporal Convolutional Network)

### Infrastructure et supervision
- Docker et Docker Compose : conteneurisation et orchestration des services.
- PostgreSQL : stockage des données.
- Keycloak : authentification et gestion des autorisations.
- Prometheus : collecte des métriques.
- Grafana : visualisation et supervision.

## 5. Technologies utilisées

| Domaine | Technologies |
|---|---|
| Frontend | Angular, TypeScript, SCSS |
| Backend | Java, Spring Boot |
| Intelligence Artificielle | Python, CNN 1D, TCN |
| API IA | FastAPI |
| Base de données | PostgreSQL |
| Authentification | Keycloak |
| API Gateway | Spring Cloud Gateway |
| Conteneurisation | Docker, Docker Compose |
| Monitoring | Prometheus, Grafana |
| Gestion de versions | Git, GitHub |

| Fichier | Contenu | Quand le lancer |
|---|---|---|
| `docker-compose-infra.yml` | PostgreSQL (equipment_db, telemetry_db, anomaly_db, keycloak_db) + Keycloak (realm importe) | en premier |
| `docker-compose-observability.yml` | Prometheus + Grafana | apres l'infra |
| `docker-compose-base.yml` | equipment, telemetry, anomaly, ai-inference, gateway, frontend | quand les services existent |

## Demarrage

```bash
cd docker
docker compose -f docker-compose-infra.yml up -d
docker compose -f docker-compose-observability.yml up -d
# plus tard :
docker compose -f docker-compose-base.yml up -d --build
```

Les trois fichiers partagent le reseau `shared-network` (meme dossier = meme projet Compose).

## Acces

| Outil | URL | Identifiants |
|---|---|---|
| Keycloak | http://localhost:8081 | admin / admin |
| Grafana | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | - |
| Gateway | http://localhost:9000 | JWT Keycloak |
| Frontend | http://localhost:4200 | utilisateurs ci-dessous |

## Utilisateurs de test (realm industryguard-realm)

| Email | Mot de passe | Role |
|---|---|---|
| admin@igsmart.com | Admin123! | ADMIN |
| marie@igsmart.com | Manager123! | MAINTENANCE_MANAGER |
| thomas@igsmart.com | Tech123! | TECHNICIAN |

## Token de test

```bash
curl -s -X POST http://localhost:8081/realms/industryguard-realm/protocol/openid-connect/token \
  -d client_id=industryguard-dev-cli -d grant_type=password \
  -d username=marie@igsmart.com -d password='Manager123!'
```

## Reinitialiser

`docker compose -f docker-compose-infra.yml down -v` efface les donnees PostgreSQL.
`init.sql` ne s'execute qu'a la premiere creation du volume.
