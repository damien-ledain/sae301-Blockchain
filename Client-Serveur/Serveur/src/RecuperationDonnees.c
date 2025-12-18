#include "../include/RecuperationDonnees.h"
#include "../include/Serveur.h"

int getFreeIdCarte(int client_socket){
    int freeIdCarte;

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Récupérer l'id le plus haut
    if(freeIdCarte < 50) freeIdCarte = 50;
    freeIdCarte++; // Utiliser l'id suivant non utilisé
    
    // Prévient le client de la réussite et envoie les données du Joueur
    char message[64];
    snprintf(message, sizeof(message), "RETURN GET_FREE_ID_CARTE\n%d\n", freeIdCarte);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

int getClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_joueur, nom, est_bot, idcartepref, idimageprofil FROM Joueur WHERE id_joueur = %s;", idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    if(PQntuples(result) != 1){ // Si aucun joueur trouvé
        PQclear(result);
        pthread_mutex_unlock(&lock);
        return -1;
    }
    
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
    
    
    // Prévient le client de la réussite et envoie les données du Joueur
    char message[512];
    snprintf(message, sizeof(message), "RETURN GET_CLIENT\n%s\n%s\n%s\n%s\n%s\n", idJoueur, nom, estBot, idCartePref, idImageProfil);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

int getCarte(int client_socket){
    char idCarte2Get[64];
    read_line(client_socket, idCarte2Get, sizeof(idCarte2Get));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Carte WHERE id_carte = '%s';", idCarte2Get);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    if(PQntuples(result) != 1){ // Si aucune carte trouvée
        PQclear(result);
        return -1;
    }
    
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
    
    
    // Prévient le client de la réussite et envoie les données du Joueur
    char message[2048];
    snprintf(message, sizeof(message), "RETURN GET_CARTE\n%s\n%s\n%s\n%s\n%s\n%s\n%s\n", idCarte, titre, atq, description, pv, rarete, idImage);
    send(client_socket, message, strlen(message), 0);
    
    PQclear(result);
    pthread_mutex_unlock(&lock);
    return 0;
}

int getIdActiveClient(int client_socket){
    // Calcul le nombre de client connecté à leur compte (actif)
    int nbClientActif = 0;
    for(int i = 0; i<nbClients; i++){
        if(clients[i].isConnected == 1){
            nbClientActif++;
        }
    }
    // Donne le nombre de clients actifs
    char message[512];
    snprintf(message, sizeof(message), "RETURN GET_ID_ACTIVE_CLIENT\n%d\n", nbClientActif);
    // Remplie le message des id des clients actifs 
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

int getIdCarteDansMain(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM MainJoueur WHERE id_joueur = %s;", idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    
    int nbCarteDansMain = PQntuples(result);
    
    // Donne le nombre de clients actifs
    char message[128];
    snprintf(message, sizeof(message), "RETURN GET_ID_MAIN_CLIENT\n%d\n", nbCarteDansMain);
    // Remplie le message des id des carte dans la main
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

int recupererActionClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    // Demande à la BDD les id des bloc Action qui concerne le client
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_bloc FROM Action WHERE joueur_source = %s OR joueur_cible = %s;", idClient, idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    // Récupère le nombre de bloc d'action et leur id
    int nbActionClient = PQntuples(result);
    int listIdBlocActionClient[1024];
    int indListIdBlocActionClient = 0;
    for(int i = 0; i < nbActionClient; i++){
        listIdBlocActionClient[i] = atoi(PQgetvalue(result, i, 0));
    }

    PQclear(result);
    pthread_mutex_unlock(&lock);
    result = NULL;

    // Envoie le nombre d'action du client
    char messageNbrActionClient[128];
    snprintf(messageNbrActionClient, sizeof(messageNbrActionClient), "RETURN NBR_ACTION_CLIENT\n%d\n", nbActionClient);
    send(client_socket, messageNbrActionClient, strlen(messageNbrActionClient), 0);
    // Variable pour parcourir la chaine de caractère data
    char *saveptr = NULL;
    char data[256];
    char *typeAction;
    // Parcours la Blockchain et envoie chaque Action au client
    char message[512];
    Block *currentBlock = bc->head;
    while(currentBlock != NULL){
        if(indListIdBlocActionClient == nbActionClient) break; // Si on a parcouru toutes les actions du client

        // C'est un bloc qui concerne le client
        if(currentBlock->index == listIdBlocActionClient[indListIdBlocActionClient]){
            saveptr = NULL;
            snprintf(data, sizeof(data), "%s", currentBlock->data);

            typeAction = strtok_r(data, SEP, &saveptr); // Type Action
            if(strcmp(typeAction, "CREER_CARTE") == 0 || strcmp(typeAction, "DEBLOQUER_CARTE") == 0 || strcmp(typeAction, "SUPPRIMER_CARTE") == 0){
                strtok_r(NULL, SEP, &saveptr); // Saute l'id du Joueur
                
                char *idCarte = strtok_r(NULL, SEP, &saveptr);
                char *nomCarte = strtok_r(NULL, SEP, &saveptr);

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, nomCarte, idCarte);
                send(client_socket, message, strlen(message), 0);
            }
            if(strcmp(typeAction, "COMBATTRE_CARTE") == 0){
                char *idClientDemandeCombat = strtok_r(NULL, SEP, &saveptr);
                int isClient1DemandeCombat = 1;
                char *idClient2;
                char idClient2_buf[64];  // buffer si nécessaire
                if(strcmp(idClientDemandeCombat, idClient) == 0){ // Le client1 a demandé le combat
                    idClient2 = strtok_r(NULL, SEP, &saveptr);
                }else{
                    strcpy(idClient2_buf, idClientDemandeCombat); // Evite erreur segmentation avec le buffer
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, SEP, &saveptr); // Saute l'id du client1
                    isClient1DemandeCombat = 0;
                }

                char *nomClient2;
                snprintf(requete, sizeof(requete), "SELECT nom FROM Joueur WHERE id_joueur = %s;", idClient2);
                result = requeteBDDReturnPGresult(conn, requete);
                nomClient2 = PQgetvalue(result, 0, 0);

                char *idCarteVolee = strtok_r(NULL, SEP, &saveptr);
                char *nomCarteVolee = strtok_r(NULL, SEP, &saveptr);

                char *resultatCombat = strtok_r(NULL, SEP, &saveptr);
                if(isClient1DemandeCombat == 0){ // Si c'est le client2 qui a demandé le combat
                    // Changer le resultat du combat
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
            if(strcmp(typeAction, "ECHANGER_CARTE") == 0){
                char *idClientDemandeEchange = strtok_r(NULL, SEP, &saveptr);
                char *idClient2;
                char idClient2_buf[64];  // buffer si nécessaire
                char *idCarteEchangee;
                char *nomCarteEchangee;
                char *idCarteRecu;
                char *nomCarteRecu;
                if(strcmp(idClientDemandeEchange, idClient) == 0){ // Le client1 a demandé l'echange
                    idCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    nomCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    idClient2 = strtok_r(NULL, SEP, &saveptr);
                    idCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    nomCarteRecu = strtok_r(NULL, SEP, &saveptr);
                }else{
                    idCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    nomCarteRecu = strtok_r(NULL, SEP, &saveptr);
                    strcpy(idClient2_buf, idClientDemandeEchange); // Evite erreur segmentation avec le buffer
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, SEP, &saveptr); // Saute l'id du client1
                    idCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                    nomCarteEchangee = strtok_r(NULL, SEP, &saveptr);
                }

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

            indListIdBlocActionClient++; // Passer à l'id bloc action suivant
        }
        // Passer au bloc suivant
        currentBlock = currentBlock->next;
    }

    PQclear(result);
    return 0;
}

int getIdFreeBot(int client_socket){
    // Calcul le nombre de bot libre (non occupé dans un combat)
    int nbBotLibre = 0;
    for(int i = 0; i<nbBots; i++){
        if(bots[i].isOccupied == 0){
            nbBotLibre++;
        }
    }
    // Donne le nombre de bot libre
    char message[128];
    snprintf(message, sizeof(message), "RETURN GET_ID_FREE_BOT\n%d\n", nbBotLibre);
    // Remplie le message des id des clients actifs 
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