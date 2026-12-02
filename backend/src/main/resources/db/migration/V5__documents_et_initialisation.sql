-- Les fichiers du MVP sont conserves avec leurs metadonnees dans PostgreSQL.
ALTER TABLE document_projet ADD COLUMN contenu BYTEA;
ALTER TABLE document_projet ADD CONSTRAINT document_taille_contenu
    CHECK (contenu IS NULL OR (octet_length(contenu) = taille_octets AND taille_octets <= 8388608));

CREATE TABLE jeu_demo_installe (
    organisation_id BIGINT PRIMARY KEY REFERENCES organisation(id),
    installe_le TIMESTAMPTZ NOT NULL DEFAULT now(),
    comptes_installes BOOLEAN NOT NULL DEFAULT FALSE
);
