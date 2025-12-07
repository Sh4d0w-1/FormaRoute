-- V1__Initial_schema.sql
-- Migration initiale : Création des tables pour FormaRoute

-- =========================
-- Table centres_formation
-- =========================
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

-- =========================
-- Table formations
-- =========================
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
    CONSTRAINT fk_formations_centre
        FOREIGN KEY (centre_id)
        REFERENCES centres_formation(id)
        ON DELETE CASCADE
);

-- =========================
-- Table aides_mobilite
-- =========================
CREATE TABLE IF NOT EXISTS aides_mobilite (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    description TEXT,
    url VARCHAR(500),
    type VARCHAR(100) NOT NULL,     -- "Pass Mobilité", "Aide Apprenti", etc.
    region VARCHAR(100),
    actif BOOLEAN DEFAULT TRUE,
    ordre_affichage INTEGER DEFAULT 0
);

-- =========================
-- Index pour les perfs
-- =========================

-- centres_formation
CREATE INDEX IF NOT EXISTS idx_centres_ville
    ON centres_formation(ville);

-- formations
CREATE INDEX IF NOT EXISTS idx_formations_domaine
    ON formations(domaine);
CREATE INDEX IF NOT EXISTS idx_formations_niveau
    ON formations(niveau);
CREATE INDEX IF NOT EXISTS idx_formations_centre
    ON formations(centre_id);
CREATE INDEX IF NOT EXISTS idx_formations_modalite
    ON formations(modalite);

-- aides_mobilite
CREATE INDEX IF NOT EXISTS idx_aides_mobilite_region
    ON aides_mobilite(region);
CREATE INDEX IF NOT EXISTS idx_aides_mobilite_type
    ON aides_mobilite(type);
