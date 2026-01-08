// CombattreCarte.c
#include "../include/CombattreCarte.h"

/*
 * Function: envoyerDemandeCombattreCarte
 * --------------------------------------
 * Initiates a battle request.
 * Checks if the target is a bot or a connected client.
 * If it's a bot, it marks it as occupied immediately.
 * If it's a client, it forwards the request.
 *
 * idClient: The ID of the requester.
 * client_socket: The socket of the requester.
 *
 * returns: 1 if bot fight started, 0 if request sent to client, -1 on error.
 */
int envoyerDemandeCombattreCarte(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // --- Check if fighting against a Bot ---
    if(getIdFreeBotByIdBot(atoi(idClient2)) != -1){
        // Mark bot as occupied with this client
        bots[getIdFreeBotByIdBot(atoi(idClient2))].isOccupied = 1;
        bots[getIdFreeBotByIdBot(atoi(idClient2))].idOccupiedWithClient = atoi(idClient1);
        
        // Notify other clients that this bot is now busy (simulates disconnection)
        previentPourTousLesClientsUneDeconnexionClientDistant(atoi(idClient2));
        return 1;
    }
    
    // --- Check if the remote client is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        char clientDeconnecte[] = "RESULTAT ECHANGER_CARTE\nfalse\nfalse\ntrue\n";
        send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);
        return -1;
    }

    // --- Send request to Client 2 ---
    char message[256];
    snprintf(message, sizeof(message), "DEMANDE COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: annulerDemandeCombattreCarte
 * --------------------------------------
 * Forwards a cancellation of the battle request to the target client.
 *
 * idClient: The ID of the client cancelling.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 if target is not connected.
 */
int annulerDemandeCombattreCarte(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // --- Check if target is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Send cancellation to Client 2 ---
    char message[256];
    snprintf(message, sizeof(message), "ANNULER DEMANDE COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: refuserCombattreCarte
 * -------------------------------
 * Forwards a refusal of the battle request to the requester.
 *
 * client_socket: The socket of the client refusing.
 *
 * returns: 0 on success, -1 if target is not connected.
 */
int refuserCombattreCarte(int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    // --- Check if requester is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Send refusal to Client 2 ---
    char message[256];
    snprintf(message, sizeof(message), "REFUSER COMBATTRE_CARTE\n");
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: lancerCombattreCarte
 * ------------------------------
 * Signals the start of the battle to the opponent.
 *
 * idClient: The ID of the client accepting.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 if target is not connected.
 */
int lancerCombattreCarte(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // --- Check if opponent is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Send Start Signal to Client 2 ---
    char message[256];
    snprintf(message, sizeof(message), "LANCER COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: attaqueCombattreCarte
 * -------------------------------
 * Relays attack information (cards used, damage dealt) between clients during the fight.
 *
 * client_socket: The socket of the attacking client.
 *
 * returns: 0 on success, -1 if target is not connected.
 */
int attaqueCombattreCarte(int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char idCarte1[64];
    read_line(client_socket, idCarte1, sizeof(idCarte1));
    char idCarte2[64];
    read_line(client_socket, idCarte2, sizeof(idCarte2));
    char degats[64];
    read_line(client_socket, degats, sizeof(degats));
    
    // --- Check if opponent is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Forward Attack Data to Client 2 ---
    char message[256];
    snprintf(message, sizeof(message), "ATTAQUE COMBATTRE_CARTE\n%s\n%s\n%s\n", idCarte1, idCarte2, degats);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: resultatCombattreCarte
 * --------------------------------
 * Handles the conclusion of a battle.
 * 1. Determines the winner and loser.
 * 2. Updates the Blockchain (Block + Action) with the result.
 * 3. Updates the Database.
 * 4. Transfers the wagered card (handling Bot logic vs Player logic).
 *
 * client_socket: The socket of the client reporting the result.
 *
 * returns: 0 on success, or various error codes.
 */
int resultatCombattreCarte(int client_socket){
    // --- 1. Retrieve Battle Result Data ---
    char idClientDemandeur[64];
    read_line(client_socket, idClientDemandeur, sizeof(idClientDemandeur));
    char idClientAccepteur[64];
    read_line(client_socket, idClientAccepteur, sizeof(idClientAccepteur));
    char isClientDemandeurAGagnee[64];
    read_line(client_socket, isClientDemandeurAGagnee, sizeof(isClientDemandeurAGagnee));
    char idCartePassee[64];
    read_line(client_socket, idCartePassee, sizeof(idCartePassee));

    int idClientGagnant;
    int idClientPerdant;
    if(strcmp(isClientDemandeurAGagnee, "true") == 0){
        idClientGagnant = atoi(idClientDemandeur);
        idClientPerdant = atoi(idClientAccepteur);
    }else{
        idClientGagnant = atoi(idClientAccepteur);
        idClientPerdant = atoi(idClientDemandeur);
    }

    char requeteAnnulerInsert[256];

    // --- 2. Get Card Name from DB ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCartePassee);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCartePassee = PQgetvalue(result, 0, 0);
    PQclear(result);

    // --- 3. Create Blockchain Block ---
    char data[512];
    snprintf(data, sizeof(data), "COMBATTRE_CARTE%s%s%s%s%s%s%s%s%s%s", SEP, idClientDemandeur, SEP, idClientAccepteur, SEP, idCartePassee, SEP, nomCartePassee, SEP, isClientDemandeurAGagnee);
    
    // Escape apostrophes for SQL
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // --- 4. Insert Block into Database ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc combattreCarte inséré dans la BDD\n");

    // --- 5. Insert Action into Database ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "COMBATTRE_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientDemandeur), atoi(idClientAccepteur)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete the block
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    free(esc);
    //printf("Action combattreCarte insérée dans la BDD\n");

    // --- 6. Update Local Blockchain ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc combattreCarte créé dans Blockchain\n");
    
    // --- 7. Bot Logic Handling (IDs < 20 are Bots) ---
    if(atoi(idClientAccepteur) < 20){
        if(idClientGagnant == atoi(idClientAccepteur)){ // The bot won
            ajouterMainBot(idClientAccepteur, idCartePassee);
        } else{
            retirerMainBot(idClientAccepteur, idCartePassee);
            if(nombreCarteDansMainDansBDD(conn, idClientAccepteur) <= 0){
                pthread_mutex_unlock(&lock);
                debloquerCarteBot(idClientAccepteur, idClientAccepteur); // Give a specific card related to the bot
                pthread_mutex_lock(&lock);
            }
        }
        
        // Free the bot
        bots[getIdFreeBotByIdBot(atoi(idClientAccepteur))].isOccupied = 0;
        bots[getIdFreeBotByIdBot(atoi(idClientAccepteur))].idOccupiedWithClient = 0;
        
        // Notify others that the bot is available again
        previentPourTousLesClientsUneConnexionClientDistant(atoi(idClientAccepteur));
        pthread_mutex_unlock(&lock);
        return 1;
    }
    
    // --- 8. Player Logic Handling ---
    // The disconnected client lost, so remove the card from their hand in DB
    char idClientPerdantStr[64];
    snprintf(idClientPerdantStr, sizeof(idClientPerdantStr), "%d", idClientPerdant);
    retirerMainDansBDD(conn, idCartePassee, idClientPerdantStr);
    
    // Check if the winner is still connected
    if(getIdActiveClientByIdJoueur(idClientGagnant) == -1){
        //printf("Le client %d distant n'est plus connecté\n", idClientGagnant);
        pthread_mutex_unlock(&lock);
        return 3;
    }
    
    pthread_mutex_unlock(&lock);
    
    // Notify the winner about the card they won
    char message[256];
    snprintf(message, sizeof(message), "RESULTAT COMBATTRE_CARTE\n%s\n", idCartePassee);
    send(clients[getIdActiveClientByIdJoueur(idClientGagnant)].socketClient, message, strlen(message), 0);
    
    return 0;
}