-- =====================================================================
-- R5.05 TP3 - Remise à zéro + jeu de données (équipes, comptes, joueurs, matchs...)
-- Prérequis : l'application a démarré au moins une fois avec le code du TP3.
-- Exécution (évite le problème d'accents de PowerShell) :
--   mysql --default-character-set=utf8mb4 -u entraineur -p gestion_equipe_sport
--   mysql> source reset_et_jeu_de_donnees_TP3.sql
-- Comptes créés (mot de passe de développement : motdepasse123) :
--   coach_tfc   (ENTRAINEUR, équipe 1 "Toulouse FC")
--   coach_lens  (ENTRAINEUR, équipe 2 "RC Lens")
--   joueur_demo (JOUEUR, sans équipe)
-- Effectifs : données de test réalistes, pas une source officielle.
-- =====================================================================
SET NAMES utf8mb4;
USE gestion_equipe_sport;
SET SQL_SAFE_UPDATES = 0;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE commentaires;
TRUNCATE TABLE selections;
TRUNCATE TABLE matchs;
TRUNCATE TABLE joueur;
TRUNCATE TABLE utilisateurs;
TRUNCATE TABLE equipes;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO equipes (id, nom) VALUES (1, 'Toulouse FC'), (2, 'RC Lens');

-- Mots de passe stockés hachés (BCrypt)
INSERT INTO utilisateurs (username, mot_de_passe, role, equipe_id) VALUES
('coach_tfc',   '$2b$10$rtTU.0.cLA6MlJZQmKTkw.javpHewxEpBdTyg1wdezcZElBv0e7pO', 'ENTRAINEUR', 1),
('coach_lens',  '$2b$10$rtTU.0.cLA6MlJZQmKTkw.javpHewxEpBdTyg1wdezcZElBv0e7pO', 'ENTRAINEUR', 2),
('joueur_demo', '$2b$10$rtTU.0.cLA6MlJZQmKTkw.javpHewxEpBdTyg1wdezcZElBv0e7pO', 'JOUEUR', NULL);

-- Joueurs 1 à 19 : équipe 1 (le 19 n'est sélectionné nulle part) ; 20 à 24 : équipe 2
INSERT INTO joueur (id, nom, prenom, poste, numero, actif, equipe_id) VALUES
( 1, 'Kalinic', 'Lovre', 'Gardien', 1, true, 1),
( 2, 'Restes', 'Guillaume', 'Gardien', 16, true, 1),
( 3, 'Moreira', 'Steven', 'Défenseur', 3, true, 1),
( 4, 'Gabrielsen', 'Ruben', 'Défenseur', 4, true, 1),
( 5, 'Zandén', 'Oliver', 'Défenseur', 5, true, 1),
( 6, 'Suazo', 'Gabriel', 'Défenseur', 6, true, 1),
( 7, 'Nicolaisen', 'Rasmus', 'Défenseur', 2, true, 1),
( 8, 'McKenzie', 'Mark', 'Défenseur', 24, true, 1),
( 9, 'Costa', 'Logan', 'Défenseur', 25, true, 1),
(10, 'Vainqueur', 'William', 'Milieu', 8, true, 1),
(11, 'Sidibé', 'Kalidou', 'Milieu', 15, true, 1),
(12, 'Sierro', 'Vincent', 'Milieu', 10, true, 1),
(13, 'Gelabert', 'César', 'Milieu', 20, true, 1),
(14, 'Cásseres', 'Cristian', 'Milieu', 14, true, 1),
(15, 'Aboukhlal', 'Zakaria', 'Attaquant', 9, true, 1),
(16, 'Dallinga', 'Thijs', 'Attaquant', 19, true, 1),
(17, 'Hamulic', 'Saïd', 'Attaquant', 27, true, 1),
(18, 'Koulouris', 'Efthymios', 'Attaquant', 29, true, 1),
(19, 'Dønnum', 'Aron', 'Attaquant', 11, true, 1),
(20, 'Gradit', 'Jonathan', 'Défenseur', 24, true, 2),
(21, 'Aguilar', 'Ruben', 'Défenseur', 2, true, 2),
(22, 'Thomasson', 'Adrien', 'Milieu', 28, true, 2),
(23, 'Sotoca', 'Florian', 'Attaquant', 7, true, 2),
(24, 'Saïd', 'Wesley', 'Attaquant', 22, true, 2);

-- Équipe 1 : matchs 1-9 joués avec résultat, 10-11 joués sans résultat, 12 à venir (feuille complète),
--            13 à venir (partielle), 14 à venir (vide). Équipe 2 : matchs 15-16 joués, 17 à venir.
INSERT INTO matchs (id, date_match, adversaire, lieu, score_equipe, score_adversaire, equipe_id) VALUES
( 1, DATE_SUB(NOW(), INTERVAL 63 DAY), 'Olympique de Marseille', 'Extérieur', 1, 2, 1),
( 2, DATE_SUB(NOW(), INTERVAL 56 DAY), 'RC Lens', 'Domicile', 2, 0, 1),
( 3, DATE_SUB(NOW(), INTERVAL 49 DAY), 'Stade Rennais', 'Extérieur', 1, 1, 1),
( 4, DATE_SUB(NOW(), INTERVAL 42 DAY), 'Olympique Lyonnais', 'Domicile', 3, 1, 1),
( 5, DATE_SUB(NOW(), INTERVAL 35 DAY), 'AS Monaco', 'Extérieur', 0, 0, 1),
( 6, DATE_SUB(NOW(), INTERVAL 28 DAY), 'LOSC Lille', 'Domicile', 0, 2, 1),
( 7, DATE_SUB(NOW(), INTERVAL 21 DAY), 'FC Nantes', 'Extérieur', 2, 1, 1),
( 8, DATE_SUB(NOW(), INTERVAL 14 DAY), 'OGC Nice', 'Domicile', 1, 0, 1),
( 9, DATE_SUB(NOW(), INTERVAL 7 DAY), 'RC Strasbourg', 'Extérieur', 2, 2, 1),
(10, DATE_SUB(NOW(), INTERVAL 4 DAY), 'Stade Brestois', 'Domicile', NULL, NULL, 1),
(11, DATE_SUB(NOW(), INTERVAL 1 DAY), 'Le Havre AC', 'Extérieur', NULL, NULL, 1),
(12, DATE_ADD(NOW(), INTERVAL 7 DAY), 'Paris Saint-Germain', 'Domicile', NULL, NULL, 1),
(13, DATE_ADD(NOW(), INTERVAL 14 DAY), 'AJ Auxerre', 'Extérieur', NULL, NULL, 1),
(14, DATE_ADD(NOW(), INTERVAL 21 DAY), 'FC Metz', 'Domicile', NULL, NULL, 1),
(15, DATE_SUB(NOW(), INTERVAL 10 DAY), 'LOSC Lille', 'Domicile', 2, 1, 2),
(16, DATE_SUB(NOW(), INTERVAL 3 DAY), 'OGC Nice', 'Extérieur', 0, 1, 2),
(17, DATE_ADD(NOW(), INTERVAL 9 DAY), 'Toulouse FC', 'Extérieur', NULL, NULL, 2);

-- Équipe 1, matchs joués : titulaires 1,3,4,5,6,10,11,12,13,15,16 ; remplaçants 2,7,8,9,14,17,18
INSERT INTO selections (match_id, joueur_id, poste, titulaire, note)
SELECT m.id, j.id, j.poste, j.id IN (1,3,4,5,6,10,11,12,13,15,16), 6
FROM matchs m JOIN joueur j ON j.id BETWEEN 1 AND 18
WHERE m.id <= 11;
UPDATE selections SET note = 5 + ((joueur_id + match_id) % 4) WHERE match_id <= 9;
UPDATE selections SET note = NULL WHERE match_id >= 10;
DELETE FROM selections WHERE match_id = 5 AND joueur_id = 13;
DELETE FROM selections WHERE match_id IN (10, 11) AND joueur_id = 10;
DELETE FROM selections WHERE match_id < 6 AND joueur_id = 14;
UPDATE selections SET titulaire = (joueur_id = 17) WHERE match_id BETWEEN 6 AND 9 AND joueur_id IN (16, 17);
UPDATE selections SET titulaire = (joueur_id = 2) WHERE match_id BETWEEN 7 AND 11 AND joueur_id IN (1, 2);

-- Match 12 : 11 titulaires + 7 remplaçants (quotas atteints)
INSERT INTO selections (match_id, joueur_id, poste, titulaire, note)
SELECT 12, id, poste, id IN (1,3,4,5,6,10,11,12,13,15,16), NULL FROM joueur WHERE id BETWEEN 1 AND 18;
-- Match 13 : feuille partielle
INSERT INTO selections (match_id, joueur_id, poste, titulaire, note)
SELECT 13, id, poste, id IN (1,3,4,5,6), NULL FROM joueur WHERE id IN (1,2,3,4,5,6,7);

-- Équipe 2
INSERT INTO selections (match_id, joueur_id, poste, titulaire, note)
SELECT m.id, j.id, j.poste, true, 7 FROM matchs m JOIN joueur j ON j.id BETWEEN 20 AND 24 WHERE m.id IN (15, 16);
INSERT INTO selections (match_id, joueur_id, poste, titulaire, note)
SELECT 17, id, poste, true, NULL FROM joueur WHERE id IN (20, 21);

INSERT INTO commentaires (joueur_id, texte, date_commentaire) VALUES
( 1, 'Bonne maîtrise de la surface, à continuer.', DATE_SUB(NOW(), INTERVAL 50 DAY)),
( 1, 'Doit améliorer la relance au pied.', DATE_SUB(NOW(), INTERVAL 30 DAY)),
( 1, 'Très solide sur les dernières rencontres.', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(13, 'Bonne vision du jeu.', DATE_SUB(NOW(), INTERVAL 20 DAY)),
(20, 'Bon placement défensif.', DATE_SUB(NOW(), INTERVAL 8 DAY));

SET SQL_SAFE_UPDATES = 1;

-- Contrôle attendu : 2 équipes, 3 comptes, 24 joueurs, 17 matchs
SELECT (SELECT COUNT(*) FROM equipes) AS equipes, (SELECT COUNT(*) FROM utilisateurs) AS comptes,
       (SELECT COUNT(*) FROM joueur) AS joueurs, (SELECT COUNT(*) FROM matchs) AS matchs;
