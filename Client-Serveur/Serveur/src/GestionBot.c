// GestionBot.c
#include "../include/GestionBot.h"

/*
 * Function: inscriptionBot
 * ------------------------
 * Registers a new bot in the database.
 * * idBot: The ID to assign to the bot (must be between 0 and 19).
 * nom: The display name of the bot.
 * identifiant: The login username.
 * mdp: The login password.
 *
 * returns: 0 on success, -1 on error (ID out of range or already taken).
 */
int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp){
    if(atoi(idBot) < 0 || atoi(idBot) > 19){
        printf("Id du bot incorrect\n");
        return -1;
    }

    // Escape special characters for SQL safety
    char *escNom = malloc(strlen(nom)*2 + 1);
    PQescapeStringConn(conn, escNom, nom, strlen(nom), NULL);

    char *escIdentifiant = malloc(strlen(identifiant)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, identifiant, strlen(identifiant), NULL);
    
    char *escMDP = malloc(strlen(mdp)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdp, strlen(mdp), NULL);

    // Check if ID or credentials are already in use
    char requete[1024];
    snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur = %s OR id_user = '%s';", idBot, escIdentifiant);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 0){
        printf("L'id ou l'identifiants sont déjà utilisés\n");
        PQclear(result);
        free(escNom); free(escIdentifiant); free(escMDP);
        return -1;
    }
    PQclear(result);
    
    pthread_mutex_lock(&lock);
    ajouterJoueurDansBDD(conn, idBot, escNom, escIdentifiant, escMDP, "true");
    pthread_mutex_unlock(&lock);

    printf("Inscription du bot %s\n", idBot);

    // Clean up allocated memory
    free(escNom);
    free(escIdentifiant);
    free(escMDP);

    return 0;
}

/*
 * Function: connexionBot
 * ----------------------
 * Connects a registered bot to the active server instance.
 * Checks against the database and the maximum server capacity.
 *
 * idBot: The ID of the bot to connect.
 *
 * returns: 0 on success, -1 on error.
 */
int connexionBot(int idBot){
    if(getIdFreeBotByIdBot(idBot) != -1){
        printf("Bot déjà connecté\n");
        return -1;
    }

    // Verify bot exists in DB
    char requete[1024];
    snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur = %d AND est_bot = 't';", idBot);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){
        printf("Aucun compte bot trouvé dans la BDD avec ces identifiants\n");
        PQclear(result);
        return -1;
    }
    PQclear(result);

    if(nbBots >= MAX_BOTS){
        printf("Le nombre max d'ordi connectés est atteint : %d\n", MAX_BOTS);
        return -1;
    }

    // Add bot to the active list
    pthread_mutex_lock(&lock);
    bots[nbBots].idBot = idBot;
    nbBots++;

    // Notify all clients about the connection
    previentPourTousLesClientsUneConnexionClientDistant(idBot);
    pthread_mutex_unlock(&lock);

    return 0;
}

/*
 * Function: deconnexionBot
 * ------------------------
 * Disconnects a bot from the server and updates the active bots list.
 *
 * idBot: The ID of the bot to disconnect.
 *
 * returns: 0 on success.
 */
int deconnexionBot(int idBot){
    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbBots; i++) {
        if (bots[i].idBot == idBot) {
            bots[i] = bots[nbBots - 1];
            nbBots--;
        }
    }

    previentPourTousLesClientsUneDeconnexionClientDistant(idBot);
    pthread_mutex_unlock(&lock);

    return 0;
}

/*
 * Function: getIdFreeBotByIdBot
 * -----------------------------
 * Retrieves the index in the 'bots' array for a specific Bot ID.
 *
 * idBot: The unique ID of the bot.
 *
 * returns: The index in the array, or -1 if not found.
 */
int getIdFreeBotByIdBot(int idBot) {
    for (int i = 0; i < MAX_BOTS; i++) {
        if (bots[i].idBot == idBot) {
            return i;
        }
    }
    return -1; // Not found
}

/*
 * Function: creerCarteBot
 * -----------------------
 * Creates a custom card specifically owned by a bot.
 * Includes rollback logic to maintain DB integrity on failure.
 *
 * returns: 0 on success, -1 on error.
 */
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description){
    char idCarte[64];
    
    // --- 1. Determine a Free Card ID ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    int freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Get highest ID
    if(freeIdCarte < 50) freeIdCarte = 50;
    freeIdCarte++; // Use next available ID
    pthread_mutex_unlock(&lock);
    PQclear(result);

    snprintf(idCarte, sizeof(idCarte), "%d", freeIdCarte);

    char requeteAnnulerInsert[256];
    
    // --- 2. Insert Card into DB ---
    pthread_mutex_lock(&lock);
    if(creerCarteDansBDD(conn, idCarte, titreCarte, atq, description, pv, rarete, idImage) < 0){
        //printf("Erreur insertion carte dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Carte insérée dans la BDD\n");

    // --- 3. Create Blockchain Block ---
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE%s%d%s%s%s%s", SEP, atoi(idBot), SEP, idCarte, SEP, titreCarte);
    
    // Escape special characters
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    
    Block* newBlock = creerBloc(bc, data);
    
    // --- 4. Insert Block into DB ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        // ROLLBACK: Delete the card
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc creerCarte inséré dans la BDD\n");

    // --- 5. Insert Action into DB ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete card and block
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action creerCarte insérée dans la BDD\n");

    // --- 6. Update Blockchain ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc creerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    free(esc);

    // --- 7. Add to Bot's Hand ---
    ajouterMainBot(idBot, idCarte);
    
    return 0;
}

/*
 * Function: debloquerCarteBot
 * ---------------------------
 * Unlocks an existing standard card for a bot.
 * Records the action in the blockchain and adds the card to the bot's hand.
 *
 * returns: 0 on success, -1 on error.
 */
int debloquerCarteBot(char *idBot, char *idCarte){
    // --- 1. Get Card Name ---
    pthread_mutex_lock(&lock);

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarteDebloquer = PQgetvalue(result, 0, 0);

    char requeteAnnulerInsert[256];

    // --- 2. Create Blockchain Block ---
    char data[256];
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE%s%s%s%s%s%s", SEP, idBot, SEP, idCarte, SEP, nomCarteDebloquer);
    
    PQclear(result);
    
    // Escape special characters
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    
    Block* newBlock = creerBloc(bc, data);
    
    // --- 3. Insert Block into DB ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc debloquerCarte inséré dans la BDD\n");

    // --- 4. Insert Action into DB ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete block
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action debloquerCarte insérée dans la BDD\n");

    // --- 5. Update Blockchain ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc debloquerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    free(esc);

    // --- 6. Add to Bot's Hand ---
    ajouterMainBot(idBot, idCarte);
    
    return 0;
}

/*
 * Function: echangerCarteBot
 * --------------------------
 * Handles a trade request where one party is a bot.
 * Bots ALWAYS accept trades.
 *
 * client_socket: The socket of the human player initiating the trade.
 *
 * returns: 0 on success, -1 on error.
 */
int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idBot, char *idCarte2){
    char reponseEchange[64] = "true";
    char isSurCarteInexistante[64] = "false";

    //printf("Le bot %s accepte l'échange\n", idBot);
    
    // --- 1. Notify Client (Auto-Accept) ---
    char clientDeconnecte[256];
    snprintf(clientDeconnecte, sizeof(clientDeconnecte), "RESULTAT ECHANGER_CARTE\n%s\n%s\nfalse\n", reponseEchange, isSurCarteInexistante);
    send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);

    char requeteAnnulerInsert[256];

    // --- 2. Retrieve Card Names ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte1);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte1 = PQgetvalue(result, 0, 0);

    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte2);
    result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte2 = PQgetvalue(result, 0, 0);
    PQclear(result);

    // --- 3. Create Blockchain Block ---
    char data[512];
    snprintf(data, sizeof(data), "ECHANGER_CARTE%s%s%s%s%s%s%s%s%s%s%s%s", SEP, idClient1, SEP, idCarte1, SEP, nomCarte1, SEP, idBot, SEP, idCarte2, SEP, nomCarte2);
    
    // Escape special characters
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // --- 4. Insert Block into DB ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc echangerCarte inséré dans la BDD\n");

    // --- 5. Insert Action into DB ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClient1), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete block
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        
        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action echangerCarte insérée dans la BDD\n");

    // --- 6. Update Hands in DB ---
    retirerMainDansBDD(conn, idCarte1, idClient1);
    retirerMainDansBDD(conn, idCarte2, idBot);

    // Add the received card to the Bot's hand
    ajouterMainBot(idBot, idCarte1);

    // --- 7. Update Blockchain ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc echangerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    free(esc);
    
    return 0;
}

/*
 * Function: ajouterMainBot
 * ------------------------
 * Wrapper to add a card to a bot's hand in the database.
 */
int ajouterMainBot(char *idBot, char *idCarte){
    ajouterMainDansBDD(conn, idCarte, idBot);
    
    return 0;
}

/*
 * Function: retirerMainBot
 * ------------------------
 * Wrapper to remove a card from a bot's hand in the database.
 */
int retirerMainBot(char *idBot, char *idCarte){
    retirerMainDansBDD(conn, idCarte, idBot);
    
    return 0;
}