DO $$
DECLARE
    ong BIGINT;
    p BIGINT[] := ARRAY[]::BIGINT[];
    m BIGINT[] := ARRAY[]::BIGINT[];
    b BIGINT[] := ARRAY[]::BIGINT[];
    d BIGINT[] := ARRAY[]::BIGINT[];
    nouveau BIGINT;
    auteur BIGINT;
    i INTEGER;
    j INTEGER;
    ligne RECORD;
    debut_mission TIMESTAMPTZ;
    fin_mission TIMESTAMPTZ;
    fichier BYTEA;
BEGIN
    SELECT id INTO ong FROM organisation WHERE slug = 'ong-demo' FOR UPDATE;
    IF ong IS NULL THEN RAISE EXCEPTION 'Organisation ong-demo introuvable'; END IF;
    IF EXISTS (SELECT 1 FROM jeu_demo_installe WHERE organisation_id = ong) THEN RETURN; END IF;

    UPDATE organisation SET nom = 'Solidarités Horizon' WHERE id = ong AND nom = 'ONG Demo';

    -- On ne remplace aucune donnee existante et on utilise les identifiants generes.
    FOR ligne IN SELECT * FROM (VALUES
        ('Solidarité alimentaire', 'Distribution de colis et de repas aux familles en difficulté.', 20000, 500, 'EN_COURS', -45, 80),
        ('Hiver solidaire', 'Collecte et distribution de vêtements chauds et de couvertures.', 12500, 240, 'EN_COURS', -20, 90),
        ('Accès à l’éducation', 'Ateliers de soutien scolaire et distribution de fournitures.', 18000, 180, 'EN_COURS', -60, 120),
        ('Santé de proximité', 'Ateliers de prévention et information sur les services de santé.', 9500, 150, 'TERMINE', -100, -12),
        ('Jardins partagés', 'Aménagement de jardins collectifs et ateliers de sensibilisation.', 8000, 75, 'BROUILLON', 20, 150)
    ) AS v(titre, description, budget, familles, statut, debut, fin) LOOP
        INSERT INTO projet(organisation_id,titre,description,budget_previsionnel,objectif_familles,statut,date_debut,date_fin)
        VALUES (ong,ligne.titre,ligne.description,ligne.budget,ligne.familles,ligne.statut,current_date+ligne.debut,current_date+ligne.fin)
        RETURNING id INTO nouveau;
        p := array_append(p,nouveau);
    END LOOP;

    FOR ligne IN SELECT * FROM (VALUES
        (1,'Préparation des colis','Entrepôt central',-7,9,12,'TERMINEE'),
        (1,'Distribution de quartier','Maison des associations',2,9,13,'PLANIFIEE'),
        (1,'Collecte de denrées','Marché couvert',8,10,14,'PLANIFIEE'),
        (2,'Tri des vêtements','Entrepôt central',-3,10,13,'TERMINEE'),
        (2,'Distribution de couvertures','Centre social',4,14,18,'PLANIFIEE'),
        (2,'Collecte auprès des commerces','Place du marché',12,9,12,'PLANIFIEE'),
        (3,'Atelier de soutien scolaire','Bibliothèque municipale',1,14,17,'PLANIFIEE'),
        (3,'Distribution de fournitures','Maison de quartier',6,10,13,'PLANIFIEE'),
        (3,'Atelier de lecture','Bibliothèque municipale',-10,15,17,'TERMINEE'),
        (4,'Journée de prévention','Centre social',-18,9,15,'TERMINEE'),
        (4,'Accueil et orientation','Maison des associations',-14,10,13,'TERMINEE'),
        (5,'Préparation du jardin','Jardin collectif',25,9,12,'PLANIFIEE')
    ) AS v(projet,titre,lieu,jour,hdeb,hfin,statut) LOOP
        debut_mission := (current_date+ligne.jour + make_time(ligne.hdeb,0,0)) AT TIME ZONE 'Europe/Paris';
        fin_mission := (current_date+ligne.jour + make_time(ligne.hfin,0,0)) AT TIME ZONE 'Europe/Paris';
        INSERT INTO mission(organisation_id,projet_id,titre,description,debut,fin,lieu,statut)
        VALUES(ong,p[ligne.projet],ligne.titre,'Coordination de l’équipe, accueil et suivi de la mission.',debut_mission,fin_mission,ligne.lieu,ligne.statut)
        RETURNING id INTO nouveau;
        m := array_append(m,nouveau);
    END LOOP;

    FOR ligne IN SELECT * FROM (VALUES
        ('Camille Laurent','camille',ARRAY['logistique','accueil']),
        ('Nora Benali','nora',ARRAY['traduction','accueil']),
        ('Hugo Mercier','hugo',ARRAY['conduite','logistique']),
        ('Sarah Diallo','sarah',ARRAY['enseignement','traduction']),
        ('Léa Martin','lea',ARRAY['logistique','communication']),
        ('Adam Bernard','adam',ARRAY['conduite','logistique']),
        ('Inès Moreau','ines',ARRAY['enseignement','accueil']),
        ('Yanis Petit','yanis',ARRAY['accueil','premiers secours']),
        ('Chloé Robert','chloe',ARRAY['logistique','accueil']),
        ('Malik Simon','malik',ARRAY['traduction','communication']),
        ('Julie Richard','julie',ARRAY['enseignement','communication']),
        ('Louis Thomas','louis',ARRAY['conduite','accueil']),
        ('Maya Dubois','maya',ARRAY['premiers secours','accueil']),
        ('Émile Garcia','emile',ARRAY['logistique','conduite']),
        ('Sofia Leroy','sofia',ARRAY['enseignement','traduction']),
        ('Alice Roux','alice',ARRAY['accueil','logistique'])
    ) AS v(nom,email,competences) LOOP
        -- Les adresses de demonstration utilisent un domaine reserve.
        INSERT INTO benevole(organisation_id,nom,email,actif)
        VALUES(ong,ligne.nom,ligne.email||'.demo@ong.test',ligne.email <> 'alice')
        RETURNING id INTO nouveau;
        b := array_append(b,nouveau);
        INSERT INTO competence_benevole(organisation_id,benevole_id,competence)
        SELECT ong,nouveau,unnest(ligne.competences);
        IF ligne.email <> 'alice' THEN
            -- Un creneau par jour, sans chevauchement, pour la periode de demonstration.
            FOR j IN -20..30 LOOP
                IF (ligne.email IN ('camille','nora','hugo','sarah','lea','adam','ines','yanis') OR j % 3 = 0) THEN
                    INSERT INTO disponibilite(organisation_id,benevole_id,debut,fin)
                    VALUES(ong,nouveau,(current_date+j+time '08:00') AT TIME ZONE 'Europe/Paris',
                        (current_date+j+time '19:00') AT TIME ZONE 'Europe/Paris');
                END IF;
            END LOOP;
        END IF;
    END LOOP;

    FOR ligne IN SELECT * FROM (VALUES
        (1,'logistique',2),(1,'accueil',1),(2,'logistique',3),(2,'accueil',2),(2,'conduite',1),
        (3,'logistique',2),(3,'conduite',1),(4,'logistique',2),(5,'logistique',3),(5,'accueil',2),
        (6,'conduite',2),(6,'communication',1),(7,'enseignement',3),(7,'traduction',1),
        (8,'logistique',2),(8,'accueil',2),(9,'enseignement',2),(10,'premiers secours',1),(10,'accueil',1),
        (11,'accueil',2),(12,'logistique',3)
    ) AS v(mission,competence,effectif) LOOP
        INSERT INTO besoin_mission(organisation_id,mission_id,competence,effectif_requis)
        VALUES(ong,m[ligne.mission],ligne.competence,ligne.effectif);
    END LOOP;
    FOR ligne IN SELECT * FROM (VALUES
        (1,1,'logistique'),(1,3,'logistique'),(1,2,'accueil'),
        (2,1,'logistique'),(2,2,'accueil'),(2,3,'conduite'),
        (3,5,'logistique'),(4,5,'logistique'),(4,6,'logistique'),
        (5,6,'logistique'),(5,7,'accueil'),(6,3,'conduite'),
        (7,4,'enseignement'),(7,7,'enseignement'),(8,1,'logistique'),
        (9,4,'enseignement'),(9,7,'enseignement'),(10,8,'premiers secours'),(10,2,'accueil'),
        (11,1,'accueil'),(11,8,'accueil')
    ) AS v(mission,benevole,competence) LOOP
        INSERT INTO affectation(organisation_id,mission_id,benevole_id,competence_affectee,statut)
        VALUES(ong,m[ligne.mission],b[ligne.benevole],ligne.competence,'CONFIRMEE');
    END LOOP;

    FOR ligne IN SELECT * FROM (VALUES
        ('Fondation Horizon','fondation','Fondation Horizon'),('Collectif Mosaïque','mosaique','Collectif Mosaïque'),
        ('Atelier du Canal','atelier','Atelier du Canal'),('Élodie Masson','elodie',NULL),
        ('Romain Girard','romain',NULL),('Association Passerelle','passerelle','Association Passerelle'),
        ('Sophie Henry','sophie',NULL),('Coopérative des Tilleuls','tilleuls','Coopérative des Tilleuls')
    ) AS v(nom,email,structure) LOOP
        INSERT INTO donateur(organisation_id,nom,email,organisation)
        VALUES(ong,ligne.nom,ligne.email||'.demo@ong.test',ligne.structure) RETURNING id INTO nouveau;
        d := array_append(d,nouveau);
    END LOOP;
    i := 0;
    FOR ligne IN SELECT * FROM (VALUES
        (1,1,6500,30),(1,3,2000,22),(1,4,750,14),(1,NULL,250,6),(1,8,2500,2),
        (2,2,3500,17),(2,5,600,10),(2,8,1800,5),(2,NULL,150,1),
        (3,1,7000,48),(3,6,3200,30),(3,7,500,18),(3,4,350,4),
        (4,1,5500,90),(4,6,2200,55),(4,5,400,28),(5,8,1000,1)
    ) AS v(projet,donateur,montant,jours) LOOP
        i := i+1;
        INSERT INTO don(organisation_id,projet_id,donateur_id,montant,recu_le,reference)
        VALUES(ong,p[ligne.projet],d[ligne.donateur],ligne.montant,current_date-ligne.jours,'SOL-'||lpad(i::text,3,'0'));
    END LOOP;
    FOR ligne IN SELECT * FROM (VALUES
        (1,'Achat de denrées',2700,20),(1,'Transport des colis',480,12),(1,'Emballages',320,7),(1,'Location du local',1000,3),
        (2,'Achat de couvertures',1900,13),(2,'Transport',280,8),(2,'Matériel de tri',140,2),
        (3,'Fournitures scolaires',2300,35),(3,'Supports pédagogiques',850,16),(3,'Location de salles',600,5),
        (4,'Matériel de prévention',2800,75),(4,'Location des espaces',1500,45),(4,'Supports d’information',750,21)
    ) AS v(projet,libelle,montant,jours) LOOP
        INSERT INTO depense(organisation_id,projet_id,libelle,montant,depensee_le)
        VALUES(ong,p[ligne.projet],ligne.libelle,ligne.montant,current_date-ligne.jours);
    END LOOP;
    SELECT u.id INTO auteur FROM utilisateur u JOIN utilisateur_role r
        ON r.organisation_id=u.organisation_id AND r.utilisateur_id=u.id
        WHERE u.organisation_id=ong AND r.role_code='ADMIN' ORDER BY u.id LIMIT 1;
    FOR ligne IN SELECT * FROM (VALUES
        (1,'plan-distribution.txt','Objectif : préparer les colis, organiser les tournées et accueillir les familles. Prévoir un point de coordination avant le départ.'),
        (2,'inventaire-hiver.txt','Collecte : manteaux, couvertures, écharpes. Trier les dons par catégorie et contrôler leur état.'),
        (3,'programme-ateliers.txt','Soutien scolaire : lecture, mathématiques, accompagnement individuel. Préparer les supports avant chaque atelier.'),
        (4,'bilan-prevention.txt','Bilan de la campagne : accueil, orientation et information. Les retours de terrain serviront à préparer la prochaine édition.')
    ) AS v(projet,nom,texte) LOOP
        fichier := convert_to(ligne.texte,'UTF8');
        INSERT INTO document_projet(organisation_id,projet_id,auteur_id,nom_original,chemin_stockage,type_mime,taille_octets,contenu)
        VALUES(ong,p[ligne.projet],auteur,ligne.nom,'db:demo/'||ligne.nom,'text/plain',octet_length(fichier),fichier);
    END LOOP;
    INSERT INTO jeu_demo_installe(organisation_id) VALUES(ong);
END $$;
