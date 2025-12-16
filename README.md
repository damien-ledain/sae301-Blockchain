# Serveur – README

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
└── .gitignore              # Exclusion des fichiers inutiles du dépôt Git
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

Avant de lancer le serveur, assurez-vous d’avoir installé les dépendances nécessaires :

```bash
sudo apt install postgresql-client libpq-dev build-essential
```

Vérifiez ensuite que tout est bien installé :

```bash
which pg_config
ls /usr/include/postgresql/libpq-fe.h
```

Si l’un de ces éléments est manquant, réinstallez les dépendances ci-dessus.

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
