# Dossier docker : IndustryGuard Smart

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
