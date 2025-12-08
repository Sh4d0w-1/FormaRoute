-- Migration : Import des données réelles - Aides à la mobilité
-- 5 aides à la mobilité
--
-- Cette migration peut s'exécuter indépendamment de V2 et V3
-- car aides_mobilite n'a pas de dépendances

-- Nettoyer les données existantes (si présentes)
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'aides_mobilite') THEN
        DELETE FROM aides_mobilite;
    END IF;
END $$;

-- Réinitialiser la séquence
-- Utilisation de setval au lieu de ALTER SEQUENCE pour éviter les problèmes de permissions
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'aides_mobilite_id_seq') THEN
        PERFORM setval('aides_mobilite_id_seq', 1, false);
    END IF;
END $$;

-- Table: aides_mobilite
-- 5 enregistrements

INSERT INTO aides_mobilite (id, nom, description, url, type, region, actif, ordre_affichage) VALUES
(1, 'Pass Mobilité - Région Normandie', 'Dispositif d''aide à la mobilité pour les jeunes et demandeurs d''emploi en Normandie. Aide financière pour les déplacements liés à la formation professionnelle.', 'https://www.normandie.fr/pass-mobilite', 'Pass Mobilité', 'Normandie', TRUE, 1),
(2, 'Aide à la mobilité des apprentis', 'Dispositif spécifique pour les apprentis en Normandie. Prise en charge partielle des frais de transport pour se rendre en centre de formation.', 'https://www.normandie.fr/aide-mobilite-apprentis', 'Aide Apprenti', 'Normandie', TRUE, 2),
(3, 'Forfait Mobilité Jeunes', 'Aide régionale pour les jeunes de 16 à 25 ans en formation professionnelle. Réduction sur les abonnements de transport.', 'https://www.normandie.fr/forfait-mobilite-jeunes', 'Dispositif Régional', 'Normandie', TRUE, 3),
(4, 'Aide au Permis de Conduire', 'Dispositif d''aide financière pour passer le permis de conduire, condition d''accès à certaines formations en zone rurale.', 'https://www.normandie.fr/aide-permis-conduire', 'Dispositif Régional', 'Normandie', TRUE, 4),
(5, 'Chèque Mobilité', 'Chèque mobilité pour les demandeurs d''emploi en formation. Utilisable pour les transports en commun ou covoiturage.', 'https://www.normandie.fr/cheque-mobilite', 'Dispositif Régional', 'Normandie', TRUE, 5);
