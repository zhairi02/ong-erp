# ONG-ERP — Dossier de projet, rendu 3

Université Paris Nanterre — M1 MIAGE, Ingénierie des systèmes intelligents

Version 0.2.0 — 30 novembre 2026

Fatoumata Dembélé · Alexis Lacombe · Mohammed Zhairi

Dépôt : https://github.com/zhairi02/ong-erp

## 1. Objectif et évolution du projet

ONG-ERP est un ERP destiné aux petites et moyennes organisations non gouvernementales. Il doit permettre de suivre dans un même système les projets humanitaires, les missions, les financements et les bénévoles. Le but est de limiter les doubles saisies et de faciliter le suivi des ressources et la coordination.

Le dossier de lancement prévoyait trois modules métier, un socle commun, une interface web et un espace documentaire. Le rendu 2 a introduit la gestion des bénévoles. Pour ce troisième rendu, nous poursuivons le développement backend des trois modules et ajoutons un module de reporting qui utilise leurs données. Le frontend reste une maquette de navigation et de présentation des modules.

## 2. Répartition des fonctionnalités

- **Alexis Lacombe (@AlexisLacombe)** — module finances : gestion des donateurs, enregistrement des dons et dépenses, consultation par projet et calcul du bilan financier. Branche `feat/finances-api`, commit `61875bb`.
- **Fatoumata Dembélé (@Fatou24d)** — module projets et missions : création, consultation et modification des projets et missions, statuts, compétences et effectifs nécessaires. Branche `feat/projets-missions-api`, commit `f86ec99`.
- **Mohammed Zhairi (@zhairi02)** — module reporting : tableau de bord de l'ONG, rapports financiers et opérationnels par projet et export CSV. Le module bénévoles du rendu précédent est également intégré (commit `ee17759`).

Les contributions d'Alexis et Fatoumata sont intégrées dans `main` (fusions `3ba71f8` et `9981bc3`). La contribution reporting et les modifications transversales sont destinées à compléter le rendu v0.2.0. Les commits et le tag Git permettent d'identifier la version exacte du code rendu.

## 3. Fonctionnalités et règles métier

**Projets et missions.** Un projet possède un titre, un budget prévisionnel, un objectif en familles, des dates et un statut. Un projet contient plusieurs missions avec horaires, lieu et besoins en compétences. Les dates, budgets et effectifs sont contrôlés. Les horaires ne peuvent pas être modifiés lorsqu'il existe des affectations confirmées ; un besoin ne peut pas être réduit en dessous du nombre d'affectations confirmées.

**Finances.** Les dons et les dépenses sont rattachés à un projet de la même organisation. Les montants sont strictement positifs et traités en BigDecimal. Un donateur est facultatif. Le bilan distingue le budget prévisionnel des sommes effectivement reçues. Le solde est égal aux dons moins les dépenses ; le budget restant est égal au budget prévisionnel moins les dépenses.

**Bénévoles.** Le module existant gère les profils, les compétences, les disponibilités et les affectations. L'affectation vérifie le créneau, l'état du bénévole, ses compétences, les places disponibles et les conflits horaires. Une affectation peut être annulée et un bénévole désactivé.

**Reporting.** Le tableau de bord rassemble les nombres de projets et de missions par statut, les bénévoles actifs et disponibles, les affectations confirmées, les besoins non couverts et les indicateurs financiers. Les rapports par projet sont calculés à partir des données persistées, sans stocker de totaux redondants. Les dons et dépenses sont agrégés séparément pour éviter les doubles comptes. Le CSV reprend les rapports de tous les projets. Les missions annulées sont exclues des affectations confirmées ; les besoins restant à couvrir concernent les missions planifiées ou en cours. Un bénévole disponible est actif, couvert par un créneau à l'instant de consultation et sans mission en cours ou planifiée confirmée à cet instant.

## 4. Architecture et données

Le projet est organisé en monorepo. Le frontend React/TypeScript/Vite est servi par Nginx et transmet les requêtes `/api` au backend. Le backend Java 21/Spring Boot utilise des contrôleurs REST et des services métier. Les requêtes SQL des modules utilisent JdbcTemplate ; PostgreSQL 17 assure la persistance et Flyway applique les migrations.

Organisation → Projets → Missions → Besoins / Affectations.

Organisation → Bénévoles → Compétences / Disponibilités → Affectations.

Projets → Dons / Dépenses ; Donateurs → Dons.

Le reporting lit ces données et expose des résultats JSON ou CSV. Les tables utilisent des clés étrangères composées avec `organisation_id` pour limiter les relations entre organisations. Les migrations existantes V1 à V3 sont conservées ; le reporting n'a pas besoin de nouvelle table.

## 5. API et accès

- `/api/v1/status` : état et version de l'application.
- `/api/v1/projets`, `/api/v1/projets/{id}/missions`, `/api/v1/missions/{id}/besoins` : gestion opérationnelle.
- `/api/v1/donateurs`, `/api/v1/dons`, `/api/v1/depenses`, `/api/v1/projets/{id}/finances` : gestion financière.
- `/api/v1/benevoles`, `/api/v1/benevoles/{id}/disponibilites`, `/api/v1/missions/{id}/affectations` : bénévoles.
- `/api/v1/dashboard`, `/api/v1/rapports/projets`, `/api/v1/rapports/projets/{id}`, `/api/v1/rapports/projets/export` : reporting (GET).

La documentation détaillée se trouve dans `doc/api.md` et les fichiers de chaque module. Les routes métier sont protégées par HTTP Basic dans le profil local `demo`. L'organisation de démonstration est déterminée côté serveur. Les accès métier sont fermés hors de ce profil. La connexion définitive, les rôles par utilisateur et le choix d'organisation à partir de la session restent à développer. Le mode demo n'est pas destiné à une mise en production.

## 6. Conteneurisation

Docker Compose regroupe trois services : `db` (PostgreSQL 17), `backend` (Java/Spring Boot) et `frontend` (React compilé et servi par Nginx). Les images backend et frontend sont construites en plusieurs étapes. Les services communiquent sur le réseau Compose, et un volume `postgres_data` conserve la base. Les ports hôte sont liés à 127.0.0.1. Les paramètres et mots de passe locaux sont fournis dans `.env`, à partir de `.env.example`.

Des contrôles de santé permettent d'attendre PostgreSQL, puis le backend et le proxy Nginx. Après configuration des mots de passe locaux, la commande `docker compose up --build -d --wait --wait-timeout 180` construit et démarre les services. Le frontend est accessible sur localhost:5173, l'API sur localhost:8080. `docker compose ps` affiche l'état ; `docker compose down` arrête les conteneurs en conservant la base.

## 7. Tests et intégration continue

Les tests JUnit existants vérifient les règles des bénévoles, des finances et des projets. Les tests MockMvc avec PostgreSQL vérifient notamment les routes, les montants, les affectations et l'isolation des organisations. Les tests du reporting couvrent les totaux, le CSV, les résultats des requêtes SQL, les affectations annulées et l'accès aux données d'une autre organisation.

Le workflow GitHub Actions prévoit trois vérifications : compilation et tests Java avec PostgreSQL de test ; lint, tests Vitest et build frontend ; construction et démarrage des trois conteneurs avec requêtes HTTP de contrôle. Les commandes de test local sont dans le README. Les tests PostgreSQL doivent être exécutés sur une base séparée. Les résultats d'exécution et le nombre de tests réussis restent à vérifier à partir des sorties Maven et GitHub Actions ; aucun résultat chiffré n'est annoncé ici sans exécution.

## 8. Démonstration et suite du projet

Scénario de démonstration : créer un projet de distribution alimentaire avec un budget de 20 000 €, enregistrer deux dons totalisant 2 000 € et deux dépenses totalisant 350 €, créer une mission avec un besoin de deux bénévoles en logistique, créer un bénévole compétent et disponible puis l'affecter. Le rapport doit indiquer 1 650 € de solde, 19 650 € de budget restant et une place encore à couvrir. Le CSV doit reprendre les mêmes résultats. La documentation des modules contient les requêtes à utiliser.

La version 0.2.0 vise un backend démontrable. Les prochains travaux concernent les écrans de gestion, l'authentification et les rôles définitifs, les documents de projet et la finition de la preuve de concept. La gestion des stocks, des bénéficiaires, les paiements réels et l'IA prédictive restent hors périmètre initial.

Le rendu est figé après vérification par un commit sur `main` et le tag annoté `v0.2.0`. Le dossier de lancement initial est conservé dans `doc/dossier-lancement.pdf`.
