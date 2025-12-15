#include "../include/EchangerCarte.h"

int envoyerDemandeEchangerCarte(int idClient, int client_socket){
    // Récupération des données
    char idCarte1[64];
    read_line(client_socket, idCarte1, sizeof(idCarte1));
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char idCarte2[64];
    read_line(client_socket, idCarte2, sizeof(idCarte2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // Vérification si echange avec un bot
    if(getIdFreeBotByIdBot(atoi(idClient2)) != -1){
        echangerCarteBot(client_socket, idClient1, idCarte1, idClient2, idCarte2);
        return 0;
    }
    
    // Verification si le client est connecté
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        char clientDeconnecte[] = "RESULTAT ECHANGER_CARTE\nfalse\nfalse\ntrue\n";
        send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);
        return -1;
    }

    // Envoie de la demande au client 2
    char message[256];
    snprintf(message, sizeof(message), "DEMANDE ECHANGER_CARTE\n%s\n%s\n%s\n", idClient1, idCarte1, idCarte2);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int annulerDemandeEchangerCarte(int idClient, int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // Envoie au client 2
    char message[256];
    snprintf(message, sizeof(message), "ANNULER DEMANDE ECHANGER_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int demanderSiClientEnAttenteEchangerCarte(int idClient, int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        // Envoyer au client 1 false
        char message[256];
        snprintf(message, sizeof(message), "REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE\n%s\n", "false");
        send(client_socket, message, strlen(message), 0);
        return -1;
    }

    // Envoie au client 2
    char message[256];
    snprintf(message, sizeof(message), "DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int reponseSiClientEnAttenteEchangerCarte(int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char reponse[64];
    read_line(client_socket, reponse, sizeof(reponse));

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // Envoie au client 2
    char message[256];
    snprintf(message, sizeof(message), "REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE\n%s\n", reponse);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int envoyerConsulteEchangerCarte(int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // Envoie au client 2
    char message[256];
    snprintf(message, sizeof(message), "CONSULTE ECHANGER_CARTE\n");
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int reponseEchangerCarte(int idClient, int client_socket){
    // Récupération des données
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

    // Affichage sur serveur
    if(strcmp(reponseEchange, "false") == 0){
        printf("Le client %s refuse l'échange\n", idClient2);
    } else{
        printf("Le client %s accepte l'échange\n", idClient2);
    }

    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
    } else{
        // Envoyé le résultat à client 2
        char clientDeconnecte[256];
        snprintf(clientDeconnecte, sizeof(clientDeconnecte), "RESULTAT ECHANGER_CARTE\n%s\n%s\nfalse\n", reponseEchange, isSurCarteInexistante);
        send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);
    }

    // Création de l'action dans la BDD et Blockchain annulée
    // Si le client refuse l'échange
    if(strcmp(reponseEchange, "false") == 0){
        return -1;
    }

    char requeteAnnulerInsert[256];

    // Récupération nom des cartes
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte1);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte1 = PQgetvalue(result, 0, 0);
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte2);
    result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte2 = PQgetvalue(result, 0, 0);
    PQclear(result);

    // Création du bloc échanger carte
    char data[512];
    snprintf(data, sizeof(data), "ECHANGER_CARTE%s%s%s%s%s%s%s%s%s%s%s%s", SEP, idClient1, SEP, idCarte1, SEP, nomCarte1, SEP, idClient2, SEP, idCarte2, SEP, nomCarte2);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action echanger carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc echangerCarte inséré dans la BDD\n");

    // Ajout l'Action echanger carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClient1), atoi(idClient2)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action echangerCarte insérée dans la BDD\n");

    // Retire de la main les carte de chaque joueurs
    retirerMainDansBDD(conn, idCarte1, idClient1);
    retirerMainDansBDD(conn, idCarte2, idClient2);

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc echangerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    
    return 0;
}