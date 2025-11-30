-- Migration : Création de la table aides_mobilite pour les dispositifs d'aide à la mobilité

CREATE TABLE IF NOT EXISTS aides_mobilite (
    id BIGSERIAL PRIMARY KEY,
    nom VARCHAR(255) NOT NULL,
    description TEXT,
    url VARCHAR(500),
    type VARCHAR(100) NOT NULL, -- Ex: "Pass Mobilité", "Aide Apprenti", "Dispositif Régional"
    region VARCHAR(100), -- Ex: "Normandie", "Basse-Normandie", "Haute-Normandie"
    actif BOOLEAN DEFAULT TRUE,
    ordre_affichage INTEGER DEFAULT 0 -- Pour ordonner l'affichage
);

-- Index pour améliorer les recherches
CREATE INDEX IF NOT EXISTS idx_aides_mobilite_region ON aides_mobilite(region);
CREATE INDEX IF NOT EXISTS idx_aides_mobilite_type ON aides_mobilite(type);
CREATE INDEX IF NOT EXISTS idx_aides_mobilite_actif ON aides_mobilite(actif);

-- Données initiales pour la Normandie
INSERT INTO aides_mobilite (nom, description, url, type, region, actif, ordre_affichage) VALUES
('Pass Mobilité - Région Normandie', 
 'Dispositif d''aide à la mobilité pour les jeunes et demandeurs d''emploi en Normandie. Aide financière pour les déplacements liés à la formation professionnelle.',
 'https://www.normandie.fr/pass-mobilite',
 'Pass Mobilité',
 'Normandie',
 TRUE,
 1),
('Aide à la mobilité des apprentis',
 'Dispositif spécifique pour les apprentis en Normandie. Prise en charge partielle des frais de transport pour se rendre en centre de formation.',
 'https://www.normandie.fr/aide-mobilite-apprentis',
 'Aide Apprenti',
 'Normandie',
 TRUE,
 2),
('Forfait Mobilité Jeunes',
 'Aide régionale pour les jeunes de 16 à 25 ans en formation professionnelle. Réduction sur les abonnements de transport.',
 'https://www.normandie.fr/forfait-mobilite-jeunes',
 'Dispositif Régional',
 'Normandie',
 TRUE,
 3),
('Aide au Permis de Conduire',
 'Dispositif d''aide financière pour passer le permis de conduire, condition d''accès à certaines formations en zone rurale.',
 'https://www.normandie.fr/aide-permis-conduire',
 'Dispositif Régional',
 'Normandie',
 TRUE,
 4),
('Chèque Mobilité',
 'Chèque mobilité pour les demandeurs d''emploi en formation. Utilisable pour les transports en commun ou covoiturage.',
 'https://www.normandie.fr/cheque-mobilite',
 'Dispositif Régional',
 'Normandie',
 TRUE,
 5)
ON CONFLICT DO NOTHING;

