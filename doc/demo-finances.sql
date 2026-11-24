-- Projet fictif pour tester le module finances sans le module projets.
-- A lancer une seule fois sur une base de demonstration.

INSERT INTO projet (organisation_id, titre, description, budget_previsionnel, statut)
SELECT id, 'Aide scolaire', 'Projet de demonstration finances', 20000, 'EN_COURS'
FROM organisation WHERE slug = 'ong-demo'
RETURNING id, titre, budget_previsionnel;
