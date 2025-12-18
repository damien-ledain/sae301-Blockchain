#include "../include/GestionJoueur.h"

int inscriptionClient(int client_socket){
    // Récupération des données de l'inscription
    char nomClient[50];
    read_line(client_socket, nomClient, sizeof(nomClient));
    char idClient[50];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[255];
    read_line(client_socket, mdpClient, sizeof(mdpClient));

    // échapper les apostrophes du titre
    char *escNom = malloc(strlen(nomClient)*2 + 1);
    PQescapeStringConn(conn, escNom, nomClient, strlen(nomClient), NULL);
    char *escIdentifiant = malloc(strlen(idClient)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, idClient, strlen(idClient), NULL);
    char *escMDP = malloc(strlen(mdpClient)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdpClient, strlen(mdpClient), NULL);

    pthread_mutex_lock(&lock);

    // Vérifie si l'identifiant unique n'existe pas déjà
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s';", escIdentifiant);

    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    if(PQntuples(result) > 0){
        //printf("Identifiant déjà utilisé\n");
        PQclear(result);
        pthread_mutex_unlock(&lock);
        return -2;
    }
    PQclear(result);

    // Calcul une id libre
    int freeIdJoueur;

    snprintf(requete, sizeof(requete), "SELECT MAX(id_joueur) FROM Joueur;");
    result = requeteBDDReturnPGresult(conn, requete);

    freeIdJoueur = atoi(PQgetvalue(result, 0, 0)); // Récupérer l'id le plus haut
    if(freeIdJoueur < 19) freeIdJoueur = 19;
    freeIdJoueur++; // Utiliser l'id suivant non utilisé

    char idJoueur[64];
    snprintf(idJoueur, sizeof(idJoueur), "%d", freeIdJoueur);

    // Ajout du Joueur dans la BDD
    if(ajouterJoueurDansBDD(conn, idJoueur, escNom, escIdentifiant, escMDP, "false") < 0){
        //printf("Erreur insertion joueur dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Joueur inséré dans la BDD\n");

    pthread_mutex_unlock(&lock);
    
    // Prévient le client de la réussite
    char message[] = "OK INSCRIPTION_CLIENT\n0\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int connexionClient(int *myId, int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[64];
    read_line(client_socket, mdpClient, sizeof(mdpClient));

    // échapper les apostrophes du titre
    char *escIdentifiant = malloc(strlen(idClient)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, idClient, strlen(idClient), NULL);
    char *escMDP = malloc(strlen(mdpClient)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdpClient, strlen(mdpClient), NULL);

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s' AND mot_de_passe = '%s';", escIdentifiant, escMDP);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) < 1){
        printf("Joueur introuvable dans la BDD\n");
        return -1;
    }
    if(PQntuples(result) > 1){
        printf("Trop de joueur trouvé dans la BDD\n");
        return -1;
    }

    // Récupération des données du Joueur trouvé
    char idJoueur[64];
    snprintf(idJoueur, sizeof(idJoueur), "%s", PQgetvalue(result, 0, 0));
    char nom[64];
    snprintf(nom, sizeof(nom), "%s", PQgetvalue(result, 0, 1));
    char id_user[64];
    snprintf(id_user, sizeof(id_user), "%s", PQgetvalue(result, 0, 2));
    char mot_de_passe[64];
    snprintf(mot_de_passe, sizeof(mot_de_passe), "%s", PQgetvalue(result, 0, 3));
    char est_bot[64];
    snprintf(est_bot, sizeof(est_bot), "%s", PQgetvalue(result, 0, 4));
    char cartePref[64];
    snprintf(cartePref, sizeof(cartePref), "%s", PQgetvalue(result, 0, 5));
    char imageProfil[64];
    snprintf(imageProfil, sizeof(imageProfil), "%s", PQgetvalue(result, 0, 6));

    if(strcmp(est_bot, "t") == 0){
        printf("Impossible de se connecter à un compte d'un ordinateur\n");
        return -1;
    }
    if(getIdActiveClientByIdJoueur(atoi(idJoueur)) != -1 ){
        printf("Un client est déjà connecté à ce compte\n");
        return -1;
    }

    //Changement de l'id du client dans le serveur
    pthread_mutex_lock(&lock);
    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 1;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = atoi(idJoueur);
    *myId = atoi(idJoueur);

    previentPourTousLesClientsUneConnexionClientDistant(*myId);
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite et envoie les données du Joueur
    char message[512];
    snprintf(message, sizeof(message), "OK CONNEXION_CLIENT\n%s\n%s\n%s\n%s\n%s\n%s\n%s\ntrue\n",
                                        idJoueur, nom, id_user, mot_de_passe, est_bot, cartePref, imageProfil);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int deconnexionClient(int *myId, int client_socket){
    //Changement de l'id du client dans le serveur
    int freeId = get_free_id();
    pthread_mutex_lock(&lock);
    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 0;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = freeId;
    *myId = freeId;

    previentPourTousLesClientsUneDeconnexionClientDistant(*myId);
    
    pthread_mutex_unlock(&lock);
    
    // Prévient le client de la réussite et envoie les données du Joueur
    char message[64];
    snprintf(message, sizeof(message), "OK DECONNEXION_CLIENT\n%d\n", freeId);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int modifierNom(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char nom[64];
    read_line(client_socket, nom, sizeof(nom));
    // échapper les apostrophes du titre
    char *escNom = malloc(strlen(nom)*2 + 1);
    PQescapeStringConn(conn, escNom, nom, strlen(nom), NULL);

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierNomDansBDD(conn, idClientStr, escNom) < 0){
        //printf("Erreur modification Nom dans BDD\n");
        return -1;
    }
    //printf("Nom modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie son nouveau nom
    char message[256];
    snprintf(message, sizeof(message), "OK NOM_CLIENT\n%s\n", nom);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int modifierCartePref(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierCartePrefDansBDD(conn, idClientStr, idCarte) < 0){
        //printf("Erreur modification Carte Pref dans BDD\n");
        return -1;
    }
    //printf("Carte Pref modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie sa nouvelle carte pref
    char message[256];
    snprintf(message, sizeof(message), "OK CARTE_PREF\n%s\n", idCarte);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int modifierImageProfil(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idImage[64];
    read_line(client_socket, idImage, sizeof(idImage));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierImageProfilDansBDD(conn, idClientStr, idImage) < 0){
        //printf("Erreur modification Image Profil dans BDD\n");
        return -1;
    }
    //printf("Image Profil modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie sa nouvelle image de profil
    char message[256];
    snprintf(message, sizeof(message), "OK IMAGE_PROFIL\n%s\n", idImage);
    send(client_socket, message, strlen(message), 0);
    return 0;
}