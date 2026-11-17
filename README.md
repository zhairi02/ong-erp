# ONG-ERP

**ERP web spécialisé pour les petites et moyennes ONG** — projet universitaire M1 MIAGE, Université Paris Nanterre.

> **État : socle technique v0.1.0.** Le tableau d'accueil et l'API de statut sont fonctionnels une fois les dépendances installées. Les trois modules métier, la connexion et les documents sont **à développer** : aucun parcours métier n'est présenté comme terminé.

## Équipe et répartition

| Membre | GitHub | Responsabilité |
| --- | --- | --- |
| Fatoumata Dembélé | [@Fatou24d](https://github.com/Fatou24d) | Projets, missions, besoins d'affectation |
| Alexis Lacombe | [@AlexisLacombe](https://github.com/AlexisLacombe) | Dons, financements, dépenses, budgets |
| Mohammed Zhairi | [@zhairi02](https://github.com/zhairi02) | Bénévoles, disponibilités, affectations |

**Socle commun** : authentification/roles, navigation, tableau de bord, documents, exports CSV, intégration et tests.

## Stack

- **Frontend** : React 19, TypeScript, Vite, Vitest, ESLint.
- **Backend** : Java 21, Spring Boot 3, Maven, Spring Security, Spring Data JPA, JUnit.
- **Données** : PostgreSQL 17, migrations Flyway.
- **Développement** : Docker Compose, GitHub Actions.
- **Contrat HTTP** : API JSON sous `/api/v1/`.

## Lancement rapide (Docker — recommandé)

Prérequis : Docker + plugin Docker Compose, Git.

```bash
cp .env.example .env
# Facultatif : modifier POSTGRES_PASSWORD dans .env avant le premier lancement
docker compose up --build -d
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
# ⚠ Supprimer aussi les données locales
docker compose down -v
```

**Important :** cette configuration Docker est pensée pour le développement local, **pas pour une mise en production**. Les ports sont exposés uniquement sur `127.0.0.1`, et le mot de passe d'exemple doit être changé.

## Développement sans Docker

Prérequis : Java 21, Maven 3.9+, Node.js 22+, npm, PostgreSQL 17. Créer au préalable la base et l'utilisateur locaux.

Terminal backend :

```bash
cd backend
DB_URL=jdbc:postgresql://localhost:5432/ong_erp DB_USER=ong_erp DB_PASSWORD='votre_mot_de_passe' mvn spring-boot:run
```

Terminal frontend :

```bash
cd frontend
npm install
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
| `/api/v1/projets` | POST | À développer (Fatoumata) |
| `/api/v1/projets/{id}` | GET | À développer (Fatoumata) |
| `/api/v1/dons` | POST | À développer (Alexis) |
| `/api/v1/missions/{id}/affectations` | POST | À développer (Mohammed) |
| `/api/v1/projets/{id}/documents` | POST | À développer (commun) |

Toutes les autres routes de l'API sont **refusées par défaut** tant que la connexion et les contrôles d'accès par organisation ne sont pas implémentés. Ne pas ajouter une route métier en `permitAll` pour contourner le socle de sécurité. Ne pas utiliser de données personnelles réelles.

## Tests / qualité

```bash
cd backend && mvn test
cd frontend && npm install && npm run lint && npm run test && npm run build
```

La CI GitHub est définie dans `.github/workflows/ci.yml`. Les builds devront s'exécuter sur GitHub après publication du dépôt. **Aucun taux de couverture n'est annoncé à ce stade.**

## Process Git en équipe

1. Créer un dépôt GitHub **privé** `ong-erp` **vide** (sans README ni .gitignore GitHub).
2. Importer les fichiers de ce dossier, faire le premier commit sur `main` et pousser.
3. Inviter les deux autres membres en tant que collaborateurs.
4. Protéger `main` : PR obligatoires, au moins une approbation et CI verte, après le premier push.
5. Travailler sur des branches `feat/projets-*`, `feat/finances-*`, `feat/benevoles-*`, `chore/*`.

Commandes exactes : voir [doc/git-workflow.md](doc/git-workflow.md).

## Documentation

- [Dossier de lancement (PDF d'origine)](doc/dossier-lancement.pdf)
- [Synthèse du dossier](doc/dossier-lancement.md)
- [Architecture et périmètre](doc/architecture.md)
- [Modèle de données / schéma SQL](doc/modele-donnees.md)
- [Conventions API](doc/api.md)
- [Backlog initial](doc/backlog.md)
- [Convention Git et publication](doc/git-workflow.md)

## Licence

**À choisir ensemble par l'équipe.** Aucune licence open source n'est accordée implicitement par la présence du code sur GitHub. Un fichier `LICENSE` sera ajouté lorsque le choix sera validé, conformément au dossier de lancement.
