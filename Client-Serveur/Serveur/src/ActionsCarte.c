#include "../include/ActionsCarte.h"

int creerCarte(int idClient, int client_socket){
    // Récupération des données de la Carte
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
    
    // Ajout de la Carte dans la BDD
    pthread_mutex_lock(&lock);
    // échapper les apostrophes du titre
    char *escTitre = malloc(strlen(titreCarte)*2 + 1);
    PQescapeStringConn(conn, escTitre, titreCarte, strlen(titreCarte), NULL);
    char *escDescription = malloc(strlen(descriptionCarte)*2 + 1);
    PQescapeStringConn(conn, escDescription, descriptionCarte, strlen(descriptionCarte), NULL);
    if(creerCarteDansBDD(conn, idLine, escTitre, atqLine, escDescription, pvLine, rareteCarte, idImageLine) < 0){
        //printf("Erreur insertion carte dans BDD\n");
        // Annule l'image>50
        if(atoi(idLine) > 50){ // Si image personnalisée insérée
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Carte insérée dans la BDD\n");

    // Création du bloc creer carte
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE%s%d%s%s%s%s",SEP, idClient, SEP, idLine, SEP, titreCarte);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action creer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        // Annule l'image>50 la carte
        if(atoi(idLine) > 50){ // Si image personnalisée insérée
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc creerCarte inséré dans la BDD\n");

    // Ajout l'Action creer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, idClient, idClient) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annule l'image>50, la carte et le bloc
        if(atoi(idLine) > 50){ // Si image personnalisée insérée
            snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Image WHERE id = %s;", idLine);
            requeteBDD(conn, requeteAnnulerInsert);
        }
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action creerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc creerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK CREER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;   
}

int debloquerCarte(int idClient, int client_socket){
    // Récupération des données
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientstr[64];
    snprintf(idClientstr, sizeof(idClientstr), "%d", idClient);

    // Récupération nom de la carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarteDebloquer = PQgetvalue(result, 0, 0);
    PQclear(result);

    char requeteAnnulerInsert[256];

    // Création du bloc debloquer carte
    char data[256];
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE%s%s%s%s%s%s", SEP, idClientstr, SEP, idCarte, SEP, nomCarteDebloquer);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action debloquer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc debloquerCarte inséré dans la BDD\n");

    // Ajout l'Action debloquer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action debloquerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc debloquerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK DEBLOQUER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}

int supprimerCarte(int idClient, int client_socket){
    // Récupération des données
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientstr[64];
    snprintf(idClientstr, sizeof(idClientstr), "%d", idClient);

    char requeteAnnulerInsert[256];

    // Récupération du nom de la carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte = PQgetvalue(result, 0, 0);
    PQclear(result);

    // Création du bloc supprimer carte
    char data[256];
    snprintf(data, sizeof(data), "SUPPRIMER_CARTE%s%s%s%s%s%s", SEP, idClientstr, SEP, idCarte, SEP, nomCarte);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);

    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action supprimer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc supprimerCarte inséré dans la BDD\n");

    // Ajout l'Action supprimer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "SUPPRIMER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action supprimerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc supprimerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK SUPPRIMER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}