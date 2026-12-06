# Module finances

> Version finale : utiliser le profil `local` et la session décrite dans [auth.md](auth.md). Les exemples HTTP Basic ci-dessous sont historiques et nécessitent le profil `demo` et ses variables propres. L’interface web est disponible pour les opérations de ce module.

Le module est développé côté backend. Il permet d'enregistrer les donateurs, les dons et les
dépenses d'un projet, puis de consulter son bilan financier.

## Lancement local

Même lancement que le module bénévoles (profil `demo`, voir [benevoles.md](benevoles.md)) :

```bash
cp .env.example .env
# Modifier les mots de passe dans .env
docker compose up --build -d db backend
```

Pour les anciens essais isolés en profil `demo`, créer si nécessaire un projet fictif avec un budget
prévisionnel de 20 000 € :

```bash
docker compose exec -T db psql -U ong_erp -d ong_erp < doc/demo-finances.sql
```

La commande affiche l'identifiant du projet créé. On l'utilise dans les exemples suivants.

## Routes

| Méthode | URL | Fonction |
| --- | --- | --- |
| GET | `/api/v1/donateurs` | Liste des donateurs |
| POST | `/api/v1/donateurs` | Ajout d'un donateur |
| GET | `/api/v1/donateurs/{id}` | Fiche d'un donateur |
| PUT | `/api/v1/donateurs/{id}` | Modification d'un donateur |
| GET | `/api/v1/dons` | Liste des dons de l'ONG |
| POST | `/api/v1/dons` | Enregistrement d'un don |
| GET | `/api/v1/projets/{id}/dons` | Dons d'un projet |
| POST | `/api/v1/depenses` | Enregistrement d'une dépense |
| GET | `/api/v1/depenses/{id}` | Détail d'une dépense |
| GET | `/api/v1/projets/{id}/depenses` | Dépenses d'un projet |
| GET | `/api/v1/projets/{id}/finances` | Bilan financier du projet |

## Exemple avec curl

Remplacer le mot de passe par celui choisi dans `.env` et `1` par l'identifiant du projet.

```bash
curl -u coordinateur:VOTRE_MOT_DE_PASSE -H 'Content-Type: application/json' \
  -d '{"nom":"Fondation Solidaire","email":"contact@fondation.test","organisation":"Fondation"}' \
  http://localhost:8080/api/v1/donateurs

curl -u coordinateur:VOTRE_MOT_DE_PASSE -H 'Content-Type: application/json' \
  -d '{"projetId":1,"donateurId":1,"montant":1500,"recuLe":"2026-11-02","reference":"VIR-001"}' \
  http://localhost:8080/api/v1/dons

curl -u coordinateur:VOTRE_MOT_DE_PASSE -H 'Content-Type: application/json' \
  -d '{"projetId":1,"montant":500,"recuLe":"2026-11-05"}' \
  http://localhost:8080/api/v1/dons

curl -u coordinateur:VOTRE_MOT_DE_PASSE -H 'Content-Type: application/json' \
  -d '{"projetId":1,"libelle":"Location camion","montant":350,"depenseeLe":"2026-11-06"}' \
  http://localhost:8080/api/v1/depenses

curl -u coordinateur:VOTRE_MOT_DE_PASSE http://localhost:8080/api/v1/projets/1/finances
```

Réponse attendue :

```json
{"projetId":1,"budgetPrevisionnel":20000.00,"totalDons":2000.00,"totalDepenses":350.00,
 "soldeDonsMoinsDepenses":1650.00,"budgetMoinsDepenses":19650.00}
```

## Règles métier

- Les montants sont des `BigDecimal`, strictement positifs, avec deux décimales au maximum.
- Un don est toujours lié à un projet. Le donateur est facultatif (don anonyme).
- Le projet et le donateur doivent appartenir à l'ONG courante, sinon la réponse est `404`.
- Le budget prévisionnel est celui saisi sur le projet. Les totaux de dons et de dépenses sont
  recalculés à chaque appel à partir des opérations enregistrées.
- `soldeDonsMoinsDepenses` correspond à l'argent réellement disponible.
  `budgetMoinsDepenses` indique ce qu'il reste du budget prévu.

La migration `V3__finances_donateur.sql` ajoute l'organisme du donateur (champ `organisation`).

## Tests

```bash
cd backend
mvn -B clean verify
```

Le test `FinancesPostgresTest` vérifie les routes avec une vraie base PostgreSQL et Flyway.
Il est ignoré sans base. Pour le lancer avec la base Docker (une base dédiée aux tests est
préférable) :

```bash
docker compose up -d db
cd backend
ONG_TEST_DB_URL=jdbc:postgresql://localhost:5432/ong_erp ONG_TEST_DB_USER=ong_erp \
ONG_TEST_DB_PASSWORD='mot_de_passe_postgres' mvn -B test -Dtest=FinancesPostgresTest
```

Les données créées par ce test sont annulées à la fin de chaque test.
