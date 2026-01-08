// ActionsCarte.c
#include "../include/ActionsCarte.h"

/*
 * Function: creerCarte
 * --------------------
 * Handles the creation of a new card initiated by a client.
 * 1. Receives card details from the client socket.
 * 2. Inserts the card into the database (handling custom images).
 * 3. Creates a blockchain block representing this action.
 * 4. Inserts the block and the action into the database.
 * 5. Updates the in-memory blockchain.
 *
 * Implements a rollback mechanism: if any step fails, previous DB insertions
 * are deleted to maintain data consistency.
 *
 * idClient: The ID of the client creating the card.
 * client_socket: The socket file descriptor for communication.
 *
 * returns: 0 on success, -1 on error.
 */
int creerCarte(int idClient, int client_socket){
    // --- 1. Retrieve Card Data from Client ---
    char idLine[64];
    read_line(client_socket, idLine, sizeof(idLine));
    char titreCarte[64];
    read_line(client_socket, titreCarte, sizeof(titreCarte));
    char pvLine[64];
    read_line(client_socket, pvLine, sizeof(pvLine));
    char atqLine[64];
    read_line(client_socket, atqLine, sizeof(atqLine));
    char idImageLine[64];
    read_line(client_socket, idImageLine, sizeof(idImageLine));
    char rareteCarte[64];
    read_line(client_socket, rareteCarte, sizeof(rareteCarte));
    char descriptionCarte[512];
    read_line(client_socket, descriptionCarte, sizeof(descriptionCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    char requeteAnnulerInsert[256];
    
    // --- 2. Insert Card into Database ---
    pthread_mutex_lock(&lock);

    // Escape special characters (apostrophes) for SQL safety
    char *escTitre = malloc(strlen(titreCarte)*2 + 1);
    PQescapeStringConn(conn, escTitre, titreCarte, strlen(titreCarte), NULL);

    char *escDescription = malloc(strlen(descriptionCarte)*2 + 1);
    PQescapeStringConn(conn, escDescription, descriptionCarte, strlen(descriptionCarte), NULL);
    
    if(creerCarteDansBDD(conn, idLine, escTitre, atqLine, escDescription, pvLine, rareteCarte, idImageLine) < 0){
        //printf("Erreur insertion carte dans BDD\n");
        // ROLLBACK: If Card insertion fails
        // If a custom image (ID > 50) was uploaded, delete it to clean up
        if(atoi(idLine) > 50){
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        
        free(escTitre);
        free(escDescription);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    free(escTitre);
    free(escDescription);
    //printf("Carte insérée dans la BDD\n");

    // --- 3. Create Blockchain Block ---
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE%s%d%s%s%s%s",SEP, idClient, SEP, idLine, SEP, titreCarte);
    
    // Escape data for SQL storage
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // --- 4. Insert Block into Database ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        // ROLLBACK: If Block insertion fails
        // Delete custom image (if any) and the Card previously inserted
        if(atoi(idLine) > 50){
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc creerCarte inséré dans la BDD\n");

    // --- 5. Insert Action into Database ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, idClient, idClient) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: If Action insertion fails
        // Delete everything: Custom image, Card, and the Block
        if(atoi(idLine) > 50){
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action creerCarte insérée dans la BDD\n");

    // --- 6. Update Local Blockchain & Finish ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc creerCarte créé dans Blockchain\n");

    free(esc);
    pthread_mutex_unlock(&lock);

    // Notify client of success
    char message[] = "OK CREER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;   
}

/*
 * Function: debloquerCarte
 * ------------------------
 * Records the unlocking of a card by a client in the blockchain and DB.
 *
 * idClient: The ID of the client.
 * client_socket: The socket file descriptor.
 *
 * returns: 0 on success, -1 on error.
 */
int debloquerCarte(int idClient, int client_socket){
    // --- 1. Retrieve Data ---
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientstr[64];
    snprintf(idClientstr, sizeof(idClientstr), "%d", idClient);

    // --- 2. Get Card Name from DB ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarteDebloquer = PQgetvalue(result, 0, 0);

    char requeteAnnulerInsert[256];

    // --- 3. Create Blockchain Block ---
    char data[256];
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE%s%s%s%s%s%s", SEP, idClientstr, SEP, idCarte, SEP, nomCarteDebloquer);
    
    // Clear result after using the value
    PQclear(result);
    
    // Escape data for SQL storage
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
    //printf("Bloc debloquerCarte inséré dans la BDD\n");

    // --- 5. Insert Action into Database ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete the block created
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action debloquerCarte insérée dans la BDD\n");

    // --- 6. Update Local Blockchain & Finish ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc debloquerCarte créé dans Blockchain\n");

    pthread_mutex_unlock(&lock);
    free(esc);

    // Notify client of success
    char message[] = "OK DEBLOQUER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}

/*
 * Function: supprimerCarte
 * ------------------------
 * Records the deletion of a card by a client in the blockchain and DB.
 *
 * idClient: The ID of the client.
 * client_socket: The socket file descriptor.
 *
 * returns: 0 on success, -1 on error.
 */
int supprimerCarte(int idClient, int client_socket){
    // --- 1. Retrieve Data ---
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientstr[64];
    snprintf(idClientstr, sizeof(idClientstr), "%d", idClient);

    char requeteAnnulerInsert[256];

    // --- 2. Get Card Name from DB ---
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte = PQgetvalue(result, 0, 0);
    PQclear(result);

    // --- 3. Create Blockchain Block ---
    char data[256];
    snprintf(data, sizeof(data), "SUPPRIMER_CARTE%s%s%s%s%s%s", SEP, idClientstr, SEP, idCarte, SEP, nomCarte);
    
    // Escape data for SQL storage
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // --- 4. Insert Block into Database ---
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc supprimerCarte inséré dans la BDD\n");

    // --- 5. Insert Action into Database ---
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "SUPPRIMER_CARTE");

    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // ROLLBACK: Delete the block created
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);

        free(newBlock);
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action supprimerCarte insérée dans la BDD\n");

    // --- 6. Update Local Blockchain & Finish ---
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc supprimerCarte créé dans Blockchain\n");

    pthread_mutex_unlock(&lock);
    free(esc);

    // Notify client of success
    char message[] = "OK SUPPRIMER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}