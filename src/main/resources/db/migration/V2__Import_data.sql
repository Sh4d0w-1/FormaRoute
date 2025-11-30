-- Migration : Import des données de test pour FormaRoute (exemples en Normandie)

-- Réinitialiser les séquences pour éviter les conflits
ALTER SEQUENCE centres_formation_id_seq RESTART WITH 1;
ALTER SEQUENCE formations_id_seq RESTART WITH 1;

-- Centres de formation
INSERT INTO centres_formation (nom, ville, latitude, longitude, adresse, telephone, email) VALUES
('CFA de Flers', 'Flers', 48.7478, -0.5698, 'Rue de la Gare, 61100 Flers', '02 33 64 43 21', 'contact@cfa-flers.fr'),
('CFA d''Argentan', 'Argentan', 48.7408, -0.0202, 'Boulevard de la République, 61200 Argentan', '02 33 36 01 02', 'contact@cfa-argentan.fr'),
('Centre de Formation de Caen', 'Caen', 49.1828, -0.3707, 'Avenue de la Côte de Nacre, 14000 Caen', '02 31 46 81 00', 'contact@cf-caen.fr'),
('CFA d''Alençon', 'Alençon', 48.4296, 0.0931, 'Route de Mamers, 61000 Alençon', '02 33 26 11 00', 'contact@cfa-alencon.fr'),
('Lycée Professionnel de Vire', 'Vire', 48.8375, -0.8884, 'Rue des Champs, 14500 Vire', '02 31 68 12 34', 'contact@lp-vire.fr')
ON CONFLICT DO NOTHING;

-- Formations (les centre_id correspondent aux IDs insérés ci-dessus)
INSERT INTO formations (intitule, domaine, niveau, centre_id, modalite, pourcentage_distanciel, description, duree) VALUES
('CAP Cuisine', 'Restaurant - Hôtellerie', 'CAP', 1, 'Présentiel', 0, 'Formation en cuisine traditionnelle', '2 ans'),
('CAP Cuisine', 'Restaurant - Hôtellerie', 'CAP', 2, 'Présentiel', 0, 'Formation en cuisine traditionnelle', '2 ans'),
('CAP Cuisine', 'Restaurant - Hôtellerie', 'CAP', 3, 'Hybride', 70, 'Formation en cuisine avec 70% de cours à distance', '2 ans'),
('Titre Pro Cuisine', 'Restaurant - Hôtellerie', 'Titre Pro', 4, 'Présentiel', 0, 'Formation professionnelle équivalente CAP', '18 mois'),
('Bac Pro Boulangerie-Pâtisserie', 'Restaurant - Hôtellerie', 'Bac Pro', 1, 'Présentiel', 0, 'Formation complète en boulangerie et pâtisserie', '3 ans'),
('CAP Mécanique Auto', 'Mécanique', 'CAP', 2, 'Présentiel', 0, 'Formation en mécanique automobile', '2 ans'),
('CAP Électricien', 'Électricité', 'CAP', 3, 'Hybride', 40, 'Formation électricien avec 40% de distanciel', '2 ans'),
('CAP Coiffure', 'Coiffure - Esthétique', 'CAP', 5, 'Présentiel', 0, 'Formation en coiffure', '2 ans'),
('Titre Pro Développeur Web', 'Informatique', 'Titre Pro', 3, 'Hybride', 80, 'Formation développeur web avec 80% de distanciel', '12 mois'),
('CAP Maçonnerie', 'Bâtiment', 'CAP', 4, 'Présentiel', 0, 'Formation en maçonnerie', '2 ans')
ON CONFLICT DO NOTHING;

