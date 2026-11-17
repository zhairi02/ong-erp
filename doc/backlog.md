# Backlog — première organisation du travail

**Les cases non cochées représentent du travail restant.** Les tickets GitHub doivent être créés depuis cette liste, avec un responsable et des critères d'acceptation.

## Initialisation du projet (commun)

- [x] Monorepo, README, `.gitignore`, `compose.yaml`, socle React et Spring Boot.
- [x] Modèle SQL initial et migrations Flyway.
- [x] Workflow CI GitHub défini.
- [x] API de statut + tests de démarrage simples.
- [ ] Publier le dépôt sur GitHub et inviter les membres.
- [ ] Vérifier un build complet Docker sur une machine équipée et la CI GitHub.
- [ ] Valider le schéma et la stratégie d'authentification en équipe.
- [ ] Choisir la licence et ajouter `LICENSE`.

## Itération 1

- [ ] [Commun] Créer connexion / déconnexion / rôles et protection par organisation.
- [ ] [Fatoumata] CRUD projets : formulaire, liste, détail, validation.
- [ ] [Fatoumata] CRUD missions et calendrier.
- [ ] [Fatoumata] Définir et afficher les besoins en compétences et effectifs.
- [ ] [Commun] Tests de refus d'accès aux projets d'une autre ONG.

## Itération 2

- [ ] [Alexis] CRUD donateurs, dons, dépenses, affectation des fonds à un projet.
- [ ] [Alexis] Calculer le solde depuis les mouvements persistés + tests de calcul.
- [ ] [Mohammed] CRUD bénévoles, compétences, disponibilités.
- [ ] [Mohammed] Affectation à une mission et règles de disponibilité + tests.
- [ ] [Commun] Enchaîner les scénarios 1, 2 et 3.

## Version 1.0.0 (PoC)

- [ ] [Commun] Dépôt contrôlé de documents liés aux projets (sécurité et fichiers).
- [ ] [Commun] Exports CSV et tableau de bord calculé.
- [ ] [Commun] Tests d'intégration, guide de démonstration et rapport final.
- [ ] [Commun] Ajouter une description OpenAPI/Swagger.
- [ ] [Commun] Tag Git `v1.0.0` et journal de changements à jour.

## Hors périmètre MVP

Stocks, bénéficiaires, IA prédictive, paiement réel, banque, données médicales et intégration native WordCraft/GridCraft/DeckCraft.
