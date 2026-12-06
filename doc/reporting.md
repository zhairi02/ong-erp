# Tableau de bord et reporting

> Version finale : utiliser le profil `local` et la session décrite dans [auth.md](auth.md). Les exemples HTTP Basic ci-dessous sont historiques et nécessitent le profil `demo` et ses variables propres. L’interface web est disponible pour les opérations de ce module.

## Routes (profil demo, authentification HTTP Basic)

| GET | Résultat |
| --- | --- |
| `/api/v1/dashboard` | Indicateurs de l'organisation |
| `/api/v1/rapports/projets` | Bilans de tous les projets |
| `/api/v1/rapports/projets/{id}` | Bilan d'un projet (404 si absent ou externe) |
| `/api/v1/rapports/projets/export` | CSV des bilans de projets |

Les montants sont calculés depuis les dons et dépenses. Le solde correspond aux dons moins les dépenses, et le budget restant au budget prévisionnel moins les dépenses. Les projets annulés sont conservés dans le bilan financier.

Les missions à venir sont les missions planifiées dont le début est futur. Les affectations confirmées des missions annulées ne sont pas comptées. Les places restantes sont calculées par compétence pour les missions planifiées ou en cours, sans valeur négative. Un bénévole disponible est actif, couvert par un créneau à l'instant de consultation et sans mission planifiée/en cours confirmée à cet instant. Il ne s'agit pas d'une prévision de disponibilité pour une mission future.

## Essais

Avec les services démarrés selon le README :

```bash
# Avec le mot de passe configuré dans .env (curl le demande).
curl -u coordinateur http://localhost:8080/api/v1/dashboard
curl -u coordinateur http://localhost:8080/api/v1/rapports/projets
curl -u coordinateur http://localhost:8080/api/v1/rapports/projets/1
curl -f -u coordinateur http://localhost:8080/api/v1/rapports/projets/export -o rapports-projets.csv
```

Remplacer `1` par l'identifiant d'un projet existant. Le CSV est en UTF-8, séparé par des points-virgules, avec des montants décimaux non arrondis par le code. L'export est aussi accessible via le proxy Nginx (port 5173).

Tests : `ReportingServiceTest` vérifie les totaux et l'export ; `ReportingPostgresTest` vérifie les requêtes SQL, les données croisées, les réponses HTTP et le cloisonnement. Les tests PostgreSQL demandent une base de test séparée, voir le README.
