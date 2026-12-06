# Module projets et missions

> Version finale : utiliser le profil `local` et la session décrite dans [auth.md](auth.md). Les exemples HTTP Basic ci-dessous sont historiques et nécessitent le profil `demo` et ses variables propres. L’interface web est disponible pour les opérations de ce module.

API REST sous `/api/v1`, authentification HTTP Basic avec le profil `demo`.
L'organisation est déterminée par `OrganisationCourante` (compte connecté en profil `local`, ONG de démonstration en profil `demo`), jamais par une valeur envoyée par le client.

## Routes

| Méthode | Route (après /api/v1) | Action |
|---|---|---|
| GET / POST | `/projets` | Lister / créer |
| GET / PUT | `/projets/{id}` | Consulter / modifier |
| GET / POST | `/projets/{id}/missions` | Lister / créer les missions |
| GET / PUT | `/missions/{id}` | Consulter / modifier |
| GET / POST | `/missions/{id}/besoins` | Lister / ajouter |
| PUT / DELETE | `/missions/{id}/besoins/{besoinId}` | Modifier l'effectif / supprimer |

Projet : `titre` (obligatoire), `description`, `budgetPrevisionnel` (obligatoire,
positif ou nul, au plus 12 chiffres entiers et 2 décimales), `objectifFamilles`
(positif ou nul), `dateDebut`, `dateFin` (ISO AAAA-MM-JJ), `statut` : BROUILLON
(par défaut), EN_COURS, TERMINE, ANNULE.

Mission : `titre`, `debut`, `fin` obligatoires (ISO avec décalage horaire),
`description`, `lieu`, `statut` : PLANIFIEE (par défaut), EN_COURS, TERMINEE, ANNULEE.
La fin doit être strictement après le début. Le projet est défini dans l'URL.

Besoin : `competence` (non vide, normalisée en minuscules), `effectifRequis`
(entier strictement positif). Le PUT d'un besoin accepte seulement `effectifRequis`.
Les PUT des projets/missions remplacent les champs du formulaire ; le statut
est conservé s'il est omis. Pas de suppression physique des projets/missions.
Une compétence est unique par mission. Une réduction sous le nombre d'affectations
confirmées ou une suppression d'un besoin occupé est refusée. Pour modifier les
horaires d'une mission, il faut d'abord annuler toutes ses affectations confirmées.
Les mutations de missions/besoins prennent le même verrou SQL que les affectations.
Les affectations sans compétence créées avant l'ajout de besoins restent inchangées.

Réponses : 200 (lecture/modification), 201 (création), 204 (suppression),
400 (formulaire invalide), 401 (non authentifié), 404 (ressource absente ou autre
organisation), 409 (conflit métier).

## Tester

Depuis la racine, avec Java 21, Maven et Docker Desktop :

```sh
cd backend
mvn -B clean verify
cd ..
```

Les tests PostgreSQL (y compris finances) sont ignorés sans `ONG_TEST_DB_URL`.
Pour les exécuter sur une base de test séparée :

```sh
cp -n .env.example .env
# Vérifier les mots de passe locaux dans .env avant de continuer.
docker compose up -d db
set -a
. ./.env
set +a
docker compose exec -T db psql -U "$POSTGRES_USER" -d "$POSTGRES_DB" -tc "SELECT 1 FROM pg_database WHERE datname='ong_erp_test'"
# Si la commande précédente ne retourne pas 1 :
docker compose exec -T db createdb -U "$POSTGRES_USER" ong_erp_test
export ONG_TEST_DB_URL="jdbc:postgresql://localhost:${POSTGRES_PORT:-5432}/ong_erp_test"
export ONG_TEST_DB_USER="$POSTGRES_USER"
export ONG_TEST_DB_PASSWORD="$POSTGRES_PASSWORD"
(cd backend && mvn -B clean verify)
docker compose up -d --build backend
```

Flyway applique les migrations existantes. Les tests HTTP utilisent MockMvc et
une base PostgreSQL réelle ; les données des tests sont annulées en fin de test.

## Démonstration des trois modules

Les commandes ci-dessous utilisent `curl` et Python 3 pour récupérer les IDs.
Charger `.env` comme ci-dessus. Ne pas publier les mots de passe.

```sh
API="http://localhost:${BACKEND_PORT:-8080}/api/v1"
req() { curl --fail-with-body -sS -u "$DEMO_USER:$DEMO_PASSWORD" -H 'Content-Type: application/json' "$@"; }
id() { python3 -c 'import json,sys; print(json.load(sys.stdin)["id"])'; }
P=$(req -X POST "$API/projets" -d '{"titre":"Distribution alimentaire","budgetPrevisionnel":20000,"objectifFamilles":50,"dateDebut":"2026-12-01","dateFin":"2026-12-31"}' | id)
M=$(req -X POST "$API/projets/$P/missions" -d '{"titre":"Préparation des colis","debut":"2026-12-10T09:00:00+01:00","fin":"2026-12-10T12:00:00+01:00","lieu":"Entrepôt"}' | id)
B=$(req -X POST "$API/missions/$M/besoins" -d '{"competence":"Logistique","effectifRequis":2}' | id)
req "$API/projets/$P/missions"
req "$API/missions/$M/besoins"
req -X POST "$API/dons" -d "{\"projetId\":$P,\"montant\":100,\"recuLe\":\"2026-12-01\"}"
V=$(req -X POST "$API/benevoles" -d '{"nom":"Bénévole Démo","competences":["logistique"]}' | id)
req -X POST "$API/benevoles/$V/disponibilites" -d '{"debut":"2026-12-10T08:00:00+01:00","fin":"2026-12-10T13:00:00+01:00"}'
req -X POST "$API/missions/$M/affectations" -d "{\"benevoleId\":$V,\"competence\":\"logistique\"}"
req "$API/projets/$P/finances"
req "$API/missions/$M/affectations"
# Doit renvoyer 409 : un bénévole est confirmé sur ce besoin.
req -X DELETE "$API/missions/$M/besoins/$B"
```

## Vérifier le reporting (rendu 3)

Après le scénario, consulter le tableau de bord et le rapport du projet via les routes décrites dans [reporting.md](reporting.md). Les montants et les places restantes doivent correspondre aux opérations précédentes.
