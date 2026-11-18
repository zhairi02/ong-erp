-- Exemple local pour tester les affectations sans le module projets.
-- A lancer une seule fois sur une base de demonstration.

INSERT INTO projet (organisation_id, titre, description, budget_previsionnel, statut)
SELECT id, 'Distribution alimentaire', 'Projet de demonstration', 20000, 'EN_COURS'
FROM organisation WHERE slug = 'ong-demo';

INSERT INTO mission (organisation_id, projet_id, titre, debut, fin, lieu)
SELECT organisation_id, id, 'Preparation des colis',
       '2030-06-20 10:00:00+02', '2030-06-20 12:00:00+02', 'Entrepot'
FROM projet WHERE titre = 'Distribution alimentaire'
  AND organisation_id = (SELECT id FROM organisation WHERE slug = 'ong-demo')
ORDER BY id DESC LIMIT 1;

INSERT INTO besoin_mission (organisation_id, mission_id, competence, effectif_requis)
SELECT organisation_id, id, 'logistique', 2
FROM mission WHERE titre = 'Preparation des colis'
  AND organisation_id = (SELECT id FROM organisation WHERE slug = 'ong-demo')
ORDER BY id DESC LIMIT 1;

SELECT id, titre, debut, fin FROM mission
WHERE organisation_id = (SELECT id FROM organisation WHERE slug = 'ong-demo');
