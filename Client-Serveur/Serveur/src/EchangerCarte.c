// EchangerCarte.c
#include "../include/EchangerCarte.h"

/*
 * Function: envoyerDemandeEchangerCarte
 * -------------------------------------
 * Initiates a card trade request.
 * 1. Reads the trade details (cards involved, target player).
 * 2. Checks if the target is a Bot (redirects if true).
 * 3. Checks if the target Player is connected.
 * 4. Forwards the request to the target Player.
 *
 * idClient: The ID of the requester.
 * client_socket: The socket of the requester.
 *
 * returns: 0 on success (or bot redirection), -1 on error (target disconnected).
 */
int envoyerDemandeEchangerCarte(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idCarte1[64];
    read_line(client_socket, idCarte1, sizeof(idCarte1));
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char idCarte2[64];
    read_line(client_socket, idCarte2, sizeof(idCarte2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // --- Check if trading with a Bot ---
    if(getIdFreeBotByIdBot(atoi(idClient2)) != -1){
        // Delegate to bot trading logic
        echangerCarteBot(client_socket, idClient1, idCarte1, idClient2, idCarte2);
        return 0;
    }
    
    // --- Check if target client is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        
        // Notify requester that the trade failed due to disconnection
        char clientDeconnecte[] = "RESULTAT ECHANGER_CARTE\nfalse\nfalse\ntrue\n";
        send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);
        return -1;
    }

    // --- Send Request to Target Client ---
    char message[256];
    snprintf(message, sizeof(message), "DEMANDE ECHANGER_CARTE\n%s\n%s\n%s\n", idClient1, idCarte1, idCarte2);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: annulerDemandeEchangerCarte
 * -------------------------------------
 * Cancels a pending trade request.
 *
 * idClient: The ID of the client cancelling the trade.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 if the target is not connected.
 */
int annulerDemandeEchangerCarte(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // --- Check if target client is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Send Cancel Message to Target ---
    char message[256];
    snprintf(message, sizeof(message), "ANNULER DEMANDE ECHANGER_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: envoyerConsulteEchangerCarte
 * --------------------------------------
 * Notifies the other party that the user is currently viewing/consulting the trade offer.
 * This is used for real-time status updates in the UI.
 *
 * client_socket: The socket of the client consulting.
 *
 * returns: 0 on success, -1 if the target is not connected.
 */
int envoyerConsulteEchangerCarte(int client_socket){
    // --- Retrieve Data ---
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    // --- Check if target client is connected ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // --- Send Status Update to Target ---
    char message[256];
    snprintf(message, sizeof(message), "CONSULTE ECHANGER_CARTE\n");
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: reponseEchangerCarte
 * ------------------------------
 * Handles the final response to a trade (Accept or Refuse).
 * 1. Reads the response details.
 * 2. Notifies the requester of the result.
 * 3. If accepted:
 * - Retrieves card names from DB.
 * - Creates a Block representing the trade.
 * - Inserts Block and Action into DB (with rollback protection).
 * - Removes the traded cards from players' hands in DB.
 * - Updates local Blockchain.
 *
 * idClient: The ID of the client responding (Accepting/Refusing).
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 if refused or error.
 */
int reponseEchangerCarte(int idClient, int client_socket){
    // --- 1. Retrieve Response Data ---
    char idCarte1[64];
    read_line(client_socket, idCarte1, sizeof(idCarte1));
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char idCarte2[64];
    read_line(client_socket, idCarte2, sizeof(idCarte2));
    char reponseEchange[64];
    read_line(client_socket, reponseEchange, sizeof(reponseEchange));
    char isSurCarteInexistante[64];
    read_line(client_socket, isSurCarteInexistante, sizeof(isSurCarteInexistante));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // Log the decision
    if(strcmp(reponseEchange, "false") == 0){
        //printf("Le client %s refuse l'échange\n", idClient1);
    } else{
        //printf("Le client %s accepte l'échange\n", idClient1);
    }

    // --- 2. Notify the Requester (Client 2) ---
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        //printf("Le client %s distant n'est plus connecté\n", idClient2);
    } else{
        char resultatEchange[256];
        snprintf(resultatEchange, sizeof(resultatEchange), "RESULTAT ECHANGER_CARTE\n%s\n%s\nfalse\n", reponseEchange, isSurCarteInexistante);
        send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, resultatEchange, strlen(resultatEchange), 0);
    }

    // If trade refused, stop here.
    if(strcmp(reponseEchange, "false") == 0){
        return -1;
    }

    char requeteAnnulerInsert[256];

    // --- 3. Retrieve Card Names from DB ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte1);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte1 = PQgetvalue(result, 0, 0);

    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte2);
    result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte2 = PQgetvalue(result, 0, 0);
    PQclear(result);

    // --- 4. Create Blockchain Block ---
    char data[512];
    snprintf(data, sizeof(data), "ECHANGER_CARTE%s%s%s%s%s%s%s%s%s%s%s%s", SEP, idClient1, SEP, idCarte1, SEP, nomCarte1, SEP, idClient2, SEP, idCarte2, SEP, nomCarte2);
    
    // Escape special characters for SQL
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // --- 5. Insert Block into Database ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc echangerCarte inséré dans la BDD\n");

    // --- 6. Insert Action into Database ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClient1), atoi(idClient2)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete the block
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action echangerCarte insérée dans la BDD\n");

    // --- 7. Update Hands in Database ---
    // Remove the traded cards from their respective owners' hands
    retirerMainDansBDD(conn, idCarte1, idClient1);
    retirerMainDansBDD(conn, idCarte2, idClient2);

    // --- 8. Update Local Blockchain ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc echangerCarte créé dans Blockchain\n");
    
    pthread_mutex_unlock(&lock);
    
    return 0;
}