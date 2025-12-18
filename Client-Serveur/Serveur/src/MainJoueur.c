#include "../include/MainJoueur.h"

int ajouterMain(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(ajouterMainDansBDD(conn, idCarte, idClientStr) < 0){
        printf("Erreur insertion MainJoueur dans BDD\n");
        return -1;
    }
    printf("MainJoueur inséré dans la BDD\n");
    
    // Prévient le client de la réussite
    char message[] = "OK AJOUTER_MAIN\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int retirerMain(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    int temp = retirerMainDansBDD(conn, idCarte, idClientStr);
    if(temp < 0){
        printf("%d", temp);
        printf("Erreur suppression MainJoueur dans BDD - Normal si Combat ou Echange\n");
        return -1;
    }
    printf("MainJoueur supprimée dans la BDD\n");
    
    // Prévient le client de la réussite
    char message[] = "OK RETIRER_MAIN\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}