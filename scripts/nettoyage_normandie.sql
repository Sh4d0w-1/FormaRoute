-- Nettoyage des données pour ne garder que la Normandie.
-- Usage :
--   psql -h <host> -p <port> -U <user> -d formaroute -f scripts/nettoyage_normandie.sql
-- Hypothèse : l'adresse contient un code postal à 5 chiffres (ex : "..., 14000 Caen").

-- Déterminer les centres dont le code postal n'est pas en Normandie (14, 27, 50, 61, 76)
WITH centre_cp AS (
    SELECT
        id,
        ville,
        adresse,
        (regexp_match(adresse, '([0-9]{5})'))[1] AS cp
    FROM centres_formation
),
a_supprimer AS (
    SELECT id
    FROM centre_cp
    WHERE cp IS NULL
       OR substring(cp, 1, 2) NOT IN ('14','27','50','61','76')
)
-- 1) Supprimer les formations rattachées à des centres hors Normandie
DELETE FROM formations f
USING a_supprimer a
WHERE f.centre_id = a.id;

-- 2) Supprimer les centres hors Normandie
DELETE FROM centres_formation c
USING a_supprimer a
WHERE c.id = a.id;

-- 3) Statistiques rapides après nettoyage
SELECT COUNT(*) AS centres_restants FROM centres_formation;
SELECT COUNT(*) AS formations_restantes FROM formations;
SELECT ville, COUNT(*) AS nb
FROM centres_formation
GROUP BY ville
ORDER BY nb DESC, ville
LIMIT 20;

