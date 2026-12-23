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

## 6. Structure du projet

```text
IndustryGuard-Smart/
│
├── docker/
│   ├── docker-compose-infra.yml
│   ├── docker-compose-observability.yml
│   └── docker-compose-base.yml
│
├── frontend/
│   └── src/
│       └── app/
│           ├── features/
│           │   ├── dashboard/
│           │   ├── home/
│           │   ├── help/
│           │   └── profile/
│           └── layout/
│
├── microservices/
│   ├── equipment-service/
│   ├── telemetry-service/
│   ├── anomaly-service/
│   └── ai-inference-service/
│
├── spring-cloud/
│   └── gateway-service/
│
├── scripts/
│
└── README.md
```

## 7. Installation et démarrage

### Prérequis

Avant de démarrer le projet, installer :

- Git
- Docker Desktop
- Docker Compose

### Récupération du projet

```bash
git clone <REPOSITORY_URL>
cd IndustryGuard-Smart
```

### Démarrage avec Docker

Accéder au dossier Docker :

```bash
cd docker
```

**Étape 1 : Démarrer l'infrastructure**

```bash
docker compose -f docker-compose-infra.yml up -d
```

Cette étape démarre PostgreSQL et Keycloak.

**Étape 2 : Démarrer les outils de supervision**

```bash
docker compose -f docker-compose-observability.yml up -d
```

Cette étape démarre Prometheus et Grafana.

**Étape 3 : Construire et démarrer les services applicatifs**

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build
```

Cette commande démarre les microservices backend, l'AI-Inference, la Gateway et le Frontend.

### Démarrage complet

Pour construire et démarrer l'ensemble des services en une seule commande :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml up -d --build
```

## 8. Commandes Docker utiles

**Afficher les conteneurs actifs :**

```bash
docker ps
```

**Afficher les logs :**

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml logs -f
```

**Reconstruire uniquement le Frontend :**

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build --no-deps frontend
```

**Arrêter les services :**

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml down
```

**Arrêter les services et supprimer les volumes :**

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml down -v
```

Attention : la dernière commande supprime les données persistées dans les volumes concernés.

## 9. Accès à l'application

| Service | URL | Identifiants |
|---|---|---|
| Frontend | http://localhost:4200 | Utilisateurs de test |
| API Gateway | http://localhost:9000 | JWT Keycloak |
| Keycloak | http://localhost:8081 | admin / admin |
| Grafana | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | - |

## 10. Comptes de démonstration

Realm : `industryguard-realm`

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@igsmart.com | Admin123! | ADMIN |
| marie@igsmart.com | Manager123! | MAINTENANCE_MANAGER |
| thomas@igsmart.com | Tech123! | TECHNICIAN |

## 11. Génération d'un token JWT

Pour tester l'authentification via Keycloak :

```bash
curl -X POST http://localhost:8081/realms/industryguard-realm/protocol/openid-connect/token \
  -d client_id=industryguard-dev-cli \
  -d grant_type=password \
  -d username=marie@igsmart.com \
  -d password='Manager123!'
```

Sous Windows PowerShell, utiliser `curl.exe` si nécessaire.

## 12. Supervision et monitoring

La plateforme intègre des outils de supervision :

- **Prometheus** permet de collecter les métriques exposées par les services.
- **Grafana** permet de visualiser les métriques à travers des tableaux de bord.

Ces outils facilitent le suivi de l'état technique de l'application et de ses composants.

## 13. Gestion des branches Git

Les principales branches du projet sont :

| Branche | Utilisation |
|---|---|
| main | Version principale du projet. |
| develop | Branche d'intégration des développements. |
| feat/ai-inference | Développement des fonctionnalités liées à l'AI-Inference. |

Pour récupérer les dernières modifications :

```bash
git pull origin develop
```

Pour envoyer ses modifications :

```bash
git add .
git commit -m "feat: description"
git push origin <branch-name>
```

---

**IndustryGuard Smart**  
*Intelligent monitoring for smarter industrial maintenance.*
