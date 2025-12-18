## Partie 2 – Client-GUI

Cette partie décrit le **client graphique (Client-GUI)** du projet. Il s’agit d’une application JavaFX permettant aux utilisateurs d’interagir avec le serveur (cartes, combats, échanges, profil, etc.).

---

## 📁 Architecture du dossier

Depuis la racine du projet `sae301_groupe_k`, placez-vous dans le dossier du client :

```bash
cd Client-Serveur/Client/
```

Arborescence principale :

```text
├── Makefile
├── music/
├── README.md
└── src/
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