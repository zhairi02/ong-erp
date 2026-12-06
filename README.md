# ONG-ERP

**ERP web spécialisé pour les petites et moyennes ONG** — projet universitaire M1 MIAGE, Université Paris Nanterre.

> **Version 1.0.0 — preuve de concept.** Interface React reliée aux API, comptes et rôles, projets et missions, finances, bénévoles, reporting et documents. Le [dossier du rendu précédent](doc/dossier-rendu3.pdf) est conservé pour l’historique.

## Équipe et répartition

| Membre | GitHub | Responsabilité |
| --- | --- | --- |
| Fatoumata Dembélé | [@Fatou24d](https://github.com/Fatou24d) | Projets, missions, besoins d'affectation |
| Alexis Lacombe | [@AlexisLacombe](https://github.com/AlexisLacombe) | Dons, financements, dépenses, budgets |
| Mohammed Zhairi | [@zhairi02](https://github.com/zhairi02) | Bénévoles, disponibilités, affectations |

**Rendu 3** : Alexis (finances), Fatoumata (projets et missions), Mohammed (tableau de bord, rapports et export CSV). Le module bénévoles a été intégré depuis le travail du rendu précédent.

**Finalisation** : authentification par session, gestion des comptes, espace bénévole, documents, peuplement de démonstration et interface web intégrés par Mohammed.

## Stack

- **Frontend** : React 19, TypeScript, Vite, Vitest, ESLint.
- **Backend** : Java 21, Spring Boot 3, Maven, Spring Security, JdbcTemplate, JUnit.
- **Données** : PostgreSQL 17, migrations Flyway.
- **Développement** : Docker Compose, GitHub Actions.
- **Contrat HTTP** : API JSON sous `/api/v1/`.

## Lancement rapide (Docker — recommandé)

Le profil `local` utilise les comptes PostgreSQL. Voir [doc/auth.md](doc/auth.md) pour les commandes de connexion et les permissions. Le profil `demo` (HTTP Basic) est conservé pour les anciens tests ; la version finale utilise `local`. Voir [doc/api.md](doc/api.md).

Prérequis : Docker + plugin Docker Compose, Git.

```bash
cp .env.example .env
# Modifier POSTGRES_PASSWORD, ADMIN_PASSWORD et SEED_USER_PASSWORD avant le premier lancement.
docker compose up --build -d --wait --wait-timeout 180
```

- Application : **http://localhost:5173**
- Statut de l'API : **http://localhost:8080/api/v1/status**
- PostgreSQL (local uniquement) : `localhost:5432`

En cas de conflit de ports, modifier `FRONTEND_PORT`, `BACKEND_PORT` ou `POSTGRES_PORT` dans `.env`.

```bash
docker compose ps
docker compose logs -f
# Arrêter sans effacer les données
docker compose down
```

**Important :** cette configuration Docker est pensée pour le développement local, **pas pour une mise en production**. Les ports sont exposés uniquement sur `127.0.0.1`, et le mot de passe d'exemple doit être changé.

## Connexion et démonstration

Ouvrir l’interface et saisir l’organisation `ong-demo`, l’adresse `ADMIN_EMAIL` et le mot de passe `ADMIN_PASSWORD` configurés au premier démarrage. Les mots de passe doivent contenir au moins 12 caractères. Un changement de variable ne réinitialise pas un compte existant.

Avec `ONG_SEED_DEMO=true`, la base contient un jeu fictif cohérent (projets, missions, bénévoles, dons, dépenses, affectations et documents). Les comptes supplémentaires utilisent `SEED_USER_PASSWORD` lors de leur création. Voir [doc/backend-final.md](doc/backend-final.md) pour les identifiants par rôle et [doc/frontend.md](doc/frontend.md) pour les écrans.

Parcours de démonstration : ouvrir un projet, enregistrer un don ou une dépense, consulter une mission et ses besoins, affecter un bénévole disponible, puis consulter le bilan et exporter les rapports CSV. Les montants sont des opérations enregistrées, pas des paiements bancaires réels.

## Développement sans Docker

Prérequis : Java 21, Maven 3.9+, Node.js 22+, npm, PostgreSQL 17. Créer au préalable la base et l'utilisateur locaux.

Terminal backend :

```bash
cd backend
SPRING_PROFILES_ACTIVE=local ADMIN_EMAIL=admin@ong.test ADMIN_PASSWORD='votre_mot_de_passe_admin' \
DB_URL=jdbc:postgresql://localhost:5432/ong_erp DB_USER=ong_erp DB_PASSWORD='votre_mot_de_passe' mvn spring-boot:run
```

Terminal frontend :

```bash
cd frontend
npm ci
npm run dev
```

Vite redirige `/api` vers `http://localhost:8080` en développement. Les migrations SQL s'exécutent au lancement du backend via Flyway.

## Organisation du dépôt

```text
ong-erp/
├── frontend/                # React, TS, Vite, tests
├── backend/                 # Java 21, Spring Boot, Flyway, tests
├── doc/                     # Dossier original, architecture, MCD, backlog, workflow
├── .github/workflows/       # CI sur push et pull request
├── compose.yaml             # PostgreSQL + API + interface
├── .env.example             # Exemple de configuration locale
├── .gitignore
├── Makefile
└── README.md
```

## API et sécurité : état actuel

| Route | Méthode | État |
| --- | --- | --- |
| `/api/v1/status` | GET | Fonctionnelle, publique (statut uniquement) |
| `/api/v1/auth/csrf`, `/api/v1/auth/me` | GET | Jeton CSRF et compte connecté |
| `/api/v1/auth/login`, `/api/v1/auth/logout` | POST | Connexion et déconnexion |
| `/api/v1/utilisateurs` | GET / POST / PUT (par id) | Administrateur |
| `/api/v1/projets` | POST | Disponible selon le rôle (Fatoumata) |
| `/api/v1/projets/{id}` | GET | Disponible selon le rôle (Fatoumata) |
| `/api/v1/donateurs`, `/api/v1/dons`, `/api/v1/depenses` | GET / POST | Disponible selon le rôle (Alexis) |
| `/api/v1/projets/{id}/finances` | GET | Disponible selon le rôle (Alexis) |
| `/api/v1/missions/{id}/affectations` | GET / POST | Disponible selon le rôle (Mohammed) |
| `/api/v1/benevoles` | GET / POST | Disponible selon le rôle (équipe) |
| `/api/v1/benevoles/{id}` | GET / PUT / DELETE | Disponible selon le rôle (équipe) |
| `/api/v1/benevoles/{id}/disponibilites` | GET / POST | Disponible selon le rôle (équipe) |
| `/api/v1/projets/{id}/missions`, `/api/v1/missions/{id}/besoins` | GET / POST | Disponible selon le rôle (Fatoumata) |
| `/api/v1/dashboard`, `/api/v1/rapports/projets` | GET | Disponible selon le rôle (Mohammed) |
| `/api/v1/rapports/projets/{id}`, `/api/v1/rapports/projets/export` | GET | Disponible selon le rôle (Mohammed) |
| `/api/v1/projets/{id}/documents` | GET / POST | Documents du projet |
| `/api/v1/documents/{id}/telecharger` | GET | Télécharger un document |
| `/api/v1/documents/{id}` | DELETE | Supprimer un document |
| `/api/v1/espace-benevole/profil`, `/missions`, `/disponibilites` (sous espace-benevole) | GET | Espace personnel |
| `/api/v1/utilisateurs/{id}/benevole` | GET / PUT | Liaison compte et profil bénévole |

Les routes métier demandent une session et un rôle autorisé. Les utilisateurs sont rattachés à une organisation. Le profil `local` crée le premier compte admin au démarrage ; voir [doc/auth.md](doc/auth.md). L'ancien profil `demo` reste réservé aux essais HTTP Basic. Ne pas utiliser de données personnelles réelles.

## Tests / qualité

Depuis la racine du dépôt :

```bash
(cd backend && mvn -B clean verify)
(cd frontend && npm ci && npm run lint && npm run test && npm run build)
```

Les tests d'intégration PostgreSQL sont ignorés sans `ONG_TEST_DB_URL`. Pour les exécuter sur une base neuve indépendante des données locales :

```bash
docker run -d --name ong-erp-test-db -p 127.0.0.1:55432:5432 \
  -e POSTGRES_DB=ong_erp_test -e POSTGRES_USER=ong_erp \
  -e POSTGRES_PASSWORD=ong-test-local postgres:17-alpine
until docker exec ong-erp-test-db pg_isready -U ong_erp -d ong_erp_test; do sleep 2; done
(cd backend && ONG_TEST_DB_URL=jdbc:postgresql://localhost:55432/ong_erp_test \
  ONG_TEST_DB_USER=ong_erp ONG_TEST_DB_PASSWORD=ong-test-local mvn -B clean verify)
docker rm -f ong-erp-test-db
```

Le nom de conteneur et le port doivent être libres. Ne jamais utiliser une base de production pour ces tests. Flyway initialise les tables et les tests transactionnels annulent leurs données de test.

GitHub Actions lance les tests Java avec PostgreSQL, le lint/tests/build du frontend et une vérification du démarrage Docker Compose. Les résultats se consultent dans l'onglet Actions. Le fichier [doc/reporting.md](doc/reporting.md) décrit les indicateurs. Les résultats d’exécution doivent être vérifiés avant publication de la release.

## Limites de la preuve de concept

Pas de connexion bancaire, de paiement réel, de comptabilité réglementaire, de gestion des stocks ou des bénéficiaires, ni d’intégration WordCraft, GridCraft ou DeckCraft. Le stockage documentaire est limité à 8 Mio par fichier et ne comporte pas d’analyse antivirus. Le déploiement local ne constitue pas un environnement de production.
