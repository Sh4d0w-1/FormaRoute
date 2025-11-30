-- Migration initiale : Création des tables pour FormaRoute

-- Table centres_formation
CREATE TABLE IF NOT EXISTS centres_formation (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    ville VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    adresse VARCHAR(500),
    telephone VARCHAR(50),
    email VARCHAR(255)
);

-- Table formations
CREATE TABLE IF NOT EXISTS formations (
    id BIGSERIAL PRIMARY KEY,
    intitule VARCHAR(255) NOT NULL,
    domaine VARCHAR(255) NOT NULL,
    niveau VARCHAR(100) NOT NULL,
    centre_id BIGINT NOT NULL,
    modalite VARCHAR(50) NOT NULL,
    pourcentage_distanciel INTEGER,
    description TEXT,
    duree VARCHAR(100),
    CONSTRAINT fk_centre FOREIGN KEY (centre_id) REFERENCES centres_formation(id) ON DELETE CASCADE
);

-- Index pour améliorer les performances des requêtes
CREATE INDEX IF NOT EXISTS idx_formations_domaine ON formations(domaine);
CREATE INDEX IF NOT EXISTS idx_formations_niveau ON formations(niveau);
CREATE INDEX IF NOT EXISTS idx_formations_centre ON formations(centre_id);
CREATE INDEX IF NOT EXISTS idx_formations_modalite ON formations(modalite);
CREATE INDEX IF NOT EXISTS idx_centres_ville ON centres_formation(ville);

-- Index pour la recherche textuelle (si PostgreSQL avec pg_trgm)
-- CREATE EXTENSION IF NOT EXISTS pg_trgm;
-- CREATE INDEX IF NOT EXISTS idx_formations_intitule_trgm ON formations USING gin(intitule gin_trgm_ops);

