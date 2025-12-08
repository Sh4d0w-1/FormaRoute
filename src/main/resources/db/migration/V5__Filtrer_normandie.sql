-- Nettoyage post-import : ne garder que la Normandie (départements 14, 27, 50, 61, 76)
-- Cette migration supprime les centres et formations hors Normandie sans toucher aux aides.

-- 1) Supprimer les formations rattachées à des centres hors Normandie
DELETE FROM formations f
WHERE f.centre_id IN (
    SELECT c.id
    FROM centres_formation c
    WHERE (regexp_match(c.adresse, '([0-9]{5})'))[1] IS NULL
       OR substring((regexp_match(c.adresse, '([0-9]{5})'))[1], 1, 2) NOT IN ('14','27','50','61','76')
);

-- 2) Supprimer les centres hors Normandie
DELETE FROM centres_formation c
WHERE (regexp_match(c.adresse, '([0-9]{5})'))[1] IS NULL
   OR substring((regexp_match(c.adresse, '([0-9]{5})'))[1], 1, 2) NOT IN ('14','27','50','61','76');

-- 3) Stats de contrôle (affichées dans les logs Flyway)
SELECT COUNT(*) AS centres_restants FROM centres_formation;
SELECT COUNT(*) AS formations_restantes FROM formations;

