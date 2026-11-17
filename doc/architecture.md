# Architecture et règles d'équipe

## Vue technique

```text
Navigateur
    │
    ▼
React / TypeScript / Vite (frontend)
    │ JSON HTTP /api/v1/*
    ▼
Spring Boot / Java 21 (backend)
    ├── Sécurité et contrôle des rôles (à implémenter)
    ├── Projets et missions (Fatoumata)
    ├── Finances et budgets (Alexis)
    ├── Bénévoles et affectations (Mohammed)
    └── Documents / exports / tableau de bord (commun)
    │
    ▼
PostgreSQL / Flyway
```

## Décisions de départ

- **Monorepo** : chaque membre travaille sur un module identifié, avec intégration commune.
- **Build backend Maven** : choix de démarrage de ce dépôt. Le dossier de lancement impose Java 21 + Spring Boot, sans imposer Maven ou Gradle ; décision réversible.
- **Modèle PostgreSQL initial** : fichier `backend/src/main/resources/db/migration/V1__schema_initial.sql`.
- **API préfixée** : `/api/v1/`.
- **Sécurité en attente** : la route de statut est la seule route publique, pas d'authentification simulée.
- **Cloisonnement organisation** : toutes les données métier portent `organisation_id`; les clés étrangères composées empêchent les relations directes entre organisations. Les services devront en plus filtrer chaque requête selon l'organisation du compte connecté : **non implémenté**.
- **Données** : aucun compte par défaut ; aucun jeu réel de bénéficiaires ; aucun solde financier stocké comme vérité.
- **Dépôt de documents** : seules les métadonnées sont modélisées, l'upload et le stockage restent à implémenter.
- **Aucune mise en production** de cette configuration locale sans audit de sécurité, authentification réelle et gestion des secrets.

## Découpage futur du code Java

```text
fr.univparisnanterre.ongerp/
  api/           # statut et réponses HTTP communes
  config/        # configuration de sécurité
  projets/       # domaine Fatoumata (à créer)
  finances/      # domaine Alexis (à créer)
  benevoles/     # domaine Mohammed (à créer)
  documents/     # domaine partagé (à créer)
  auth/          # domaine partagé (à créer)
```

Mettre les validations métier dans des `Service`, l'accès aux données dans des `Repository`, les contrôleurs dans des `Controller`, et exposer des DTO plutôt que directement les entités JPA.

## Contrat d'accès à ajouter pendant l'itération 1

- Définir authentification et cycle de vie des sessions/tokens.
- Appliquer les rôles côté serveur (ADMIN, CHEF_PROJET, FINANCIER, COORDINATEUR, BENEVOLE).
- Bloquer l'accès inter-organisation, y compris par identifiant deviné.
- Valider les requêtes avec Bean Validation et homogénéiser les erreurs JSON.
- Ajouter tests d'accès autorisé, interdit et données d'une autre ONG.
