// RecuperationDonnees.c
#include "../include/RecuperationDonnees.h"
#include "../include/Serveur.h"

/*
 * Function: getFreeIdCarte
 * ------------------------
 * Calculates the next available ID for a custom card.
 * It queries the DB for the maximum current ID.
 * Note: IDs 1-50 are reserved for original cards. Custom cards start at 51.
 *
 * client_socket: The socket of the client requesting the ID.
 *
 * returns: 0 on success.
 */
int getFreeIdCarte(int client_socket){
    int freeIdCarte;

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Get highest ID
    if(freeIdCarte < 50) freeIdCarte = 50; // Reserved range check
    freeIdCarte++; // Increment to get the next free one
    
    // Send the result to the client
    char message[64];
    snprintf(message, sizeof(message), "RETURN GET_FREE_ID_CARTE\n%d\n", freeIdCarte);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

/*
 * Function: getClient
 * -------------------
 * Retrieves public profile information for a specific player ID.
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success, -1 if player not found.
 */
int getClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_joueur, nom, est_bot, idcartepref, idimageprofil FROM Joueur WHERE id_joueur = %s;", idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    if(PQntuples(result) != 1){ // Player not found
        PQclear(result);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    
    // Extract fields
    char idJoueur[64];
    snprintf(idJoueur, sizeof(idJoueur), "%s", PQgetvalue(result, 0, 0));
    char nom[64];
    snprintf(nom, sizeof(nom), "%s", PQgetvalue(result, 0, 1));
    char estBot[64];
    snprintf(estBot, sizeof(estBot), "%s", PQgetvalue(result, 0, 2));
    char idCartePref[64];
    snprintf(idCartePref, sizeof(idCartePref), "%s", PQgetvalue(result, 0, 3));
    char idImageProfil[64];
    snprintf(idImageProfil, sizeof(idImageProfil), "%s", PQgetvalue(result, 0, 4));
    
    
    // Send profile data to client
    char message[512];
    snprintf(message, sizeof(message), "RETURN GET_CLIENT\n%s\n%s\n%s\n%s\n%s\n", idJoueur, nom, estBot, idCartePref, idImageProfil);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

/*
 * Function: getCarte
 * ------------------
 * Retrieves detailed information about a specific card by its ID.
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success, -1 if card not found.
 */
int getCarte(int client_socket){
    char idCarte2Get[64];
    read_line(client_socket, idCarte2Get, sizeof(idCarte2Get));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Carte WHERE id_carte = '%s';", idCarte2Get);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    if(PQntuples(result) != 1){ // Si aucune carte trouvée
        PQclear(result);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    
    // Extract fields
    char idCarte[64];
    snprintf(idCarte, sizeof(idCarte), "%s", PQgetvalue(result, 0, 0));
    char titre[64];
    snprintf(titre, sizeof(titre), "%s", PQgetvalue(result, 0, 1));
    char atq[64];
    snprintf(atq, sizeof(atq), "%s", PQgetvalue(result, 0, 2));
    char description[512];
    snprintf(description, sizeof(description), "%s", PQgetvalue(result, 0, 3));
    char pv[64];
    snprintf(pv, sizeof(pv), "%s", PQgetvalue(result, 0, 4));
    char rarete[64];
    snprintf(rarete, sizeof(rarete), "%s", PQgetvalue(result, 0, 5));
    char idImage[64];
    snprintf(idImage, sizeof(idImage), "%s", PQgetvalue(result, 0, 6));
    
    
    // Send card data to client
    char message[2048];
    snprintf(message, sizeof(message), "RETURN GET_CARTE\n%s\n%s\n%s\n%s\n%s\n%s\n%s\n", idCarte, titre, atq, description, pv, rarete, idImage);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

/*
 * Function: getIdActiveClient
 * ---------------------------
 * Returns a list of IDs of all currently connected (online) clients.
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success.
 */
int getIdActiveClient(int client_socket){
    // 1. Count active clients
    int nbClientActif = 0;
    for(int i = 0; i<nbClients; i++){
        if(clients[i].isConnected == 1){
            nbClientActif++;
        }
    }

    // 2. Prepare header message
    char message[512];
    snprintf(message, sizeof(message), "RETURN GET_ID_ACTIVE_CLIENT\n%d\n", nbClientActif);
    
    // 3. Append each active client ID
    for(int i = 0; i < nbClients; i++) {
        if(clients[i].isConnected == 1){
            char tmp[256];
            snprintf(tmp, sizeof(tmp), "%d\n", clients[i].idClient);
            strcat(message, tmp);
        }
    }

    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: getIdCarteDansMain
 * --------------------------
 * Retrieves the list of Card IDs currently in a specific player's hand.
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success.
 */
int getIdCarteDansMain(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM MainJoueur WHERE id_joueur = %s;", idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    int nbCarteDansMain = PQntuples(result);
    
    // Prepare message with count
    char message[128];
    snprintf(message, sizeof(message), "RETURN GET_ID_MAIN_CLIENT\n%d\n", nbCarteDansMain);
    
    // Append card IDs
    for(int i = 0; i < nbCarteDansMain; i++) {
        char tmp[32];
        snprintf(tmp, sizeof(tmp), "%s\n", PQgetvalue(result, i, 0));
        strcat(message, tmp);
    }
    
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

/*
 * Function: recupererActionClient
 * -------------------------------
 * Retrieves the history of actions involving a specific client.
 * This is a hybrid operation:
 * 1. Query DB to get Block IDs where the client was Source or Target.
 * 2. Iterate through the in-memory Blockchain to find those blocks.
 * 3. Parse the Block Data (delimited string) to extract details.
 * 4. Perform sub-queries to resolve names (e.g., Opponent Name).
 * 5. Send formatted history to the client.
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success.
 */
int recupererActionClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    // --- 1. Get Block IDs from DB ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_bloc FROM Action WHERE joueur_source = %s OR joueur_cible = %s;", idClient, idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    int nbActionClient = PQntuples(result);
    int listIdBlocActionClient[1024];
    int indListIdBlocActionClient = 0;

    // Store Block IDs in a local array
    for(int i = 0; i < nbActionClient; i++){
        listIdBlocActionClient[i] = atoi(PQgetvalue(result, i, 0));
    }

    PQclear(result);
    pthread_mutex_unlock(&lock);
    result = NULL;

    // --- 2. Send Total Action Count ---
    char messageNbrActionClient[128];
    snprintf(messageNbrActionClient, sizeof(messageNbrActionClient), "RETURN NBR_ACTION_CLIENT\n%d\n", nbActionClient);
    send(client_socket, messageNbrActionClient, strlen(messageNbrActionClient), 0);

    // --- 3. Iterate Blockchain & Parse Data ---
    char *saveptr = NULL;
    char data[256];
    char *typeAction;

    char message[512];

    Block *currentBlock = bc->head;

    while(currentBlock != NULL){
        if(indListIdBlocActionClient == nbActionClient) break; // All actions found

        // Check if this block matches the client's history
        if(currentBlock->index == listIdBlocActionClient[indListIdBlocActionClient]){
            saveptr = NULL;
            snprintf(data, sizeof(data), "%s", currentBlock->data);

            typeAction = strtok_r(data, SEP, &saveptr); // Extract Action Type

            // --- CASE: CREATE / UNLOCK / DELETE ---
            if(strcmp(typeAction, "CREER_CARTE") == 0 || strcmp(typeAction, "DEBLOQUER_CARTE") == 0 || strcmp(typeAction, "SUPPRIMER_CARTE") == 0){
                strtok_r(NULL, SEP, &saveptr); // Skip Player ID
                
                char *idCarte = strtok_r(NULL, SEP, &saveptr);
                char *nomCarte = strtok_r(NULL, SEP, &saveptr);

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, nomCarte, idCarte);
                send(client_socket, message, strlen(message), 0);
            }

            // --- CASE: COMBAT ---
            if(strcmp(typeAction, "COMBATTRE_CARTE") == 0){
                char *idClientDemandeCombat = strtok_r(NULL, SEP, &saveptr);
                int isClient1DemandeCombat = 1;
                char *idClient2;
                char idClient2_buf[64];

                // Determine who is the opponent relative to the requesting client
                if(strcmp(idClientDemandeCombat, idClient) == 0){ // Client1 initiated
                    idClient2 = strtok_r(NULL, SEP, &saveptr);
                }else{ // Client2 initiated
                    strcpy(idClient2_buf, idClientDemandeCombat);
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, SEP, &saveptr); // Skip ID Client 1
                    isClient1DemandeCombat = 0;
                }

                // Sub-query: Get Opponent Name
                char *nomClient2;
                snprintf(requete, sizeof(requete), "SELECT nom FROM Joueur WHERE id_joueur = %s;", idClient2);
                result = requeteBDDReturnPGresult(conn, requete);
                nomClient2 = PQgetvalue(result, 0, 0);

                char *idCarteVolee = strtok_r(NULL, SEP, &saveptr);
                char *nomCarteVolee = strtok_r(NULL, SEP, &saveptr);
                char *resultatCombat = strtok_r(NULL, SEP, &saveptr);

                // Adjust result perspective (Victory/Defeat)
                if(isClient1DemandeCombat == 0){
                    // If the other player asked for combat, invert the boolean result string for this player
                    if(strcmp(resultatCombat, "true") == 0){
                        resultatCombat = "false";
                    }else{
                        resultatCombat = "true";
                    }
                }

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n%s\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, resultatCombat, idClient2, nomClient2, idCarteVolee, nomCarteVolee);
                send(client_socket, message, strlen(message), 0);

                PQclear(result);
                result = NULL;
            }

            // --- CASE: TRADE ---
            if(strcmp(typeAction, "ECHANGER_CARTE") == 0){
                char *idClientDemandeEchange = strtok_r(NULL, SEP, &saveptr);
                char *idClient2;
                char idClient2_buf[64];  // buffer si nécessaire
                char *idCarteEchangee;
                char *nomCarteEchangee;
                char *idCarteRecu;
                char *nomCarteRecu;

                // Determine who gave what
                if(strcmp(idClientDemandeEchange, idClient) == 0){ // Client1 initiated
                    idCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    nomCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    idClient2 = strtok_r(NULL, SEP, &saveptr);
                    idCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    nomCarteRecu = strtok_r(NULL, SEP, &saveptr);
                }else{ // Client2 initiated
                    idCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    nomCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    strcpy(idClient2_buf, idClientDemandeEchange);
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, SEP, &saveptr); // Skip Client 1 ID
                    idCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    nomCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                }

                // Sub-query: Get Opponent Name
                char *nomClient2;
                snprintf(requete, sizeof(requete), "SELECT nom FROM Joueur WHERE id_joueur = %s;", idClient2);
                result = requeteBDDReturnPGresult(conn, requete);
                nomClient2 = PQgetvalue(result, 0, 0);

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n%s\n%s\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, idClient2, nomClient2, idCarteEchangee, nomCarteEchangee, idCarteRecu, nomCarteRecu);
                send(client_socket, message, strlen(message), 0);

                PQclear(result);
                result = NULL;
            }

            indListIdBlocActionClient++; // Move to next expected block ID
        }
        // Move to next block in chain
        currentBlock = currentBlock->next;
    }

    return 0;
}

/*
 * Function: getIdFreeBot
 * ----------------------
 * Returns a list of IDs for all bots that are currently available (not in combat).
 *
 * client_socket: The socket of the requesting client.
 *
 * returns: 0 on success.
 */
int getIdFreeBot(int client_socket){
    // 1. Count free bots
    int nbBotLibre = 0;
    for(int i = 0; i<nbBots; i++){
        if(bots[i].isOccupied == 0){
            nbBotLibre++;
        }
    }

    // 2. Prepare header message
    char message[128];
    snprintf(message, sizeof(message), "RETURN GET_ID_FREE_BOT\n%d\n", nbBotLibre);
    
    // 3. Append free bot IDs
    for(int i = 0; i < nbBots; i++) {
        if(bots[i].isOccupied == 0){
            char tmp[256];
            snprintf(tmp, sizeof(tmp), "%d\n", bots[i].idBot);
            strcat(message, tmp);
        }
    }

    send(client_socket, message, strlen(message), 0);
    return 0;
}