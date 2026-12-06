ALTER TABLE utilisateur ADD COLUMN revision_auth INTEGER NOT NULL DEFAULT 0;
CREATE UNIQUE INDEX idx_utilisateur_email_normalise ON utilisateur (organisation_id, lower(email));
