# IndustryGuard Smart 

Ce dossier contient les fichiers Docker Compose nécessaires au déploiement de l'application IndustryGuard Smart et de son infrastructure.

## 1. Architecture Docker

| Fichier | Services / Contenu | Utilisation |
|---|---|---|
| `docker-compose-infra.yml` | PostgreSQL (equipment_db, telemetry_db, anomaly_db, keycloak_db) + Keycloak (import du realm) | Infrastructure de base |
| `docker-compose-observability.yml` | Prometheus + Grafana | Supervision et monitoring |
| `docker-compose-base.yml` | Equipment, Telemetry, Anomaly, AI-Inference, Gateway et Frontend Angular | Application principale |

Les trois fichiers utilisent le réseau partagé `shared-network` et le même nom de projet Compose.

## 2. Prérequis

- Docker Desktop installé et démarré.
- Docker Compose disponible.
- Ports nécessaires disponibles sur la machine.

## 3. Démarrage de l'application

Depuis la racine du projet :

```bash
cd docker
```

### Étape 1 : Démarrer l'infrastructure

```bash
docker compose -f docker-compose-infra.yml up -d
```

Cette commande démarre PostgreSQL et Keycloak.

### Étape 2 : Démarrer la supervision

```bash
docker compose -f docker-compose-observability.yml up -d
```

Cette commande démarre Prometheus et Grafana.

### Étape 3 : Démarrer les services applicatifs

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build
```

Cette commande construit les images nécessaires et démarre :
- Equipment Service
- Telemetry Service
- Anomaly Service
- AI-Inference Service
- Gateway Service
- Frontend Angular

**Important :** le fichier `docker-compose-infra.yml` est volontairement inclus dans cette commande afin que Compose puisse résoudre la dépendance du Gateway envers Keycloak.

### Démarrage complet en une seule commande

Il est également possible de démarrer toute l'application directement :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml up -d --build
```

## 4. Reconstruire le Frontend uniquement

Après une modification du code Angular, pour reconstruire et redémarrer uniquement le Frontend :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml up -d --build --no-deps frontend
```

Cette commande évite de reconstruire les autres services.

## 5. Vérification des conteneurs

Afficher les conteneurs actifs :

```bash
docker ps
```

Afficher l'état des services Compose :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml ps
```

Consulter les logs :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml logs -f frontend
```

Pour consulter les logs d'un autre service, remplacer `frontend` par son nom.

## 6. Accès aux applications

| Outil | URL | Identifiants |
|---|---|---|
| Frontend | http://localhost:4200 | Utilisateurs ci-dessous |
| Gateway | http://localhost:9000 | JWT Keycloak |
| Keycloak | http://localhost:8081 | admin / admin |
| Grafana | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | - |

## 7. Utilisateurs de test

Realm : `industryguard-realm`

| Email | Mot de passe | Rôle |
|---|---|---|
| admin@igsmart.com | Admin123! | ADMIN |
| marie@igsmart.com | Manager123! | MAINTENANCE_MANAGER |
| thomas@igsmart.com | Tech123! | TECHNICIAN |

## 8. Générer un token JWT de test

Exemple avec l'utilisateur Maintenance Manager :

```bash
curl -s -X POST http://localhost:8081/realms/industryguard-realm/protocol/openid-connect/token \
  -d client_id=industryguard-dev-cli \
  -d grant_type=password \
  -d username=marie@igsmart.com \
  -d password='Manager123!'
```

Sous Windows PowerShell, utiliser `curl.exe` à la place de `curl` si nécessaire.

## 9. Arrêter les services

Arrêter tous les conteneurs sans supprimer les données :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml down
```

Arrêter uniquement les services applicatifs :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-base.yml down
```

## 10. Réinitialisation complète

Pour arrêter les services et supprimer les volumes Docker associés :

```bash
docker compose -f docker-compose-infra.yml -f docker-compose-observability.yml -f docker-compose-base.yml down -v
```

**Attention :** cette opération supprime les données persistées dans les volumes concernés, notamment les bases PostgreSQL.

Le fichier `init.sql` est exécuté uniquement lors de la première initialisation du volume PostgreSQL. Pour le réexécuter, il faut recréer le volume correspondant.

## 11. Remarques importantes

- Démarrer Docker Desktop avant toute commande.
- Conserver les trois fichiers Compose dans le même dossier.
- Utiliser les fichiers Compose combinés lorsque des services dépendent les uns des autres.
- Ne pas utiliser `down -v` sauf si une réinitialisation des données est réellement souhaitée.
- Après une modification du Frontend, utiliser la commande de reconstruction ciblée pour éviter de reconstruire toute l'application.
