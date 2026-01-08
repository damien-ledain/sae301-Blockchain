// MainJoueur.c
#include "../include/MainJoueur.h"

/*
 * Function: ajouterMain
 * ---------------------
 * Adds a specific card to the connected client's hand (inventory).
 *
 * idClient: The ID of the client.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 on database error.
 */
int ajouterMain(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // --- Add to Hand in DB ---
    if(ajouterMainDansBDD(conn, idCarte, idClientStr) < 0){
        //printf("Erreur insertion MainJoueur dans BDD\n");
        return -1;
    }
    //printf("MainJoueur inséré dans la BDD\n");
    
    // --- Notify Client ---
    char message[] = "OK AJOUTER_MAIN\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

/*
 * Function: retirerMain
 * ---------------------
 * Removes a specific card from the connected client's hand.
 * This is typically called when a card is deleted, traded, or robed.
 *
 * idClient: The ID of the client.
 * client_socket: The socket of the client.
 *
 * returns: 0 on success, -1 if the card was not found or DB error.
 */
int retirerMain(int idClient, int client_socket){
    // --- Retrieve Data ---
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // --- Remove from Hand in DB ---
    int temp = retirerMainDansBDD(conn, idCarte, idClientStr);
    if(temp < 0){
        //printf("Erreur suppression MainJoueur dans BDD - Normal si Combat ou Echange\n");
        return -1;
    }
    //printf("MainJoueur supprimée dans la BDD\n");
    
    // --- Notify Client ---
    char message[] = "OK RETIRER_MAIN\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}