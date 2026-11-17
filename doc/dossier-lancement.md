# ONG-ERP — Synthèse du dossier de lancement

**Projet universitaire M1 MIAGE, Ingénierie des systèmes intelligents — Université Paris Nanterre.**  
**Rendu 01 du 10 novembre 2026.**

Ce fichier est une **synthèse de travail**, et non la transcription intégrale. La version de référence est le [PDF d'origine](dossier-lancement.pdf).

## Objectif

Créer une plateforme web de coordination des projets humanitaires, des financements, des bénévoles et des documents de suivi. Cible : petites et moyennes ONG. Livrable : **preuve de concept v1.0.0**.

## Fonctionnalités majeures attribuées

- **Fatoumata Dembélé — @Fatou24d** : projets, échéances, missions, compétences et effectifs nécessaires.
- **Alexis Lacombe — @AlexisLacombe** : dons, donateurs, financements, dépenses, affectations budgétaires.
- **Mohammed Zhairi — @zhairi02** : bénévoles, compétences, disponibilités, affectation aux missions.

**Frontière importante** : Fatoumata définit les missions et leurs besoins ; Mohammed gère les bénévoles et leurs affectations. Connexion/roles, navigation, tableau de bord, documents et exports CSV sont collectifs.

## Scénarios de démonstration

1. **Projet alimentaire** : budget de 20 000 €, cible de 500 familles, deux missions à planifier.
2. **Financement** : don de 2 000 € puis dépense de 350 € ; solde calculé depuis les mouvements.
3. **Affectation / bilan** : besoins d'une mission, bénévoles disponibles, compte rendu et export des dépenses.

## Architecture retenue

- React + TypeScript + Vite.
- API REST JSON `/api/v1/*` (HTTPS en déploiement).
- Java 21, Spring Boot, Spring Security, Spring Data JPA, JUnit.
- PostgreSQL et fichiers liés aux projets.
- Migrations Flyway, Docker Compose, GitHub Actions, OpenAPI à étudier/introduire progressivement.

## Hors périmètre initial

Stocks, gestion des bénéficiaires, IA prédictive, connexions bancaires, paiements réels, comptabilité réglementaire et données médicales. WordCraft, GridCraft et DeckCraft sont des **pistes d'évolution**, pas des intégrations acquises.

## Plan de livraison

1. **Initialisation** : dépôt, documentation, backlog, schéma BD, socle React/Spring, CI.
2. **Itération 1** : connexion, roles, projets et missions.
3. **Itération 2** : dons/budgets, bénévoles/affectations.
4. **PoC v1.0.0** : documents, exports, tableau de bord, démonstration et tests.

Le travail est suivi via issues, branches courtes et pull requests relues par un autre membre.
