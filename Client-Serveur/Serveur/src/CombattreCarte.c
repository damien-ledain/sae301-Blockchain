#include "../include/CombattreCarte.h"

int combattreCarte(int idClient, int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    printf("Données récupérées\n");
    

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }
    /*
    --- Logique du combat (demande de combat, combat, résulat)
    */

    char requeteAnnulerInsert[256];

    char client1Gagnant[6];
    snprintf(client1Gagnant, sizeof(client1Gagnant), "%s", "True"); // Change par rapport au résultat du combat

    char idCarteGagneePerdue[64] = "53"; // Change par rapport aux chois des clients de la carte à voler
    // Récupère nom de la Carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarteGagneePerdue);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarteGagneePerdue = PQgetvalue(result, 0, 0);
    PQclear(result);

    // Création du bloc combattre carte
    char data[256];
    snprintf(data, sizeof(data), "COMBATTRE_CARTE %s %s %s %s %s", idClient1, idClient2, idCarteGagneePerdue, nomCarteGagneePerdue, client1Gagnant);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action combattre carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc combattreCarte inséré dans la BDD\n");

    // Ajout l'Action combattre carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "COMBATTRE_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idClient1), atoi(idClient2)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action combattreCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc combattreCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK COMBATTRE_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}