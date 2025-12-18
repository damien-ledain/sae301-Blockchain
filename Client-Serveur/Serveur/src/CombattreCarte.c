#include "../include/CombattreCarte.h"

int envoyerDemandeCombattreCarte(int idClient, int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));

    char idClient1[64];
    snprintf(idClient1, sizeof(idClient1), "%d", idClient);

    // Vérification si combat avec un bot
    if(getIdFreeBotByIdBot(atoi(idClient2)) != -1){
        bots[getIdFreeBotByIdBot(atoi(idClient2))].isOccupied = 1;
        bots[getIdFreeBotByIdBot(atoi(idClient2))].idOccupiedWithClient = atoi(idClient1);
        previentPourTousLesClientsUneDeconnexionClientDistant(atoi(idClient2));
        return 1;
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
    snprintf(message, sizeof(message), "DEMANDE COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int annulerDemandeCombattreCarte(int idClient, int client_socket){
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
    snprintf(message, sizeof(message), "ANNULER DEMANDE COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int refuserCombattreCarte(int client_socket){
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
    snprintf(message, sizeof(message), "REFUSER COMBATTRE_CARTE\n");
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int lancerCombattreCarte(int idClient, int client_socket){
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
    snprintf(message, sizeof(message), "LANCER COMBATTRE_CARTE\n%s\n", idClient1);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int attaqueCombattreCarte(int client_socket){
    // Récupération des données
    char idClient2[64];
    read_line(client_socket, idClient2, sizeof(idClient2));
    char idCarte1[64];
    read_line(client_socket, idCarte1, sizeof(idCarte1));
    char idCarte2[64];
    read_line(client_socket, idCarte2, sizeof(idCarte2));
    char degats[64];
    read_line(client_socket, degats, sizeof(degats));
    
    // Verification si le client est connecté
    if(getIdActiveClientByIdJoueur(atoi(idClient2)) == -1){
        printf("Le client %s distant n'est plus connecté\n", idClient2);
        return -1;
    }

    // Envoie au client 2
    char message[256];
    snprintf(message, sizeof(message), "ATTAQUE COMBATTRE_CARTE\n%s\n%s\n%s\n", idCarte1, idCarte2, degats);
    send(clients[getIdActiveClientByIdJoueur(atoi(idClient2))].socketClient, message, strlen(message), 0);
    
    return 0;
}

int resultatCombattreCarte(int client_socket){
    // Récupération des données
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

    // Récupère nom de la Carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCartePassee);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCartePassee = PQgetvalue(result, 0, 0);
    PQclear(result);

    // Création du bloc combattre carte
    char data[512];
    snprintf(data, sizeof(data), "COMBATTRE_CARTE%s%s%s%s%s%s%s%s%s%s", SEP, idClientDemandeur, SEP, idClientAccepteur, SEP, idCartePassee, SEP, nomCartePassee, SEP, isClientDemandeurAGagnee);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action combattre carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc combattreCarte inséré dans la BDD\n");

    // Ajout l'Action combattre carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "COMBATTRE_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientDemandeur), atoi(idClientAccepteur)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        free(esc);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    free(esc);
    printf("Action combattreCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc combattreCarte créé dans Blockchain\n");
    
    // Vérification si combat avec un bot
    printf("Détection avant ordi avec id : %s\n", idClientAccepteur);
    if(atoi(idClientAccepteur) < 20){
        printf("Détection combat ordi\n");
        if(idClientGagnant == atoi(idClientAccepteur)){ // L'ordi a gagné
            ajouterMainBot(idClientAccepteur, idCartePassee);
        } else{
            retirerMainBot(idClientAccepteur, idCartePassee);
            if(nombreCarteDansMainDansBDD(conn, idClientAccepteur) <= 0){
                pthread_mutex_unlock(&lock);
                debloquerCarteBot(idClientAccepteur, idClientAccepteur); // Donne une carte différente par rapport au bot
                pthread_mutex_lock(&lock);
            }
        }
        
        bots[getIdFreeBotByIdBot(atoi(idClientAccepteur))].isOccupied = 0;
        bots[getIdFreeBotByIdBot(atoi(idClientAccepteur))].idOccupiedWithClient = 0;
        previentPourTousLesClientsUneConnexionClientDistant(atoi(idClientAccepteur));
        printf("A bien prévenu\n");
        pthread_mutex_unlock(&lock);
        return 1;
    }
    
    // Le client s'est déconnecté et donc a perdu, on lui enlève la carte de sa main
    char idClientPerdantStr[64];
    snprintf(idClientPerdantStr, sizeof(idClientPerdantStr), "%d", idClientPerdant);
    retirerMainDansBDD(conn, idCartePassee, idClientPerdantStr);
    
    // Verification si le client est connecté 
    if(getIdActiveClientByIdJoueur(idClientGagnant) == -1){
        printf("Le client %d distant n'est plus connecté\n", idClientGagnant);
        pthread_mutex_unlock(&lock);
        return 3;
    }
    
    pthread_mutex_unlock(&lock);
    
    // Prévient le client gagnant de la carte qu'il a gagnée
    char message[256];
    snprintf(message, sizeof(message), "RESULTAT COMBATTRE_CARTE\n%s\n", idCartePassee);
    send(clients[getIdActiveClientByIdJoueur(idClientGagnant)].socketClient, message, strlen(message), 0);
    
    return 0;
}