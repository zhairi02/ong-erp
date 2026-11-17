# Modèle de données initial

Référence SQL : [`V1__schema_initial.sql`](../backend/src/main/resources/db/migration/V1__schema_initial.sql).

| Table | Usage | Références principales |
| --- | --- | --- |
| `organisation` | Cloisonnement des ONG | — |
| `utilisateur`, `role`, `utilisateur_role` | Comptes et rôles | organisation, utilisateur |
| `projet` | Projets humanitaires | organisation |
| `mission` | Missions prévues pour un projet | projet |
| `besoin_mission` | Compétences et effectifs requis | mission |
| `donateur`, `don`, `depense` | Financements | projet, donateur |
| `benevole`, `competence_benevole` | Profils et compétences | organisation, utilisateur éventuel |
| `disponibilite` | Créneaux du bénévole | benevole |
| `affectation` | Participation d'un bénévole à une mission | mission, benevole |
| `document_projet` | Métadonnées des documents | projet, auteur éventuel |

## Principes

- Les identifiants sont des `BIGINT` auto-générés.
- Chaque donnée métier appartient à une `organisation`.
- Les relations vers une autre entité métier portent **(organisation_id, identifiant)**.
- `budget_previsionnel` représente un objectif / plafond prévisionnel. Le **solde courant** n'est pas un champ éditable : il sera obtenu depuis les dons et dépenses persistés, selon une règle définie par Alexis et validée en équipe.
- `disponibilite` et `mission` utilisent des timestamps avec fuseau. Les chevauchements et compétences nécessaires restent des règles de service à tester.
- `besoin_mission` appartient fonctionnellement à Fatoumata, `affectation` à Mohammed.
- `document_projet` **ne stocke pas** le contenu des fichiers : la stratégie de stockage doit être décidée.

## À préciser avant la mise en œuvre métier

- Comment compter les dons non affectés à un projet (le MVP choisit de rattacher chaque don à un projet).
- Gestion des affectations annulées et de la capacité restante.
- Règle de disponibilité : créneau contenant toute la durée de mission, fuseaux, doublons.
- Durée de conservation des données et stockage des documents.
- Multi-organisation : autorisations et politique de filtrage par utilisateur.

**Important :** après une première application de Flyway, ne plus modifier `V1__schema_initial.sql` : créer une migration `V2__...sql` pour toute évolution.
