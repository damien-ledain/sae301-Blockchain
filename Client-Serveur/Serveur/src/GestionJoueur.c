// GestionJoueur.c
#include "../include/GestionJoueur.h"

/*
 * Function: inscriptionClient
 * ---------------------------
 * Handles the registration of a new player.
 * 1. Reads registration data (Name, Login, Password).
 * 2. Checks if the Login (id_user) is already taken.
 * 3. Generates a new unique Player ID.
 * 4. Inserts the new player into the database.
 *
 * client_socket: The socket of the client requesting registration.
 *
 * returns: 
 * 0 : Success
 * -1 : Database error
 * -2 : Username already exists
 */
int inscriptionClient(int client_socket){
    // --- 1. Retrieve Registration Data ---
    char nomClient[50];
    read_line(client_socket, nomClient, sizeof(nomClient));
    char idClient[50];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[255];
    read_line(client_socket, mdpClient, sizeof(mdpClient));

    // --- 2. Escape Strings for SQL Safety ---
    char *escNom = malloc(strlen(nomClient)*2 + 1);
    PQescapeStringConn(conn, escNom, nomClient, strlen(nomClient), NULL);

    char *escIdentifiant = malloc(strlen(idClient)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, idClient, strlen(idClient), NULL);

    char *escMDP = malloc(strlen(mdpClient)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdpClient, strlen(mdpClient), NULL);

    pthread_mutex_lock(&lock);

    // --- 3. Check for Duplicate Username ---
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s';", escIdentifiant);

    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    if(PQntuples(result) > 0){
        //printf("Identifiant déjà utilisé\n");
        PQclear(result);
        free(escNom); free(escIdentifiant); free(escMDP);
        pthread_mutex_unlock(&lock);
        return -2;
    }
    PQclear(result);

    // --- 4. Generate New Player ID ---
    int freeIdJoueur;

    snprintf(requete, sizeof(requete), "SELECT MAX(id_joueur) FROM Joueur;");
    result = requeteBDDReturnPGresult(conn, requete);

    freeIdJoueur = atoi(PQgetvalue(result, 0, 0)); // Get highest ID
    if(freeIdJoueur < 19) freeIdJoueur = 19; // IDs 0-19 are reserved/bots
    freeIdJoueur++; // Use next available ID

    char idJoueur[64];
    snprintf(idJoueur, sizeof(idJoueur), "%d", freeIdJoueur);

    // --- 5. Insert Player into DB ---
    if(ajouterJoueurDansBDD(conn, idJoueur, escNom, escIdentifiant, escMDP, "false") < 0){
        //printf("Erreur insertion joueur dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Joueur inséré dans la BDD\n");

    pthread_mutex_unlock(&lock);

    // Clean up
    free(escNom); free(escIdentifiant); free(escMDP);
    
    // --- 6. Notify Client of Success ---
    char message[] = "OK INSCRIPTION_CLIENT\n0\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: connexionClient
 * -------------------------
 * Handles player login.
 * 1. Verifies credentials against the DB.
 * 2. Checks if the account is already connected.
 * 3. Updates the server's internal client list (assigns Player ID).
 * 4. Broadcasts presence to other clients.
 * 5. Sends full profile data back to the client.
 *
 * myId: Pointer to the client's current temporary ID (updated to Player ID on success).
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 on error.
 */
int connexionClient(int *myId, int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[64];
    read_line(client_socket, mdpClient, sizeof(mdpClient));

    // --- 1. Escape Strings ---
    char *escIdentifiant = malloc(strlen(idClient)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, idClient, strlen(idClient), NULL);
    char *escMDP = malloc(strlen(mdpClient)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdpClient, strlen(mdpClient), NULL);

    // --- 2. Verify Credentials ---
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s' AND mot_de_passe = '%s';", escIdentifiant, escMDP);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    // Clean up memory early
    free(escIdentifiant);
    free(escMDP);

    if(PQntuples(result) < 1){
        printf("Joueur introuvable dans la BDD\n");
        PQclear(result);
        return -1;
    }
    if(PQntuples(result) > 1){
        printf("Trop de joueur trouvé dans la BDD\n");
        PQclear(result);
        return -1;
    }

    // --- 3. Retrieve Player Data ---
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

    PQclear(result);

    // --- 4. Validation Checks ---
    if(strcmp(est_bot, "t") == 0){
        printf("Impossible de se connecter à un compte d'un ordinateur\n");
        return -1;
    }
    if(getIdActiveClientByIdJoueur(atoi(idJoueur)) != -1 ){
        printf("Un client est déjà connecté à ce compte\n");
        return -1;
    }

    // --- 5. Update Server State ---
    pthread_mutex_lock(&lock);
    // Find the slot for the current temp ID and update it to the real Player ID
    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 1;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = atoi(idJoueur);
    *myId = atoi(idJoueur);

    // Notify others
    previentPourTousLesClientsUneConnexionClientDistant(*myId);
    pthread_mutex_unlock(&lock);

    // --- 6. Send Profile Data to Client ---
    char message[512];
    snprintf(message, sizeof(message), "OK CONNEXION_CLIENT\n%s\n%s\n%s\n%s\n%s\n%s\n%s\ntrue\n",
                                        idJoueur, nom, id_user, mot_de_passe, est_bot, cartePref, imageProfil);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: deconnexionClient
 * ---------------------------
 * Logs out the client by reverting their ID to a temporary "Guest" ID.
 *
 * myId: Pointer to the client's current Player ID.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success.
 */
int deconnexionClient(int *myId, int client_socket){
    // Assign a new free temporary ID
    int freeId = get_free_id();

    pthread_mutex_lock(&lock);

    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 0;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = freeId;
    *myId = freeId;

    // Notify others about the disconnection of the Player ID
    previentPourTousLesClientsUneDeconnexionClientDistant(*myId);
    
    pthread_mutex_unlock(&lock);
    
    // Confirm logout to client and send new Guest ID
    char message[64];
    snprintf(message, sizeof(message), "OK DECONNEXION_CLIENT\n%d\n", freeId);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: modifierNom
 * ---------------------
 * Updates the player's display name in the database.
 */
int modifierNom(int idClient, int client_socket){
    // Retrieve data
    char nom[64];
    read_line(client_socket, nom, sizeof(nom));

    // Escape string
    char *escNom = malloc(strlen(nom)*2 + 1);
    PQescapeStringConn(conn, escNom, nom, strlen(nom), NULL);

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Update DB
    if(modifierNomDansBDD(conn, idClientStr, escNom) < 0){
        //printf("Erreur modification Nom dans BDD\n");
        free(escNom);
        return -1;
    }
    free(escNom);
    //printf("Nom modifié dans la BDD\n");
    
    // Confirm update to client
    char message[256];
    snprintf(message, sizeof(message), "OK NOM_CLIENT\n%s\n", nom);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: modifierCartePref
 * ---------------------------
 * Updates the player's preferred card (favorite card) in the database.
 */
int modifierCartePref(int idClient, int client_socket){
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Update DB
    if(modifierCartePrefDansBDD(conn, idClientStr, idCarte) < 0){
        //printf("Erreur modification Carte Pref dans BDD\n");
        return -1;
    }
    //printf("Carte Pref modifié dans la BDD\n");
    
    // Confirm update to client
    char message[256];
    snprintf(message, sizeof(message), "OK CARTE_PREF\n%s\n", idCarte);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: modifierImageProfil
 * -----------------------------
 * Updates the player's profile image ID in the database.
 */
int modifierImageProfil(int idClient, int client_socket){
    char idImage[64];
    read_line(client_socket, idImage, sizeof(idImage));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Update DB
    if(modifierImageProfilDansBDD(conn, idClientStr, idImage) < 0){
        //printf("Erreur modification Image Profil dans BDD\n");
        return -1;
    }
    //printf("Image Profil modifié dans la BDD\n");
    
    // Confirm update to client
    char message[256];
    snprintf(message, sizeof(message), "OK IMAGE_PROFIL\n%s\n", idImage);
    send(client_socket, message, strlen(message), 0);
    return 0;
}