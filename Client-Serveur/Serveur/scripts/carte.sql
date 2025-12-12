-- ShibaInu
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (1, 'ShibaInu', 60, 'C''est un renard mais il s''identifie en chien.', 40, 'COMMUNE', 1) ON CONFLICT (id_carte) DO NOTHING;

-- En tête de grenouille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (2, 'En tête de grenouille', 50, 'Toujours prêt pour être en tête de gondole pour le combat.', 60, 'COMMUNE', 2) ON CONFLICT (id_carte) DO NOTHING;

-- Fire in the hole
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (3, 'Fire in the hole', 40, 'Sa seule capacité, c''est de crier tout le temps.', 70, 'COMMUNE', 3) ON CONFLICT (id_carte) DO NOTHING;

-- La Contrefaçon
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (4, 'La Contrefaçon', 30, 'Il s''est pris pour chat pouce mais il est pas très beau faut l''avouer.', 70, 'COMMUNE', 4) ON CONFLICT (id_carte) DO NOTHING;

-- L'aventurier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (5, 'L''aventurier', 50, 'Il n''est pas encore un guerrier puissant mais il est prêt à relever tous les défis pour devenir meilleur', 70, 'COMMUNE', 5) ON CONFLICT (id_carte) DO NOTHING;

-- La banane du Crous
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (6, 'La banane du Crous', -10, 'Cette banane est tellement grosse qu''elle soigne l''adversaire, il n''y a plus d''efforts là...', 600, 'COMMUNE', 6) ON CONFLICT (id_carte) DO NOTHING;

-- Ballerina Capuccina
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (7, 'Ballerina Capuccina', 20, 'Attention à ne pas vous faire charmer comme Assassino Cappuccino.', 30, 'COMMUNE', 7) ON CONFLICT (id_carte) DO NOTHING;

-- Le désespéré
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (8, 'Le désespéré', 10, 'Il n''a plus envie de se battre, soyez sans pitié avec ce bro.', 10, 'COMMUNE', 8) ON CONFLICT (id_carte) DO NOTHING;

-- Chauve-souris
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (9, 'Chauve-souris', 80, 'Un jour peut-être cette chauve-souris deviendra le maître.', 60, 'COMMUNE', 9) ON CONFLICT (id_carte) DO NOTHING;

-- La tête de neuille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (10, 'La tête de neuille', 100, 'C''est plus la tête de mort là c''est plus la tête de neuille...', 50, 'COMMUNE', 10) ON CONFLICT (id_carte) DO NOTHING;

-- Le Malicieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (11, 'Le Malicieux', 60, 'Qu''est-ce qu''il se cache derrière son sourire ?', 50, 'COMMUNE', 11) ON CONFLICT (id_carte) DO NOTHING;

-- Amogus
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (12, 'Amogus', 60, 'Malgré son apparence coquine, faites attention, c''est peut-être un imposteur...', 40, 'COMMUNE', 12) ON CONFLICT (id_carte) DO NOTHING;

-- L'archer nul
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (13, 'L''archer nul', 10, 'On sait pas trop ce qu''il fait là, il avait envie de se battre peut-être...', 60, 'COMMUNE', 13) ON CONFLICT (id_carte) DO NOTHING;

-- Octopieuvre
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (14, 'Octopieuvre', 80, 'Attention à ses tentacules qui se divisent après sa mort.', 110, 'RARE', 14) ON CONFLICT (id_carte) DO NOTHING;

-- Pierrot l'embrouille
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (15, 'Pierrot l''embrouille', 100, 'Pierre qui roule avale toute la mousse.', 80, 'RARE', 15) ON CONFLICT (id_carte) DO NOTHING;

-- Le chevalier Des Grieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (16, 'Le chevalier Des Grieux', 50, 'Un chevalier banal mais toujours fidèle.', 120, 'RARE', 16) ON CONFLICT (id_carte) DO NOTHING;

-- Le gros pigeon
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (17, 'Le gros pigeon', 30, 'Aucune motivation ni discipline. Il aime juste manger à la cantine.', 150, 'RARE', 17) ON CONFLICT (id_carte) DO NOTHING;

-- Archère moyenne
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (18, 'Archère moyenne', 70, 'Disons qu''elle fait le job...', 130, 'RARE', 18) ON CONFLICT (id_carte) DO NOTHING;

-- Chat d'entreprise
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (19, 'Chat d''entreprise', 70, 'Chat de confiance, chat en costar, chat sérieux.', 130, 'RARE', 19) ON CONFLICT (id_carte) DO NOTHING;

-- Chat'kbar
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (20, 'Chat''kbar', 100, 'Il sera choqué de tous vos mouvements même si vous ne faites rien.', 50, 'RARE', 20) ON CONFLICT (id_carte) DO NOTHING;

-- Chat j'ai pété
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (21, 'Chat j''ai pété', 150, 'Le chat le plus intelligent de tous. Il sait tout sur tout.', 50, 'RARE', 21) ON CONFLICT (id_carte) DO NOTHING;

-- Brr Brr Patapim
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (22, 'Brr Brr Patapim', 100, 'Il saute sur votre carte à pieds joints et vous écrase avec son nez.', 120, 'RARE', 22) ON CONFLICT (id_carte) DO NOTHING;

-- Juste Bob
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (23, 'Juste Bob', 80, 'Il est sorti de l''eau trop longtemps...', 80, 'RARE', 23) ON CONFLICT (id_carte) DO NOTHING;

-- Assassino Cappuccino
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (24, 'Assassino Cappuccino', 120, 'Il sera prêt à tout pour protéger Ballerina Cappuccina.', 80, 'RARE', 24) ON CONFLICT (id_carte) DO NOTHING;

-- La madeleine de prout
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (25, 'La madeleine de prout', 190, 'Faites attention à ne surtout pas la sentir, la moisissure a pris le dessus.', 90, 'EPIQUE', 25) ON CONFLICT (id_carte) DO NOTHING;

-- Bombardino Crocodilo
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (26, 'Bombardino Crocodilo', 170, 'Sa rivalité avec Tralalero Tralala le rend plus fort chaque jour, ses explosifs sont devenus destructeur.', 360, 'EPIQUE', 26) ON CONFLICT (id_carte) DO NOTHING;

-- Chat pouce
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (27, 'Chat pouce', 125, 'Tout le monde l''aime, il aime tout le monde.', 300, 'EPIQUE', 27) ON CONFLICT (id_carte) DO NOTHING;

-- La pomme
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (28, 'La pomme', 180, 'Ne vous laissez pas déstabiliser par son regard, il a plus d''un tour dans sa poche.', 200, 'EPIQUE', 28) ON CONFLICT (id_carte) DO NOTHING;

-- Cube
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (29, 'Cube', 100, 'Il ne ressent aucune émotion, dans un combat, il n''a jamais rien à perdre.', 400, 'EPIQUE', 29) ON CONFLICT (id_carte) DO NOTHING;

-- Tung tung tung sahur
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (30, 'Tung tung tung sahur', 140, 'Malgré le fait qu''il ait perdu sa batte, sa maîtrise des arts martiaux reste époustouflante.', 280, 'EPIQUE', 30) ON CONFLICT (id_carte) DO NOTHING;

-- Archère des cieux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (31, 'Archère des cieux', 150, 'Ses flèches atteignent toujours leurs cibles mais au corps à corps, elle a du mal...', 200, 'EPIQUE', 31) ON CONFLICT (id_carte) DO NOTHING;

-- Roi chauve-souris
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (32, 'Roi chauve-souris', 200, 'Il tire un laser avec son œil qui peut vous tuer très rapidement. Si vous ne voulez pas mourir vous avez intérêt a esquiver...', 300, 'EPIQUE', 32) ON CONFLICT (id_carte) DO NOTHING;

-- Le chat myope
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (33, 'Le chat myope', 80, 'Si vous lui prenez ses lunettes, vous gagnez le combat...', 450, 'EPIQUE', 33) ON CONFLICT (id_carte) DO NOTHING;

-- Alexandre la menace
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (34, 'Alexandre la menace', 300, 'Il vous écrasera avec ses muscles, mais son addiction à la cigarette a malheureusement détruit son endurance... Il ne peut attaquer que 1 fois sur deux.', 200, 'MYTHIQUE', 34) ON CONFLICT (id_carte) DO NOTHING;

-- Gigachad
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (35, 'Gigachad', 180, 'Ses cent abdos durs comme du béton vous intimideront et vous feront perdre tous vos moyens...', 450, 'MYTHIQUE', 35) ON CONFLICT (id_carte) DO NOTHING;

-- Tralalero Tralala
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (36, 'Tralalero Tralala', 140, 'Il a les dents acérées et les pieds bien sapés.', 350, 'MYTHIQUE', 36) ON CONFLICT (id_carte) DO NOTHING;

-- Mario pied
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (37, 'Mario pied', 120, 'Le personnage principal des pieds, un bon coup dans les bijoux de famille et c''est réglé.', 250, 'MYTHIQUE', 37) ON CONFLICT (id_carte) DO NOTHING;

-- Luigi pied
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (38, 'Luigi pied', 121, 'Il fallait bien qu''il soit meilleur que son frère...', 251, 'MYTHIQUE', 38) ON CONFLICT (id_carte) DO NOTHING;

-- The paperclip
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (39, 'The paperclip', 600, 'Faites attention a votre carte, s''il s''énerve, il peut raser l''univers.', 1, 'MYTHIQUE', 39) ON CONFLICT (id_carte) DO NOTHING;

-- Gros tonnerre
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (40, 'Gros tonnerre', 100, 'Petit tonnerre a touché à la créatine d''Alexandre, il est devenu gros tonnerre.', 500, 'MYTHIQUE', 40) ON CONFLICT (id_carte) DO NOTHING;

-- Le mythique miteux
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (41, 'Le mythique miteux', 150, 'Faites attention à ne surtout pas le toucher, il est encore plus dégueu que ce que vous pensez.', 150, 'MYTHIQUE', 41) ON CONFLICT (id_carte) DO NOTHING;

-- Damien Le Daingue
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (42, 'Damien Le Daingue', 180, 'Sa défense exceptionnelle est le fruit de son entraînement acharné, il faudra tout donner pour épuiser son endurance.', 550, 'CREATEUR', 42) ON CONFLICT (id_carte) DO NOTHING;

-- Aurèle le chevalier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (43, 'Aurèle le chevalier', 200, 'Sa coupe de cheveux brillante fend l''air pour lui donner une rapidité digne de ce nom. Vous ne le verrez pas arriver.', 400, 'CREATEUR', 43) ON CONFLICT (id_carte) DO NOTHING;

-- Keanu le voyou
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (44, 'Keanu le voyou', 50, 'Tellement de muscles qu''il n''arrive plus à se déplacer...', 700, 'CREATEUR', 44) ON CONFLICT (id_carte) DO NOTHING;

-- Nathanlebgdelastreet
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (45, 'Nathanlebgdelastreet', 220, 'Ce mec est tellement beau que vous vous demandez s''il ne fait pas un défilé au lieu d''un combat.', 450, 'CREATEUR', 45) ON CONFLICT (id_carte) DO NOTHING;

-- Iaria l'empereur
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (46, 'Iaria l''empereur', 200, 'Le meilleur prof de tous les temps, la seule personne avec qui votre cerveau utilisera 100% de ses capacités.', 500, 'CREATEUR', 46) ON CONFLICT (id_carte) DO NOTHING;

-- Kara la sorcière
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (47, 'Kara la sorcière', 240, 'Ses pouvoirs sont sans limites. Elle peut vous téléporter dans une autre dimension. Elle adore les pommes', 300, 'CREATEUR', 47) ON CONFLICT (id_carte) DO NOTHING;

-- Antonio
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (48, 'Antonio', 220, 'Vous ne savez pas ce qu''il cache derrière sa chemise... Son regard perçant peut transpercer n''importe quelle matière.', 480, 'CREATEUR', 48) ON CONFLICT (id_carte) DO NOTHING;

-- La k-carte
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (49, 'La k-carte', 200, 'Vous serez le meilleur joueur du jeu avec la meilleure carte du jeu.', 600, 'LEGENDAIRE', 49) ON CONFLICT (id_carte) DO NOTHING;

-- Le kk-venturier
INSERT INTO carte (id_carte, nom, attaque, description, durabilite, rarete, img) VALUES (50, 'Le kk-venturier', 250, 'Tout droit sorti de la kk-venture, il est prês à tout pour faire exploser votre carte avec son gros bazooka.', 550, 'LEGENDAIRE', 50) ON CONFLICT (id_carte) DO NOTHING;
