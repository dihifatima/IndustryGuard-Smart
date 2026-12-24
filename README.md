![IndustryGuard Smart Logo](./assets/logo.png)

# IndustryGuard Smart : surveillance et maintenance industrielle intelligente 🏭

IndustryGuard Smart est une plateforme web de surveillance des équipements industriels basée sur le Deep Learning et une architecture microservices. Elle permet de gérer les équipements et leurs capteurs, d'importer les données télémétriques, de détecter les anomalies avec un CNN 1D et un TCN, et de suivre les activités de maintenance selon le rôle de chaque utilisateur.

## Table des matières

- [Architecture logicielle](#architecture-logicielle-)
- [Configuration Docker](#configuration-docker-)
- [Fonctionnalités](#fonctionnalités-)
- [Stack technique](#stack-technique-)
- [Structure du projet](#structure-du-projet-)
- [Démarrage](#démarrage-)
- [Captures d'écran](#captures-décran-)
- [Démonstration vidéo](#démonstration-vidéo-)
- [Contributeurs](#contributeurs-)
- [Contact](#contact-)
- [Contribuer](#contribuer-)
- [Remerciements](#remerciements-)

## Architecture logicielle 🧱

![Architecture d'IndustryGuard Smart](./assets/architecture.png)

L'interface web Angular communique avec les microservices par des API REST, à travers Spring Cloud Gateway. Les services métier sont développés avec Spring Boot, le service d'inférence avec Python et FastAPI, et l'authentification est assurée par Keycloak (JWT). Le service des anomalies appelle les services de télémétrie et d'inférence avec OpenFeign.

| Service | Rôle |
|---|---|
| `gateway-service` | Point d'entrée unique vers les services backend |
| `user-service` | Gestion des utilisateurs et des rôles |
| `equipment-service` | Gestion des équipements et des capteurs |
| `telemetry-service` | Gestion des données télémétriques |
| `anomaly-service` | Gestion des anomalies détectées |
| `ai-inference-service` | Exécution des modèles CNN 1D et TCN |

## Configuration Docker 🐳

Le projet utilise Docker Compose, avec trois fichiers dans le dossier `docker/` :

| Fichier | Contenu |
|---|---|
| `docker-compose-infra.yml` | PostgreSQL et Keycloak |
| `docker-compose-observability.yml` | Prometheus et Grafana |
| `docker-compose-base.yml` | Microservices, AI-Inference, Gateway et Frontend |

Extrait simplifié de l'infrastructure (sans secrets) :

```yaml
services:
  postgres:
    image: postgres:17.4
    ports: ["5432:5432"]
  keycloak:
    image: quay.io/keycloak/keycloak:26.0.7
    command: ["start-dev", "--import-realm"]
    ports: ["8081:8080"]
```

### Lancer les conteneurs

1. **Infrastructure :**
   ```bash
   cd docker
   docker compose -f docker-compose-infra.yml up -d
   ```
2. **Supervision :**
   ```bash
   docker compose -f docker-compose-observability.yml up -d
   ```
3. **Services applicatifs :**
   ```bash
   docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build
   ```
4. **Démarrage complet en une commande :**
   ```bash
   docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml up -d --build
   ```
5. **Suivi :**
   ```bash
   docker ps
   docker compose -f docker-compose-infra.yml -f docker-compose-base.yml logs -f
   ```
6. **Arrêt :**
   ```bash
   docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml down
   ```
   > ⚠️ L'option `-v` ajoutée à `down` supprime aussi les données des volumes.

Pour reconstruire uniquement le frontend :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build --no-deps frontend
```

### Variables d'environnement

Les variables sont définies dans `docker/.env`. Ce fichier contient des informations sensibles et ne doit pas être publié.

### Accès aux services

| Service | URL | Identifiants (développement) |
|---|---|---|
| Frontend | http://localhost:4200 | Comptes de démonstration |
| API Gateway | http://localhost:9000 | JWT Keycloak |
| Keycloak | http://localhost:8081 | admin / admin |
| Grafana | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | - |

## Fonctionnalités 🌟

- **Gestion des équipements** : création, consultation, caractéristiques et capteurs
- **Télémétrie** : import de fichiers CSV, suivi des lots et historique des mesures
- **Détection des anomalies** : analyse des séries temporelles avec un CNN 1D ou un TCN
- **Comparaison des modèles** : résultats des deux modèles et qualification de l'anomalie
- **Maintenance** : suivi des alertes et des interventions
- **Tableau de bord** : vue centralisée de l'état du parc
- **Authentification et rôles** : accès sécurisé avec Keycloak

| Rôle | Responsabilités |
|---|---|
| `ADMIN` | Administration de la plateforme et gestion des utilisateurs |
| `MAINTENANCE_MANAGER` | Supervision des équipements et suivi de la maintenance |
| `TECHNICIAN` | Consultation des informations nécessaires aux interventions |

## Stack technique 🛠

### Frontend
- Angular 16, TypeScript 5.1
- PrimeNG 16, SCSS, Tailwind CSS

### Backend
- Java 21, Maven 3.9
- Spring Boot 4.0.3, Spring Cloud Gateway, OpenFeign
- PostgreSQL 17.4
- Keycloak 26.0.7

### Intelligence artificielle
- Python, TensorFlow, Keras
- FastAPI
- CNN 1D et TCN (Temporal Convolutional Network)

### Infrastructure
- Docker et Docker Compose
- Prometheus 2.55.1 et Grafana 11.3.1
- Git et GitHub

## Structure du projet 📂

```text
IndustryGuard-Smart/
├── docker/
│   ├── grafana/
│   ├── keycloak/
│   ├── postgresql/
│   ├── prometheus/
│   ├── docker-compose-base.yml
│   ├── docker-compose-infra.yml
│   └── docker-compose-observability.yml
├── frontend/
│   └── src/
│       ├── app/
│       │   ├── core/
│       │   ├── demo/
│       │   ├── features/
│       │   └── layout/
│       ├── assets/
│       └── environments/
├── microservices/
│   ├── ai-inference-service/
│   ├── anomaly-service/
│   ├── equipment-service/
│   ├── telemetry-service/
│   └── user-service/
├── scripts/
├── spring-cloud/
│   └── gateway-service/
└── README.md
```

### Organisation du backend

Le service des équipements suit une organisation en couches :

- **Contrôleurs** : reçoivent les requêtes HTTP et exposent les API REST
- **Services** : contiennent la logique métier
- **Dépôts** : accèdent aux données avec Spring Data JPA
- **Entités et DTO** : modélisent les données stockées et échangées
- **Exceptions** : gestion centralisée des erreurs
- **Migrations** : schéma de base de données géré avec Flyway

## Démarrage 🚀

### Prérequis

- [Git](https://git-scm.com/)
- Docker Desktop avec Docker Compose

### Récupérer le projet

```bash
git clone <REPOSITORY_URL>
cd IndustryGuard-Smart
```

Ensuite, suivre les étapes de la section [Configuration Docker](#configuration-docker-), puis ouvrir http://localhost:4200.

### Comptes de démonstration

Realm : `industryguard-realm`. Ces comptes sont réservés au développement local.

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@igsmart.com | `Admin123!` | ADMIN |
| marie@igsmart.com | `Manager123!` | MAINTENANCE_MANAGER |
| thomas@igsmart.com | `Tech123!` | TECHNICIAN |

### Générer un token JWT

```bash
curl -X POST http://localhost:8081/realms/industryguard-realm/protocol/openid-connect/token \
  -d client_id=industryguard-dev-cli \
  -d grant_type=password \
  -d username=marie@igsmart.com \
  -d password='Manager123!'
```

Sous Windows PowerShell, utiliser `curl.exe`.

## Captures d'écran 📸

### Tableau de bord
![Tableau de bord](./assets/dashboard.png)

### Équipements
![Liste des équipements](./assets/equipements.png)
![Nouvel équipement](./assets/nouvel-equipement.png)

### Télémétrie
![Historique de télémétrie](./assets/telemetrie.png)
![Import CSV](./assets/import-csv.png)

### Anomalies
![Résultats d'analyse](./assets/anomalies.png)
![Détail d'une anomalie](./assets/detail-anomalie.png)

## Démonstration vidéo 🎥

*Vidéo à ajouter.*

## Contributeurs 👥

- Imane Hachefi : intelligence artificielle et `ai-inference-service`
- Fatima Dihi : structure du projet, `user-service`, `equipment-service` et `telemetry-service`
- Anas Boudil : `anomaly-service`
- Encadrant : Prof. Mohamed Lachgar ([ResearchGate](https://www.researchgate.net/profile/Mohamed-Lachgar))

## Contact 📧

Pour toute question ou remarque, ouvrir une *issue* sur ce dépôt GitHub.

## Contribuer 🤝

1. Forker le dépôt
2. Créer une branche (`git checkout -b feat/ma-fonctionnalite`)
3. Valider les changements (`git commit -m "feat: description"`)
4. Pousser la branche (`git push origin feat/ma-fonctionnalite`)
5. Ouvrir une pull request vers `develop`

| Branche | Utilisation |
|---|---|
| `main` | Version principale |
| `develop` | Intégration des développements |
| `feat/ai-inference` | Fonctionnalités AI-Inference |

## Remerciements 🙏

- Jeu de données FordA (archive UCR)
- Jeu de données de roulements de la Case Western Reserve University (CWRU)
- L'EMSI Marrakech et le Prof. Mohamed Lachgar
