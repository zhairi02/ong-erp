-- Une competence est precisee lors de l'affectation pour compter les places restantes.
ALTER TABLE affectation ADD COLUMN competence_affectee VARCHAR(120);

-- Un email ne doit pas etre utilise par deux benevoles de la meme ONG.
CREATE UNIQUE INDEX uq_benevole_email_organisation
    ON benevole (organisation_id, LOWER(email))
    WHERE email IS NOT NULL;
