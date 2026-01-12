# Partie 1 - Serveur

Ce document décrit l’architecture, l’installation, le lancement et le fonctionnement du **serveur** du projet **sae301_groupe_k**.

---

## 📁 Architecture du dossier

Depuis la racine du projet `sae301_groupe_k`, placez-vous dans le dossier du serveur :

```bash
cd Client-Serveur/Serveur/
```

Vous arrivez alors dans le dossier principal du serveur, organisé comme suit :

```
Serveur/
├── data/
│   └── images_cartes/      # Images originales des cartes (1 à 50)
├── include/                # Fichiers d’en-tête (.h) du serveur
├── scripts/                # Scripts SQL
│   ├── init.sql            # Création des tables dans une BDD vide
│   └── carte.sql           # Insertion des cartes originales
├── src/                    # Code source du serveur (.c)
├── tests/                  # Tests unitaires (serveur et BDD)
├── Makefile                # Compilation et lancement du serveur
└── .gitignore              # Exclusion des fichiers de compilation
```

### 📦 Dossier de build

Après compilation avec `make`, un dossier `build/` est automatiquement créé :

```
build/
├── bin/    # Exécutable final du serveur
└── obj/    # Fichiers objets (.o)
```

---

## ▶️ Lancer le serveur

### Prérequis

Avant de lancer le serveur, assurez-vous d’avoir installé les dépendances nécessaires à la compilation :

```bash
sudo apt install libpq-dev libssl-dev
```

Vous pouvez vérifier que les installations sont correctes avec les commandes suivantes :

```bash
ls /usr/include/postgresql/libpq-fe.h
ls /usr/include/openssl/sha.h
```

Si l’un des fichiers est absent, la dépendance correspondante n’est pas installée correctement.

---

### Démarrage du serveur

Le serveur se lance avec la commande :

```bash
make run
```

#### 🔗 Connexion à la base de données

Lors du lancement, il est possible de fournir les informations de connexion à la base de données via la variable `DB_INFO` du `Makefile`.

Exemple :

```bash
make run DB_INFO="host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"
```

Si aucun argument n’est fourni, le serveur se connecte **par défaut** à la base suivante :

```
host=linserv-info-01.campus.unice.fr
dbname=ld401629
user=ld401629
password=ld401629
```

---

## 🧪 Tests unitaires

Le serveur est accompagné d’une suite de **tests unitaires** permettant de valider automatiquement les principales fonctionnalités du projet.  
Ces tests couvrent aussi bien la logique métier que certaines interactions avec la base de données (via des *Mocks*) et la gestion interne du serveur.



Chaque fichier correspond à un exécutable de test indépendant, ciblant une fonctionnalité précise du serveur.

---

### 🛠️ Compilation des tests

Pour compiler l’ensemble des tests unitaires, exécutez la commande suivante depuis le dossier `Serveur/` :

```bash
make tests
```

Cette commande génère les exécutables de test dans le répertoire :

```
build/bin/
```

---

### ▶️ Exécution d’un test

Pour lancer un test spécifique, utilisez la commande suivante :

```bash
make run-test T=nom_du_test
```

⚠️ Le nom du test doit correspondre au fichier source **sans l’extension `.c`**.

---

### 📋 Liste des tests disponibles

| Nom du test | Description |
|------------|-------------|
| `test_bdd` | Fonctions liées à la base de données (Mock LibPQ) |
| `test_blockchain` | Création, chaînage et validation des blocs |
| `test_thread` | Gestion des threads et des commandes |
| `test_action_carte` | Création, déblocage et suppression de cartes |
| `test_combatre_carte` | Logique des combats de cartes |
| `test_echanger_carte` | Système d’échange entre joueurs |
| `test_gestion_bot` | Gestion des bots |
| `test_gestion_joueur` | Inscription, connexion et profil joueur |
| `test_main_joueur` | Gestion de la main du joueur |
| `test_recuperation_donnees` | Récupération des données publiques et historiques |
| `test_transfert_image` | Envoi et réception d’images binaires |

---

## 🗄️ Base de données (BDD)

### Initialisation

Le fichier `scripts/init.sql` contient toutes les requêtes nécessaires à la création des tables utilisées par le serveur. Il peut être exécuté manuellement sur une base vide si besoin.

---

### Vérifications automatiques au démarrage

Au lancement, le serveur effectue plusieurs vérifications afin de garantir un fonctionnement correct :

1. **Connexion à la BDD**
   Le serveur tente de se connecter à la base de données fournie (ou à la base par défaut). En cas d’échec, les vérifications suivantes ne sont pas effectuées.

2. **Vérification des tables**
   Si des tables sont manquantes, le serveur exécute automatiquement `init.sql` afin de les créer. Une BDD vide ou incomplète est donc automatiquement corrigée.

3. **Vérification des images**
   Le serveur vérifie que toutes les images originales sont présentes dans la BDD. Les images manquantes sont automatiquement ajoutées.

4. **Vérification des cartes**
   Le serveur vérifie que toutes les cartes originales sont présentes. Si ce n’est pas le cas, le script `carte.sql` est exécuté pour insérer les cartes manquantes.

---

## ⛓️ Blockchain

Après la vérification des tables de la BDD, le serveur initialise la Blockchain :

* **Cold start** : si la Blockchain en BDD est vide, le serveur crée et insère le **bloc genesis**.
* **Hot start** : si la Blockchain existe, le serveur récupère tous les blocs depuis la BDD et les charge en mémoire.

Une fois la Blockchain chargée, **sa validité est vérifiée**. Cette vérification est effectuée **uniquement au démarrage du serveur**.

---

## 🌐 Connexion des clients

Au lancement, le serveur affiche dans le terminal :

* le **port** d’écoute (exemple : `65432`)
* l’**adresse IP** de la machine hôte (exemple : `133.58.18.9`)

Ces informations doivent être renseignées côté client pour permettre la connexion au serveur.

---

## 🖥️ Commandes serveur

Une fois le serveur lancé, il est possible d’entrer des commandes directement depuis le terminal.

* `ls` : affiche la liste complète des commandes serveur disponibles.

### Commandes importantes

* **`stop`**
  Arrête le serveur proprement et déconnecte tous les clients.

* **`vide BDD`**
  Supprime toutes les tables de la base de données **et arrête le serveur**.
  Cette commande est principalement utilisée pour les tests afin de repartir d’un état totalement vierge.

---

## 🤖 Bots (Ordi)

### Bots par défaut

Après l’initialisation de la BDD et de la Blockchain, le serveur gère automatiquement les bots :

* Le serveur est conçu pour connecter **5 bots par défaut** afin que les clients puissent jouer même en l’absence d’autres joueurs.
* Si aucun bot avec les ID **1 à 5** n’existe dans la BDD, le serveur crée automatiquement :

  * `Bot1` à `Bot5`
  * leur attribue des cartes du jeu
* Dans tous les cas, `Bot1` à `Bot5` sont automatiquement connectés au serveur.

---

### Commandes bots

Il est également possible de gérer les bots manuellement via des commandes serveur :

* **`inscription bot`** : crée un nouveau bot dans la BDD
* **`connexion bot`** : connecte un bot existant au serveur
* **`creer carte bot`** / **`debloquer carte bot`** :

  * mêmes fonctionnalités que pour un client
  * permet d’attribuer des cartes à un bot
  * nécessite de renseigner l’ID du bot et les informations de la carte

Si toutes les informations sont correctes, la carte est automatiquement ajoutée à la main du bot.

---

# Partie 2 – Client-GUI

Cette partie décrit le **client graphique (Client-GUI)** du projet. Il s’agit d’une application JavaFX permettant aux utilisateurs d’interagir avec le serveur (cartes, combats, échanges, profil, etc.).

---

## 📁 Architecture du dossier

Depuis la racine du projet `sae301_groupe_k`, placez-vous dans le dossier du client :

```bash
cd Client-Serveur/Client/
```

Arborescence principale :

```text
Client/
├── lib/                      # Librairies externes (JUnit, JavaFX si besoin)
├── Makefile                  # Compilation / tests / exécution
├── music/                    # Ressources audio
├── README.md
├── src/                      # Code source Java
└── tests/                    # Tests unitaires JUnit
```

### Description des dossiers

* **Makefile**
  Centralise les commandes de compilation et d’exécution du Client-GUI.

* **music/**
  Ressources audio utilisées dans l’application (musique de fond, combat, etc.).

* **src/**
  Contient l’intégralité du code source Java du Client-GUI, organisé par fonctionnalités.

---

## 🧠 Organisation du code source (`src/`)

Le code est structuré de manière modulaire afin de séparer clairement la logique métier, l’interface graphique et les fonctionnalités spécifiques.

### `block/`

Gestion des différents blocs d’actions liés aux cartes (création, suppression, combat, échange, etc.) pour l'historique du client.

### `combat/`

Tout ce qui concerne les combats de cartes : logique, animations, menus et affichage des résultats.

### `Echanges/`

Gestion complète du système d’échange de cartes entre joueurs (proposition, consultation, messages, résultats).

### `logic/`

Logique réseau et communication avec le serveur :

* connexion client
* envoi/réception des requêtes
* interactions avec la base de données via le serveur

### `classesPrincipales/`

Cœur de l’application graphique :

* écrans principaux (accueil, connexion, inscription, paramètres, historique)
* gestion des utilisateurs et des cartes
* navigation générale dans l’application

### `view/`

Composants graphiques réutilisables (barre de navigation, affichage des cartes, etc.).

---

## 📦 Dossier de build (`bin/`)

Après compilation avec `make run`, un dossier `bin/` est automatiquement généré.

Il contient :

* les fichiers **`.class`** compilés à partir du code source Java
* les **ressources nécessaires à l’exécution** (images, musiques)

👉 Ce dossier est utilisé uniquement à l’exécution et ne doit pas être modifié manuellement.

---

## ▶️ Lancer le Client-GUI

### Prérequis

Avant de lancer le Client-GUI, assurez-vous d’avoir **JavaFX 21 (LTS)** installé sur votre machine Linux.

#### Installation de JavaFX

1. Se rendre sur le site officiel :
   [https://gluonhq.com/products/javafx/](https://gluonhq.com/products/javafx/)
2. Aller dans la section **Downloads**
3. Sélectionner la version : **21.0.9 [LTS]**
4. Dans *Supported Platforms*, choisir :

   * OS : **Linux**
   * Type : **SDK**
5. Télécharger l’archive `openjfx-21.0.9_linux-x64_bin-sdk.zip`
6. Extraire l’archive (clic droit ou commande `unzip`)

---

### Démarrage du Client-GUI

Pour compiler et lancer le client :

```bash
make run
```

Par défaut, le programme recherche JavaFX dans le chemin suivant :

```makefile
JAVA_FX = javafx21/lib
```

Si votre installation de JavaFX se trouve ailleurs, vous devez préciser le chemin du lib:

```bash
make run JAVA_FX=/chemin/vers/javafx/lib
```

👉 Il est possible de lancer **plusieurs instances du Client-GUI** simultanément à partir du même dépôt dans différents terminaux.

---

## 🧪 Tests unitaires – Client

Les tests sont écrits avec **JUnit 5** et valident la logique métier sans interface graphique.

### Lancement de tous les tests

```bash
make test
```

### Lancer un test spécifique

```bash
make test class=NomDeLaClasseTest
```

### Classes de test disponibles

| Classe | Description |
|------|-------------|
| ClientTest | Gestion locale du joueur (cartes, main, logique interne) |
| ServeurTest | Connexion réseau, sockets, ports |
| RequetesBaseDeDonneesTest | Transformation des données serveur → objets JavaFX |

---

## 🌐 Connexion au serveur

Au lancement, le Client-GUI affiche une **fenêtre de connexion au serveur**.

Vous devez renseigner :

* **Adresse IP du serveur**

  * `127.0.0.1` si le serveur est lancé sur la même machine
  * sinon, l’adresse IP de la machine hébergeant le serveur (vous devez être sur le même réseau local)
* **Port du serveur**

Ces informations sont affichées dans le terminal du serveur lors de son démarrage.

---

## 🔐 Connexion et inscription

Une fois la connexion au serveur établie, l’utilisateur peut :

* créer un nouveau compte via l’écran d’inscription : vous pouvez renseigner :
  * Le nom d'utilisateur visible par les autres utilisateurs
  * Votre identifiant sous forme de chaine de caractères 
  * Votre mot de passe 
* se connecter avec un compte existant avec :
  * Votre identifiant sous forme de chaine de caractères 
  * Votre mot de passe 

---

## 🏠 Écran principal

Après connexion, l’utilisateur accède à l’écran principal du Client-GUI.

### Fonctionnalités disponibles

* Voir le profil utilisateur
* Créer une carte
* Débloquer la carte du jour
* Changer la main active
* Lancer un combat de cartes
* Échanger des cartes
* Consulter l’historique
* Accéder aux options et paramètres

N.B Un joueur ne peut lancer un échange ou un combat s'il ne posssède aucune carte.

---