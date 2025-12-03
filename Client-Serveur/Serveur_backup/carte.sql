-- ShibaInu
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (1, 'ShibaInu', 60, 'C''est un renard mais il s''identifie en chien.', 40, 'commune', 1) ON CONFLICT (id_carte) DO NOTHING;

-- En tête de grenouille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (2, 'En tête de grenouille', 50, 'Toujours prêt pour être en tête de gondole pour le combat.', 60, 'commune', 2) ON CONFLICT (id_carte) DO NOTHING;

-- Fire in the hole
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (3, 'Fire in the hole', 40, 'Sa seule capacité, c''est de crier tout le temps.', 70, 'commune', 3) ON CONFLICT (id_carte) DO NOTHING;

-- La Contrefaçon
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (4, 'La Contrefaçon', 30, 'Il s''est pris pour chat pouce mais il est pas très beau faut l''avouer.', 70, 'commune', 4) ON CONFLICT (id_carte) DO NOTHING;

-- L'aventurier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (5, 'L''aventurier', 50, 'Il n''est pas encore un guerrier puissant mais il est prêt a relever tout les défis pour devenir meilleur', 70, 'commune', 5) ON CONFLICT (id_carte) DO NOTHING;

-- La banane du crous
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (6, 'La banane du crous', -10, 'Cette banane est tellement grosse qu''elle soigne l''adversaire, il n''y a plus d''efforts là...', 600, 'commune', 6) ON CONFLICT (id_carte) DO NOTHING;

-- Balerina Capuccina
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (7, 'Balerina Capuccina', 20, 'Attention a ne pas vous faire charmer comme Assassino capuccino.', 30, 'commune', 7) ON CONFLICT (id_carte) DO NOTHING;

-- Le désespéré
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (8, 'Le désespéré', 10, 'Il n''a plus envie de se battre, soyez sans pitié avec ce bro.', 10, 'commune', 8) ON CONFLICT (id_carte) DO NOTHING;

-- Chauve-souris
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (9, 'Chauve-souris', 80, 'Un jour peut-être cette chauve-souris deviendra le maître.', 60, 'commune', 9) ON CONFLICT (id_carte) DO NOTHING;

-- La tête de neuille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (10, 'La tête de neuille', 100, 'C''est plus la tête de mort la c''est plus la tête de neuille...', 50, 'commune', 10) ON CONFLICT (id_carte) DO NOTHING;

-- Le Malicieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (11, 'Le Malicieux', 60, 'Qu''est ce qu''il ce cache derrière son sourire ?', 50, 'commune', 11) ON CONFLICT (id_carte) DO NOTHING;

-- Amogus
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (12, 'Amogus', 60, 'Malgré son apparence coquine, faites attention, c''est peut être un imposteur...', 40, 'commune', 12) ON CONFLICT (id_carte) DO NOTHING;

-- L'archer nul
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (13, 'L''archer nul', 10, 'On sait pas trop ce qu''il fait la, il avait envie de se battre peut-être...', 60, 'commune', 13) ON CONFLICT (id_carte) DO NOTHING;

-- Octopieuvre
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (14, 'Octopieuvre', 80, 'Attention a ses tentacules qui se divisent après sa mort.', 110, 'rare', 14) ON CONFLICT (id_carte) DO NOTHING;

-- Pierrot l'embrouille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (15, 'Pierrot l''embrouille', 100, 'Pierre qui roule avale toute la mousse', 80, 'rare', 15) ON CONFLICT (id_carte) DO NOTHING;

-- Le chevalier des grieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (16, 'Le chevalier des grieux', 50, 'Un chevalier banal mais toujours fidèle.', 120, 'rare', 16) ON CONFLICT (id_carte) DO NOTHING;

-- Le gros pigeon
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (17, 'Le gros pigeon', 30, 'Aucune motivation ni discipline. Il aime juste manger a la cantine.', 150, 'rare', 17) ON CONFLICT (id_carte) DO NOTHING;

-- Archère moyenne
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (18, 'Archère moyenne', 70, 'Disons qu''elle fait le job...', 130, 'rare', 18) ON CONFLICT (id_carte) DO NOTHING;

-- Chat d'entreprise
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (19, 'Chat d''entreprise', 70, 'Chat de confiance, chat en costar, chat sérieux.', 130, 'rare', 19) ON CONFLICT (id_carte) DO NOTHING;

-- Chat'kbar
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (20, 'Chat''kbar', 100, 'Il sera choqué de tous vos mouvements même si vous ne faites rien.', 50, 'rare', 20) ON CONFLICT (id_carte) DO NOTHING;

-- Chat j'ai pété
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (21, 'Chat j''ai pété', 150, 'Le chat le plus intelligent de tous. Il sait tout sur tout.', 50, 'rare', 21) ON CONFLICT (id_carte) DO NOTHING;

-- Brr Brr Patapim
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (22, 'Brr Brr Patapim', 100, 'Il saute sur votre carte a pieds joints et vous écrase avec son nez', 120, 'rare', 22) ON CONFLICT (id_carte) DO NOTHING;

-- Juste Bob
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (23, 'Juste Bob', 80, 'Il est sorti de l''eau trop longtemps..', 80, 'rare', 23) ON CONFLICT (id_carte) DO NOTHING;

-- Assasino Capuccino
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (24, 'Assasino Capuccino', 120, 'Il sera prêt à tout pour protéger Balerina Capuccina.', 80, 'rare', 24) ON CONFLICT (id_carte) DO NOTHING;

-- La madelaine de prout
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (25, 'La madelaine de prout', 190, 'Faites attention a ne surtout pas la sentir, la moisissure a pris le dessus.', 90, 'épique', 25) ON CONFLICT (id_carte) DO NOTHING;

-- Bombardino Crocodilo
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (26, 'Bombardino Crocodilo', 170, 'Sa rivalité avec Tralalero Tralala le rend plus fort chaque jours, ses explosifs sont devenus destructeur', 360, 'épique', 26) ON CONFLICT (id_carte) DO NOTHING;

-- Chat pouce
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (27, 'Chat pouce', 125, 'Tout le monde l''aime, il aime tout le monde.', 300, 'épique', 27) ON CONFLICT (id_carte) DO NOTHING;

-- La pomme
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (28, 'La pomme', 180, 'Ne vous laisser pas déstabiliser par son regard, il a plus d''un tour dans sa poche.', 200, 'épique', 28) ON CONFLICT (id_carte) DO NOTHING;

-- Cube
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (29, 'Cube', 100, 'Il ne ressent aucune émotion, dans un combat, il n''a jamais rien a perdre.', 400, 'épique', 29) ON CONFLICT (id_carte) DO NOTHING;

-- Tung tung tung sahur
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (30, 'Tung tung tung sahur', 140, 'Malgré le fait qu''il ait perdu sa batte, sa maitrise des arts martiaux reste époustouflante.', 280, 'épique', 30) ON CONFLICT (id_carte) DO NOTHING;

-- Archère des cieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (31, 'Archère des cieux', 150, 'Ses flèches atteignent toujours leur cibles mais au corp a corp, elle a du mal...', 200, 'épique', 31) ON CONFLICT (id_carte) DO NOTHING;

-- Roi chauve-souris
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (32, 'Roi chauve-souris', 200, 'Il tire un laser avec son oeil qui peut vous tuer très rapidement. Si vous ne voulez pas mourir vous avez interêt a esquiver...', 300, 'épique', 32) ON CONFLICT (id_carte) DO NOTHING;

-- Le chat myope
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (33, 'Le chat myope', 80, 'Si vous lui prenez ses lunettes, vous gagnez le combat...', 450, 'épique', 33) ON CONFLICT (id_carte) DO NOTHING;

-- Alexandre la menace
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (34, 'Alexandre la menace', 300, 'Il vous écrasera avec ses muscles, mais son addiction a la cigarette a malheureusement détruit son endurance... Il ne peut attaquer que 1 fois sur deux.', 200, 'mythique', 34) ON CONFLICT (id_carte) DO NOTHING;

-- Gigachad
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (35, 'Gigachad', 180, 'Ses cents abdos durs comme du béton vous intimideront et vous fera perdre tous vos moyens...', 450, 'mythique', 35) ON CONFLICT (id_carte) DO NOTHING;

-- Tralalero Tralala
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (36, 'Tralalero Tralala', 140, 'Il a les dents acérées et les pieds bien sapés.', 350, 'mythique', 36) ON CONFLICT (id_carte) DO NOTHING;

-- Mario pied
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (37, 'Mario pied', 120, 'Le personnage principal des pieds, un bon coup dans les bijoux de famille et c''est réglé.', 250, 'mythique', 37) ON CONFLICT (id_carte) DO NOTHING;

-- Luigi pied
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (38, 'Luigi pied', 121, 'Il fallait bien qu''il soit meilleur que son frère...', 251, 'mythique', 38) ON CONFLICT (id_carte) DO NOTHING;

-- The paperclip
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (39, 'The paperclip', 600, 'Faites attention a votre carte, s''il s''enerve, il peut raser l''univers.', 1, 'mythique', 39) ON CONFLICT (id_carte) DO NOTHING;

-- Gros tonerre
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (40, 'Gros tonerre', 100, 'Petit tonerre a touché a la créatine de Alexandre, il est devenu gros tonerre.', 500, 'mythique', 40) ON CONFLICT (id_carte) DO NOTHING;

-- Le mythique miteux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (41, 'Le mythique miteux', 150, 'Faites attention a ne surtout pas le toucher, il est encore plus dégeu que ce que vous pensez.', 150, 'mythique', 41) ON CONFLICT (id_carte) DO NOTHING;

-- Damien Le Daingue
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (42, 'Damien Le Daingue', 180, 'Sa défence exceptionnelle est le fruit de son entrainement acharné, il faudra tout donner pour épuiser son endurance.', 550, 'créateur', 42) ON CONFLICT (id_carte) DO NOTHING;

-- Aurèle le chevalier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (43, 'Aurèle le chevalier', 200, 'Sa coupe de cheveux brillante fend l''air pour lui donner une rapidité digne de ce nom. Vous ne le verrez pas arriver.', 400, 'créateur', 43) ON CONFLICT (id_carte) DO NOTHING;

-- Keanu le voyou
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (44, 'Keanu le voyou', 50, 'Tellement de muscles qu''il n''arrive plus a se déplacer...', 700, 'créateur', 44) ON CONFLICT (id_carte) DO NOTHING;

-- Nathanlebgdelastreet
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (45, 'Nathanlebgdelastreet', 220, 'Ce mec est tellement beau que vous vous demandez s''il ne fait pas un défilé au lieu d''un combat.', 450, 'créateur', 45) ON CONFLICT (id_carte) DO NOTHING;

-- Iaria l'empereur
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (46, 'Iaria l''empereur', 200, 'Le meilleur prof de tous les temps, la seule personne avec qui votre cerveau utilisera 100% de ses capacités.', 500, 'créateur', 46) ON CONFLICT (id_carte) DO NOTHING;

-- Kara la sorcière
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (47, 'Kara la sorcière', 240, 'Ses pouvoirs sont sans limites. Elle peut vous téléporter dans une autre dimension. Elle adore les pommes', 300, 'créateur', 47) ON CONFLICT (id_carte) DO NOTHING;

-- Antonio
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (48, 'Antonio', 220, 'Vous ne savez pas ce qu''il cache derrière sa chemise... Son regard perçant peut transpercer n''importe quel matière.', 480, 'créateur', 48) ON CONFLICT (id_carte) DO NOTHING;

-- La k-carte
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (49, 'La k-carte', 200, 'Vous serez le meilleur joueur du jeu avec la meilleure carte du jeu.', 600, 'légendaire', 49) ON CONFLICT (id_carte) DO NOTHING;

-- Le kk-venturier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (50, 'Le kk-venturier', 250, 'Tout droit sorti de la kk-venture, il est près a tout pour faire exploser votre carte avec son gros bazooka.', 550, 'légendaire', 50) ON CONFLICT (id_carte) DO NOTHING;
