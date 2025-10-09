-- Création de la table Carte avec le nom de la carte
CREATE TABLE Carte (
    id_carte SERIAL PRIMARY KEY,
    nom TEXT NOT NULL,
    attaque INT,
    description TEXT,
    durabilite INT,
    img OID,
    rarete TEXT,
    etat TEXT,
    id_joueur INT
);

-- ShibaInu
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'ShibaInu',
    60,
    'C’est un renard mais il s’identifie en chien.',
    40,
    lo_import('./img_carre/ShibaInu.png'),
    'commune',
    'En vie',
    NULL
);

-- En tête de grenouille
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'En tête de grenouille',
    50,
    'Toujours prêt pour être en tête de gondole pour le combat.',
    60,
    lo_import('./img_carre/TeteDeGrenouille.png'),
    'commune',
    'En vie',
    NULL
);

-- Fire in the hole
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Fire in the hole',
    40,
    'Sa seule capacité, c’est de crier tout le temps.',
    70,
    lo_import('./img_carre/FireInTheHole.png'),
    'commune',
    'En vie',
    NULL
);

-- La Contrefaçon
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La Contrefaçon',
    30,
    'Il s’est pris pour chat pouce mais il est pas très beau faut l’avouer.',
    70,
    lo_import('./img_carre/Contrefacon.png'),
    'commune',
    'En vie',
    NULL
);

-- L'aventurier
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'L\'aventurier',
    50,
    'Il n’est pas encore un guerrier puissant mais il est prêt a relever tout les défis pour devenir meilleur',
    70,
    lo_import('./img_carre/ptitKKventurier.png'),
    'commune',
    'En vie',
    NULL
);

-- La banane du crous
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La banane du crous',
    -10,
    'Cette banane est tellement grosse qu’elle soigne l’adversaire, il n’y a plus d’efforts là...',
    600,
    lo_import('./img_carre/BananeDuCrous.png'),
    'commune',
    'En vie',
    NULL
);

-- Balerina Capuccina
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Balerina Capuccina',
    20,
    'Attention a ne pas vous faire charmer comme Assassino capuccino.',
    30,
    lo_import('./img_carre/BallerinaCapuccina.png'),
    'commune',
    'En vie',
    NULL
);

-- Le désespéré
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le désespéré',
    10,
    ' Il n’a plus envie de se battre, soyez sans pitié avec ce bro.',
    10,
    lo_import('./img_carre/Desespere.png'),
    'commune',
    'En vie',
    NULL
);

-- L'apprenti chauve-souris
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'L\'apprenti chauve-souris',
    80,
    'Un jour peut-être cette chauve-souris deviendra le maître.',
    60,
    lo_import('./img_carre/ChauveSouris.png'),
    'commune',
    'En vie',
    NULL
);

-- La tête de neuille
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La tête de neuille',
    100,
    'C’est plus la tête de mort la c’est plus la tête de neuille...',
    50,
    lo_import('./img_carre/TeteDeNeuille.png'),
    'commune',
    'En vie',
    NULL
);

-- Le Malicieux
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le Malicieux',
    60,
    'Qu’est ce qu’il ce cache derrière son sourire ?',
    50,
    lo_import('./img_carre/LeMalicieux.png'),
    'commune',
    'En vie',
    NULL
);

-- Amogus
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Amogus',
    60,
    'Malgré son apparence coquine, faites attention, c’est peut être un imposteur...',
    40,
    lo_import('./img_carre/Amogus.png'),
    'commune',
    'En vie',
    NULL
);

-- L'archer nul
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'L\'archer nul',
    10,
    'On sait pas trop ce qu’il fait la, il avait envie de se battre peut-être...',
    60,
    lo_import('./img_carre/ArcherNul.png'),
    'commune',
    'En vie',
    NULL
);

-- Octopieuvre
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Octopieuvre',
    80,
    'Attention a ses tentacules qui se divisent après sa mort.',
    110,
    lo_import('./img_carre/octopoulpe.png'),
    'rare',
    'En vie',
    NULL
);

-- Perrot l'embrouille
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Perrot l\'embrouille',
    100,
    'Pierre qui roule avale toute la mousse',
    80,
    lo_import('./img_carre/Pierrot.png'),
    'rare',
    'En vie',
    NULL
);

-- Le chevalier des grieux
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le chevalier des grieux',
    50,
    'Un chevalier banal mais toujours fidèle.',
    120,
    lo_import('./img_carre/ChevalierDesGrieux.png'),
    'rare',
    'En vie',
    NULL
);

-- Le gros pigeon
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le gros pigeon',
    30,
    'Aucune motivation ni discipline. Il aime juste manger a la cantine.',
    150,
    lo_import('./img_carre/Pigeon.png'),
    'rare',
    'En vie',
    NULL
);

-- Archère moyenne
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Archère moyenne',
    70,
    'Disons qu’elle fait le job...',
    130,
    lo_import('./img_carre/ArchereTerre.png'),
    'rare',
    'En vie',
    NULL
);

-- Chat d'entreprise
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Chat d\'entreprise',
    70,
    'Chat de confiance, chat en costar, chat sérieux.',
    130,
    lo_import('./img_carre/ChatDentreprise.png'),
    'rare',
    'En vie',
    NULL
);

-- Chat'kbar
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Chat\'kbar',
    100,
    ' Il sera choqué de tous vos mouvements même si vous ne faites rien.',
    50,
    lo_import('./img_carre/Chatkbar.png'),
    'rare',
    'En vie',
    NULL
);

-- Chat j'ai pété
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Chat j\'ai pété',
    150,
    'Le chat le plus intelligent de tous. Il sait tout sur tout.',
    50,
    lo_import('./img_carre/ChatJaiPete.png'),
    'rare',
    'En vie',
    NULL
);

-- Brr Brr Patapim
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Brr Brr Patapim',
    100,
    'Il saute sur votre carte a pieds joints et vous écrase avec son nez',
    120,
    lo_import('./img_carre/BrrBrrPatabim.png'),
    'rare',
    'En vie',
    NULL
);

-- Juste Bob
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Juste Bob',
    80,
    'Il est sorti de l’eau trop longtemps..',
    80,
    lo_import('./img_carre/JusteBob.png'),
    'rare',
    'En vie',
    NULL
);

-- Assasino Capuccino
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Assasino Capuccino',
    120,
    'Il sera prêt à tout pour protéger Balerina Capuccina.',
    80,
    lo_import('./img_carre/AssassinoCapuccino.png'),
    'rare',
    'En vie',
    NULL
);

-- La madelaine de prout
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La madelaine de prout',
    190,
    'Faites attention a ne surtout pas la sentir, la moisissure a pris le dessus.',
    90,
    lo_import('./img_carre/Madeleine.png'),
    'épique',
    'En vie',
    NULL
);

-- Bombardino Crocodilo
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Bombardino Crocodilo',
    170,
    'Sa rivalité avec Tralalero Tralala le rend plus fort chaque jours, ses explosifs sont devenus destructeur',
    360,
    lo_import('./img_carre/CrocodiloBombardilo.png'),
    'épique',
    'En vie',
    NULL
);

-- Chat pouce
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Chat pouce',
    125,
    'Tout le monde l’aime, il aime tout le monde.',
    300,
    lo_import('./img_carre/ChatPouce.png'),
    'épique',
    'En vie',
    NULL
);

-- La pomme
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La pomme',
    180,
    'Ne vous laisser pas déstabiliser par son regard, il a plus d’un tour dans sa poche.',
    200,
    lo_import('./img_carre/Pomme.png'),
    'épique',
    'En vie',
    NULL
);

-- Cube
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Cube',
    100,
    ' Il ne ressent aucune émotion, dans un combat, il n’a jamais rien a perdre.',
    400,
    lo_import('./img_carre/cube.png'),
    'épique',
    'En vie',
    NULL
);

-- Tung tung tung sahur
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Tung tung tung sahur',
    140,
    'Malgré le fait qu’il ait perdu sa batte, sa maitrise des arts martiaux reste époustouflante.',
    280,
    lo_import('./img_carre/TungSahur.png'),
    'épique',
    'En vie',
    NULL
);

-- Archère des cieux
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Archère des cieux',
    150,
    'Ses flèches atteignent toujours leur cibles mais au corp a corp, elle a du mal...',
    200,
    lo_import('./img_carre/ArchereDesCieux.png'),
    'épique',
    'En vie',
    NULL
);

-- Roi chauve-souris
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Roi chauve-souris',
    200,
    'Il tire un laser avec son oeil qui peut vous tuer très rapidement. Si vous ne voulez pas mourir vous avez interêt a esquiver...',
    300,
    lo_import('./img_carre/RoiChauveSouris.png'),
    'épique',
    'En vie',
    NULL
);

-- Le chat myope
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le chat myope',
    80,
    'Si vous lui prenez ses lunettes, vous gagnez le combat...',
    450,
    lo_import('./img_carre/ChatMyope.png'),
    'épique',
    'En vie',
    NULL
);

-- Alexandre la menace
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Alexandre la menace',
    300,
    'Il vous écrasera avec ses muscles, mais son addiction a la cigarette a malheureusement détruit son endurance... Il ne peut attaquer que 1 fois sur deux.',
    200,
    lo_import('./img_carre/Alexandre.png'),
    'mythique',
    'En vie',
    NULL
);

-- Gigachad
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Gigachad',
    180,
    'Ses cents abdos durs comme du béton vous intimideront et vous fera perdre tous vos moyens...',
    450,
    lo_import('./img_carre/GigigaChad.png'),
    'mythique',
    'En vie',
    NULL
);

-- Tralalero Tralala
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Tralalero Tralala',
    140,
    'Il a les dents acérées et les pieds bien sapés.',
    350,
    lo_import('./img_carre/ShibaInu.png'),
    'mythique',
    'En vie',
    NULL
);

-- Mario pied
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Mario pied',
    120,
    ' Le personnage principal des pieds, un bon coup dans les bijoux de famille et c’est réglé.',
    250,
    lo_import('./img_carre/MarioPied.png'),
    'mythique',
    'En vie',
    NULL
);

-- Luigi pied
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Luigi pied',
    121,
    'Il fallait bien qu’il soit meilleur que son frère...',
    251,
    lo_import('./img_carre/LuigiPied.png'),
    'mythique',
    'En vie',
    NULL
);

-- The paperclip
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'The paperclip',
    600,
    'Faites attention a votre carte, s’il s’enerve, il peut raser l’univers.',
    1,
    lo_import('./img_carre/Paperclip.png'),
    'mythique',
    'En vie',
    NULL
);

-- Gros tonerre
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Gros tonerre',
    100,
    'Petit tonerre a touché a la créatine de Alexandre, il est devenu gros tonerre.',
    500,
    lo_import('./img_carre/GrosTonerre.png'),
    'mythique',
    'En vie',
    NULL
);

-- Le mmythique miteux
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le mmythique miteux',
    150,
    'Faites attention a ne surtout pas le toucher, il est encore plus dégeu que ce que vous pensez.',
    150,
    lo_import('./img_carre/MythiqueMiteux.png'),
    'mythique',
    'En vie',
    NULL
);

-- Damien Le Daingue
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Damien Le Daingue',
    180,
    'Sa défence exceptionnelle est le fruit de son entrainement acharné, il faudra tout donner pour épuiser son endurance.',
    550,
    lo_import('./img_carre/Damien.png'),
    'créateur',
    'En vie',
    NULL
);

-- Aurèle le chevalier
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Aurèle le chevalier',
    200,
    'Sa coupe de cheveux brillante fend l’air pour lui donner une rapidité digne de ce nom. Vous ne le verrez pas arriver.',
    400,
    lo_import('./img_carre/Aurele.png'),
    'créateur',
    'En vie',
    NULL
);

-- Keanu le voyou
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Keanu le voyou',
    50,
    'Tellement de muscles qu’il n’arrive plus a se déplacer...',
    700,
    lo_import('./img_carre/Keanu.png'),
    'créateur',
    'En vie',
    NULL
);

-- Nathanlebgdelastreet
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Nathanlebgdelastreet',
    220,
    'Ce mec est tellement beau que vous vous demandez s’il ne fait pas un défilé au lieu d’un combat.',
    450,
    lo_import('./img_carre/Nathan.png'),
    'créateur',
    'En vie',
    NULL
);

-- Iaria l'empereur
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Iaria l\'empereur',
    200,
    'Le meilleur prof de tous les temps, la seule personne avec qui votre cerveau utilisera 100% de ses capacités.',
    500,
    lo_import('./img_carre/laria.png'),
    'créateur',
    'En vie',
    NULL
);

-- Kara la sorcière
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Kara la sorcière',
    240,
    'Ses pouvoirs sont sans limites. Elle peut vous téléporter dans une autre dimension. Elle adore les pommes',
    300,
    lo_import('./img_carre/kara.png'),
    'créateur',
    'En vie',
    NULL
);

-- Antonio
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Antonio',
    220,
    'Vous ne savez pas ce qu’il cache derrière sa chemise... Son regard perçant peut transpercer n’importe quel matière.',
    480,
    lo_import('./img_carre/Antonio.png'),
    'créateur',
    'En vie',
    NULL
);

-- La k-carte
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'La k-carte',
    200,
    'Vous serez le meilleur joueur du jeu avec la meilleure carte du jeu.',
    600,
    lo_import('./img_carre/AsDeK.png'),
    'légendaire',
    'En vie',
    NULL
);

-- Le kk-venturier
INSERT INTO Carte (nom, attaque, description, durabilite, img, rarete, etat, id_joueur)
VALUES (
    'Le kk-venturier',
    250,
    'Tout droit sorti de la kk-venture, il est près a tout pour faire exploser votre carte avec son gros bazooka.',
    550,
    lo_import('./img_carre/Poopy.png'),
    'légendaire',
    'En vie',
    NULL
);
