// Thread.c
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/socket.h>

#include "../include/Serveur.h"
#include "../include/Thread.h"
#include "../include/Blockchain.h"
#include "../include/BDD.h"

// Déclaration fonctions
void affichageDesThreads();

// Fonction générique de création de threads
pthread_t creerThread(void* (*fonction)(void*), void* arg) {
    pthread_t tid;
    pthread_create(&tid, NULL, fonction, arg);
    pthread_detach(tid);
    return tid;
}

// Lit une ligne depuis le socket, jusqu'à '\n', supprime '\r' si présent
int read_line(int sock, char* buf, int maxlen) {
    int i = 0;
    char c;
    while (i < maxlen - 1) {
        int r = read(sock, &c, 1);
        if (r <= 0) return 0; // déconnexion ou erreur
        if (c == '\n') break;
        buf[i++] = c;
    }
    buf[i] = 0;
    int len = strlen(buf);
    if (len > 0 && buf[len-1] == '\r') buf[len-1] = 0;
    return 1; // succès
}

// Détecter Image + envoie
int traiter_Image(int client_socket) {
    char line[1024];
    
    // Lire l'identifiant de l'image
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    int idImage = atoi(line);

    // Lire le nom du fichier
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    char fileName[256];
    strncpy(fileName, line, sizeof(fileName));

    // Lire la taille du fichier
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    long fileSize = atol(line);
    
    printf("ID de l'image : %d\n", idImage);
    printf("Nom fichier : %s\n", fileName);
    printf("Taille fichier : %ld\n", fileSize);

    // Allouer mémoire pour le binaire
    unsigned char *fileData = malloc(fileSize);
    if (!fileData) {
        printf("Erreur allocation mémoire\n");
        return -1;
    }

    // Lire tous les octets du fichier
    long totalRead = 0;
    while (totalRead < fileSize) {
        int r = read(client_socket, fileData + totalRead, fileSize - totalRead);
        if (r <= 0) {
            printf("Erreur lecture fichier\n");
            free(fileData);
            return -1;
        }
        totalRead += r;
    }

    printf("ID : %d Image reçue: %s (%ld octets)\n", idImage, fileName, fileSize);

    // Ici tu peux faire l'INSERT BYTEA avec fileName et fileData
    if(insererImageBDD(conn, idImage, fileName, fileSize, fileData) < 0){
        char err[] = "Erreur insertion image\n";
        send(client_socket, err, strlen(err), 0);
    }
    else{
        char message[] = "Image insérée avec succès !\n";
        send(client_socket, message, strlen(message), 0);
    }

    free(fileData);
    return 0;
}

// Récupérer image de BDD + envoyer au client
int recuperer_envoie_Image(int client_socket, int imageId) {
    char *nom = NULL;
    long taille = 0;
    unsigned char *data = NULL;

    if (recuperer_image(conn, imageId, &nom, &taille, &data) == 0) {
        printf("ID : %d \nImage récupérée : %s (%ld octets)\n", imageId, nom, taille);

        // Créer un buffer pour envoyer entêtes + saut de ligne
        char header[512];
        int header_len;
        // Si image est Originale ou Personnalisee
        if(imageId <= 50){ // Image Originale
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE ORIGINALE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        else{ // Image Personnalisee
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE PERSONNALISEE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        

        // Envoi du header en une seule fois
        if (send(client_socket, header, header_len, 0) != header_len) {
            printf("Erreur en envoyant le header\n");
            free(data);
            return -1;
        }

        // Envoi du binaire
        long total_sent = 0;
        while (total_sent < taille) {
            int chunk = (taille - total_sent) > 4096 ? 4096 : (taille - total_sent);
            int sent = send(client_socket, data + total_sent, chunk, 0);
            if (sent <= 0) {
                printf("Erreur lors de l'envoi du binaire\n");
                free(data);
                return -1;
            }
            total_sent += sent;
        }

        printf("Image envoyée avec succès (%ld octets)\n", total_sent);
        free(data);
        return 0;
    } else {
        const char *msg = "Image non récupérée...\n";
        send(client_socket, msg, strlen(msg), 0);
        return -1;
    }
}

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
    char descriptionCarte[64];
    read_line(client_socket, descriptionCarte, sizeof(descriptionCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    char requeteAnnulerInsert[256];
    
    // Ajout de la Carte dans la BDD
    pthread_mutex_lock(&lock);
    if(creerCarteDansBDD(conn, idLine, titreCarte, atqLine, descriptionCarte, pvLine, rareteCarte, idImageLine) < 0){
        printf("Erreur insertion carte dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Carte insérée dans la BDD\n");

    // Création du bloc creer carte
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE %d %s %s", idClient, idLine, titreCarte);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action creer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        // Annule la carte
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc creerCarte inséré dans la BDD\n");

    // Ajout l'Action creer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, idClient, idClient) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annule la carte et le bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idLine);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action creerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc creerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK CREER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}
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
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE %s %s %s", idClientstr, idCarte, nomCarteDebloquer);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action debloquer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc debloquerCarte inséré dans la BDD\n");

    // Ajout l'Action debloquer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action debloquerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc debloquerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK DEBLOQUER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}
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
    snprintf(data, sizeof(data), "ECHANGER_CARTE %s %s %s %s %s %s", idClient1, idCarte1, nomCarte1, idClient2, idCarte2, nomCarte2);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action echanger carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc echangerCarte inséré dans la BDD\n");

    // Ajout l'Action echanger carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idClient1), atoi(idClient2)) < 0){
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
    snprintf(data, sizeof(data), "SUPPRIMER_CARTE %s %s %s", idClientstr, idCarte, nomCarte);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action supprimer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc supprimerCarte inséré dans la BDD\n");

    // Ajout l'Action supprimer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "SUPPRIMER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idClientstr), atoi(idClientstr)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action supprimerCarte insérée dans la BDD\n");

    if(retirerMainDansBDD(conn, idCarte, idClientstr) == 0){
        printf("Suppression de la carte dans la main du Joueur dans la BDD\n");
    }

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc supprimerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite
    char message[] = "OK SUPPRIMER_CARTE\n";
    send(client_socket, message, strlen(message), 0);
    
    return 0;
}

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
    if(retirerMainDansBDD(conn, idCarte, idClientStr) < 0){
        printf("Erreur suppression MainJoueur dans BDD\n");
        return -1;
    }
    printf("MainJoueur supprimée dans la BDD\n");
    
    // Prévient le client de la réussite
    char message[] = "OK RETIRER_MAIN\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int inscriptionClient(int client_socket){
    // Récupération des données de l'inscription
    char nomClient[50];
    read_line(client_socket, nomClient, sizeof(nomClient));
    char idClient[50];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[255];
    read_line(client_socket, mdpClient, sizeof(mdpClient));
    char estBot[6];
    read_line(client_socket, estBot, sizeof(estBot));

    // Vérifie si l'identifiant unique n'existe pas déjà
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s';", idClient);

    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    if(PQntuples(result) > 0){
        printf("Identifiant déjà utilisé\n");
        PQclear(result);
        return -2;
    }
    PQclear(result);


    // Ajout du Joueur dans la BDD
    if(ajouterJoueurDansBDD(conn, nomClient, idClient, mdpClient, estBot) < 0){
        printf("Erreur insertion joueur dans BDD\n");
        return -1;
    }
    printf("Joueur inséré dans la BDD\n");
    
    // Prévient le client de la réussite
    char message[] = "OK INSCRIPTION_CLIENT\n";
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int modifierNom(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char nom[64];
    read_line(client_socket, nom, sizeof(nom));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierNomDansBDD(conn, idClientStr, nom) < 0){
        printf("Erreur modification Nom dans BDD\n");
        return -1;
    }
    printf("Nom modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie son nouveau nom
    char message[256];
    snprintf(message, sizeof(message), "OK NOM_CLIENT\n%s\n", nom);
    send(client_socket, message, strlen(message), 0);
    return 0;
}
int modifierCartePref(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idCarte[64];
    read_line(client_socket, idCarte, sizeof(idCarte));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierCartePrefDansBDD(conn, idClientStr, idCarte) < 0){
        printf("Erreur modification Carte Pref dans BDD\n");
        return -1;
    }
    printf("Carte Pref modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie sa nouvelle carte pref
    char message[256];
    snprintf(message, sizeof(message), "OK CARTE_PREF\n%s\n", idCarte);
    send(client_socket, message, strlen(message), 0);
    return 0;
}
int modifierImageProfil(int idClient, int client_socket){
    // Récupération des données de l'inscription
    char idImage[64];
    read_line(client_socket, idImage, sizeof(idImage));

    char idClientStr[64];
    snprintf(idClientStr, sizeof(idClientStr), "%d", idClient);

    // Ajout du Joueur dans la BDD
    if(modifierImageProfilDansBDD(conn, idClientStr, idImage) < 0){
        printf("Erreur modification Image Profil dans BDD\n");
        return -1;
    }
    printf("Image Profil modifié dans la BDD\n");
    
    // Prévient le client de la réussite et envoie sa nouvelle image de profil
    char message[256];
    snprintf(message, sizeof(message), "OK IMAGE_PROFIL\n%s\n", idImage);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int connexionClient(int *myId, int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));
    char mdpClient[64];
    read_line(client_socket, mdpClient, sizeof(mdpClient));

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Joueur WHERE id_user = '%s' AND mot_de_passe = '%s';", idClient, mdpClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) < 1){
        printf("Joueur introuvable dans la BDD\n");
        return -1;
    }
    if(PQntuples(result) > 1){
        printf("Trop de joueur trouvé dans la BDD\n");
        return -1;
    }

    // Récupération des données du Joueur trouvé
    char idJoueur[64];
    snprintf(idJoueur, sizeof(idJoueur), "%s", PQgetvalue(result, 0, 0));
    char nom[64];
    snprintf(nom, sizeof(nom), "%s", PQgetvalue(result, 0, 1));
    char id_user[64];
    snprintf(id_user, sizeof(id_user), "%s", PQgetvalue(result, 0, 2));
    char mot_de_passe[64];
    snprintf(mot_de_passe, sizeof(mot_de_passe), "%s", PQgetvalue(result, 0, 3));
    char est_bot[64];
    snprintf(est_bot, sizeof(est_bot), "%s", PQgetvalue(result, 0, 4));
    char cartePref[64];
    snprintf(cartePref, sizeof(cartePref), "%s", PQgetvalue(result, 0, 5));
    char imageProfil[64];
    snprintf(imageProfil, sizeof(imageProfil), "%s", PQgetvalue(result, 0, 6));

    if(strcmp(est_bot, "t") == 0){
        printf("Impossible de se connecter à un compte d'un ordinateur\n");
        return -1;
    }

    //Changement de l'id du client dans le serveur
    pthread_mutex_lock(&lock);
    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 1;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = atoi(idJoueur);
    pthread_mutex_unlock(&lock);
    *myId = atoi(idJoueur);

    // Prévient le client de la réussite et envoie les données du Joueur
    char message[512];
    snprintf(message, sizeof(message), "OK CONNEXION_CLIENT\n%s\n%s\n%s\n%s\n%s\n%s\n%s\ntrue\n",
                                        idJoueur, nom, id_user, mot_de_passe, est_bot, cartePref, imageProfil);
    send(client_socket, message, strlen(message), 0);
    return 0;
}
int deconnexionClient(int *myId, int client_socket){
    //Changement de l'id du client dans le serveur
    int freeId = get_free_id();
    pthread_mutex_lock(&lock);
    clients[getIdActiveClientByIdJoueur(*myId)].isConnected = 0;
    clients[getIdActiveClientByIdJoueur(*myId)].idClient = freeId;
    pthread_mutex_unlock(&lock);
    *myId = freeId;

    // Prévient le client de la réussite et envoie les données du Joueur
    char message[64];
    snprintf(message, sizeof(message), "OK DECONNEXION_CLIENT\n%d\n", freeId);
    send(client_socket, message, strlen(message), 0);
    return 0;
}

int getFreeIdCarte(int client_socket){
    int freeIdCarte;

    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Récupérer l'id le plus haut
    if(freeIdCarte < 50) freeIdCarte = 50;
    freeIdCarte++; // Utiliser l'id suivant non utilisé
    pthread_mutex_unlock(&lock);

    // Prévient le client de la réussite et envoie les données du Joueur
    char message[64];
    snprintf(message, sizeof(message), "RETURN GET_FREE_ID_CARTE\n%d\n", freeIdCarte);
    send(client_socket, message, strlen(message), 0);
    return 0;
}
int getClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_joueur, nom, est_bot, idcartepref, idimageprofil FROM Joueur WHERE id_joueur = %s;", idClient);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){ // Si aucun joueur trouvé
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
    return 0;
}
int getCarte(int client_socket){
    char idCarte2Get[64];
    read_line(client_socket, idCarte2Get, sizeof(idCarte2Get));

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Carte WHERE id_carte = '%s';", idCarte2Get);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){ // Si aucune carte trouvée
        return -1;
    }

    char idCarte[64];
    snprintf(idCarte, sizeof(idCarte), "%s", PQgetvalue(result, 0, 0));
    char titre[64];
    snprintf(titre, sizeof(titre), "%s", PQgetvalue(result, 0, 1));
    char atq[64];
    snprintf(atq, sizeof(atq), "%s", PQgetvalue(result, 0, 2));
    char description[64];
    snprintf(description, sizeof(description), "%s", PQgetvalue(result, 0, 3));
    char pv[64];
    snprintf(pv, sizeof(pv), "%s", PQgetvalue(result, 0, 4));
    char rarete[64];
    snprintf(rarete, sizeof(rarete), "%s", PQgetvalue(result, 0, 5));
    char idImage[64];
    snprintf(idImage, sizeof(idImage), "%s", PQgetvalue(result, 0, 6));
    

    // Prévient le client de la réussite et envoie les données du Joueur
    char message[1024];
    snprintf(message, sizeof(message), "RETURN GET_CARTE\n%s\n%s\n%s\n%s\n%s\n%s\n%s\n", idCarte, titre, atq, description, pv, rarete, idImage);
    send(client_socket, message, strlen(message), 0);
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
    char message[128];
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
    return 0;
}
int recupererActionClient(int client_socket){
    char idClient[64];
    read_line(client_socket, idClient, sizeof(idClient));

    // Demande à la BDD les id des bloc Action qui concerne le client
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
            strcpy(data, currentBlock->data);

            typeAction = strtok_r(data, " ", &saveptr); // Type Action
            if(strcmp(typeAction, "CREER_CARTE") == 0 || strcmp(typeAction, "DEBLOQUER_CARTE") == 0 || strcmp(typeAction, "SUPPRIMER_CARTE") == 0){
                strtok_r(NULL, " ", &saveptr); // Saute l'id du Joueur
                
                char *idCarte = strtok_r(NULL, " ", &saveptr);
                char *nomCarte = strtok_r(NULL, " ", &saveptr);

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, nomCarte, idCarte);
                send(client_socket, message, strlen(message), 0);
            }
            if(strcmp(typeAction, "COMBATTRE_CARTE") == 0){
                char *idClientDemandeCombat = strtok_r(NULL, " ", &saveptr);
                int isClient1DemandeCombat = 1;
                char *idClient2;
                char idClient2_buf[64];  // buffer si nécessaire
                if(strcmp(idClientDemandeCombat, idClient) == 0){ // Le client1 a demandé le combat
                    idClient2 = strtok_r(NULL, " ", &saveptr);
                }else{
                    strcpy(idClient2_buf, idClientDemandeCombat); // Evite erreur segmentation avec le buffer
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, " ", &saveptr); // Saute l'id du client1
                    isClient1DemandeCombat = 0;
                }

                char *nomClient2;
                snprintf(requete, sizeof(requete), "SELECT nom FROM Joueur WHERE id_joueur = %s;", idClient2);
                result = requeteBDDReturnPGresult(conn, requete);
                nomClient2 = PQgetvalue(result, 0, 0);

                char *idCarteVolee = strtok_r(NULL, " ", &saveptr);
                char *nomCarteVolee = strtok_r(NULL, " ", &saveptr);

                char *resultatCombat = strtok_r(NULL, " ", &saveptr);
                if(isClient1DemandeCombat == 0){ // Si c'est le client2 qui a demandé le combat
                    // Changer le resultat du combat
                    if(strcmp(resultatCombat, "True") == 0){
                        resultatCombat = "False";
                    }else{
                        resultatCombat = "True";
                    }
                }

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n%s\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, resultatCombat, idClient2, nomClient2, idCarteVolee, nomCarteVolee);
                send(client_socket, message, strlen(message), 0);
            }
            if(strcmp(typeAction, "ECHANGER_CARTE") == 0){
                char *idClientDemandeEchange = strtok_r(NULL, " ", &saveptr);
                char *idClient2;
                char idClient2_buf[64];  // buffer si nécessaire
                char *idCarteEchangee;
                char *nomCarteEchangee;
                char *idCarteRecu;
                char *nomCarteRecu;
                if(strcmp(idClientDemandeEchange, idClient) == 0){ // Le client1 a demandé l'echange
                    idCarteEchangee = strtok_r(NULL, " ", &saveptr);
                    nomCarteEchangee = strtok_r(NULL, " ", &saveptr);
                    idClient2 = strtok_r(NULL, " ", &saveptr);
                    idCarteRecu = strtok_r(NULL, " ", &saveptr);
                    nomCarteRecu = strtok_r(NULL, " ", &saveptr);
                }else{
                    idCarteRecu = strtok_r(NULL, " ", &saveptr);
                    nomCarteRecu = strtok_r(NULL, " ", &saveptr);
                    strcpy(idClient2_buf, idClientDemandeEchange); // Evite erreur segmentation avec le buffer
                    idClient2 = idClient2_buf;
                    strtok_r(NULL, " ", &saveptr); // Saute l'id du client1
                    idCarteEchangee = strtok_r(NULL, " ", &saveptr);
                    nomCarteEchangee = strtok_r(NULL, " ", &saveptr);
                }

                char *nomClient2;
                snprintf(requete, sizeof(requete), "SELECT nom FROM Joueur WHERE id_joueur = %s;", idClient2);
                result = requeteBDDReturnPGresult(conn, requete);
                nomClient2 = PQgetvalue(result, 0, 0);

                snprintf(message, sizeof(message), "RETURN ACTION\n%s\n%ld\n%s\n%s\n%s\n%s\n%s\n%s\n", 
                                                        typeAction, currentBlock->timestamp, idClient2, nomClient2, idCarteEchangee, nomCarteEchangee, idCarteRecu, nomCarteRecu);
                send(client_socket, message, strlen(message), 0);
            }

            indListIdBlocActionClient++; // Passer à l'id bloc action suivant
        }
        // Passer au bloc suivant
        currentBlock = currentBlock->next;
    }

    PQclear(result);
    return 0;
}

int connexionBot(int idBot){
    pthread_mutex_lock(&lock);
    bots[nbBots].idBot = idBot;
    nbBots++;
    pthread_mutex_unlock(&lock);

    return 0;
}
int deconnexionBot(int idBot){
    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbBots; i++) {
        if (bots[i].idBot == idBot) {
            bots[i] = bots[nbBots - 1];
            nbBots--;
        }
    }
    pthread_mutex_unlock(&lock);

    return 0;
}
int getIdFreeBotByIdBot(int idBot) {
    for (int i = 0; i < MAX_BOTS; i++) {
        if (bots[i].idBot == idBot) {
            return i;
        }
    }
    return -1;  // pas trouvé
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
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description){
    // Récupération des données de la Carte
    char idCarte[64];
    // Free id carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    int freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Récupérer l'id le plus haut
    if(freeIdCarte < 50) freeIdCarte = 50;
    freeIdCarte++; // Utiliser l'id suivant non utilisé
    pthread_mutex_unlock(&lock);
    snprintf(idCarte, sizeof(idCarte), "%d", freeIdCarte);

    char requeteAnnulerInsert[256];
    
    // Ajout de la Carte dans la BDD
    pthread_mutex_lock(&lock);
    if(creerCarteDansBDD(conn, idCarte, titreCarte, atq, description, pv, rarete, idImage) < 0){
        printf("Erreur insertion carte dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Carte insérée dans la BDD\n");

    // Création du bloc creer carte
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE %d %s %s", atoi(idBot), idCarte, titreCarte);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action creer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        // Annule la carte
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc creerCarte inséré dans la BDD\n");

    // Ajout l'Action creer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annule la carte et le bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action creerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc creerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    
    return 0;
}
int debloquerCarteBot(char *idBot, char *idCarte){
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
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE %s %s %s", idBot, idCarte, nomCarteDebloquer);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action debloquer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc debloquerCarte inséré dans la BDD\n");

    // Ajout l'Action debloquer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Action debloquerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc debloquerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    
    return 0;
}
int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idBot, char *idCarte2){
    char reponseEchange[64] = "true";
    char isSurCarteInexistante[64] = "false";

    // Affichage sur serveur
    printf("Le bot %s accepte l'échange\n", idBot);
    

    // Envoyé le résultat à client 2
    char clientDeconnecte[256];
    snprintf(clientDeconnecte, sizeof(clientDeconnecte), "RESULTAT ECHANGER_CARTE\n%s\n%s\nfalse\n", reponseEchange, isSurCarteInexistante);
    send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);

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
    snprintf(data, sizeof(data), "ECHANGER_CARTE %s %s %s %s %s %s", idClient1, idCarte1, nomCarte1, idBot, idCarte2, nomCarte2);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action echanger carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, newBlock->data, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    printf("Bloc echangerCarte inséré dans la BDD\n");

    // Ajout l'Action echanger carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, data, newBlock->index, atoi(idClient1), atoi(idBot)) < 0){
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
    retirerMainDansBDD(conn, idCarte2, idBot);

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    printf("Bloc echangerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    
    return 0;
}


// ========== THREAD CLIENT ==========

void* handle_client(void* arg) {
    int client_socket = *(int*)arg;
    free(arg);
    int myId;

    pthread_mutex_lock(&lock);
    myId = get_free_id();
    clients[nbClients].idClient = myId;
    clients[nbClients].socketClient = client_socket;
    clients[nbClients].threadId = pthread_self();
    clients[nbClients].isConnected = 0;
    nbClients++;
    pthread_mutex_unlock(&lock);

    // Affiche l'ID du client
    char msg[64];
    snprintf(msg, sizeof(msg), "Ton ID est %d\n", myId);
    send(client_socket, msg, strlen(msg), 0);

    char line[1024];
    while (1) {
        if (!read_line(client_socket, line, sizeof(line))) {
            printf("Client %d déconnecté.\n", myId);
            remove_client(myId);
            break;
        }

        // Quitter si demandé
        if (strcmp(line, "quit") == 0) {
            printf("Client %d a demandé à quitter.\n", myId);
            remove_client(myId);
            break;
        }

        if (strcmp(line, "GET ID") == 0) {
            char message[64];
            snprintf(message, sizeof(message), "RETURN ID\n%d\n", myId);
            send(client_socket, message, strlen(message), 0);
            continue;
        }

        // Détecter IMAGE
        if (strcmp(line, "IMAGE") == 0) {
            printf("Commande IMAGE détectée\n");
            if (traiter_Image(client_socket) < 0) {
                printf("Erreur lors de la réception de l'image\n");
                break;
            }
            continue; // retour au début de la boucle
        }

        if (strcmp(line, "GET ID IMAGE") == 0) {
            printf("Commande GET ID IMAGE détectée\n");
            
            PGresult *result = getIdImageBDD(conn);
            int n = PQntuples(result); // nombre de lignes dans le résultat

            char message[4096] = "RETURN ID IMAGE\n"; // buffer de base
            snprintf(message, sizeof(message), "RETURN ID IMAGE\n%d\n", n);

            for (int i = 0; i < n; i++) {
                const char *id = PQgetvalue(result, i, 0); // récupère la valeur de la 1ère colonne (index 0)
                strcat(message, id);
                strcat(message, "\n");
            }

            send(client_socket, message, strlen(message), 0);
            PQclear(result);
            continue; // retour au début de la boucle
        }
        
        // recupère une image de BDD
        if (strcmp(line, "RECUP IMAGE") == 0) {
            printf("Commande RECUP IMAGE détectée\n");
            
            // Lire l'id de l'image envoyé juste après
            char idLine[64];
            if (!read_line(client_socket, idLine, sizeof(idLine))) {
                printf("Erreur lecture ID image\n");
                continue;
            }

            int idImage = atoi(idLine);
            printf("ID image demandé : %d\n", idImage);
            
            if (recuperer_envoie_Image(client_socket, idImage) < 0) {
                printf("Erreur lors de la récupération de l'image\n");
                continue;
            }
            continue; // retour au début de la boucle
        }

        // Récupération arguments Creer Carte
        if (strcmp(line, "CREER_CARTE") == 0) {
            printf("Commande CREER_CARTE détectée\n");
            
            if (creerCarte(myId ,client_socket) < 0) {
                printf("Erreur lors de la création de la carte\n");
                char message[] = "ERREUR CREER_CARTE\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        // Récupération arguments Combattre Carte
        if (strcmp(line, "COMBATTRE_CARTE") == 0) {
            printf("Commande COMBATTRE_CARTE détectée\n");
            
            if (combattreCarte(myId ,client_socket) < 0) {
                printf("Erreur lors du combat de la carte\n");
                char message[] = "ERREUR COMBATTRE_CARTE\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        // Récupération arguments Debloquer Carte
        if (strcmp(line, "DEBLOQUER_CARTE") == 0) {
            printf("Commande DEBLOQUER_CARTE détectée\n");
            
            if (debloquerCarte(myId ,client_socket) < 0) {
                printf("Erreur lors du débloquage de la carte\n");
                char message[] = "ERREUR DEBLOQUER_CARTE\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        /// Echanger Carte ///
        if (strcmp(line, "DEMANDE ECHANGER_CARTE") == 0) {
            printf("Commande DEMANDE ECHANGER_CARTE détectée\n");
            
            envoyerDemandeEchangerCarte(myId, client_socket);
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "ANNULER DEMANDE ECHANGER_CARTE") == 0) {
            printf("Commande ANNULER DEMANDE ECHANGER_CARTE détectée\n");
            
            annulerDemandeEchangerCarte(myId, client_socket);
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE") == 0) {
            printf("Commande DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE détectée\n");
            
            demanderSiClientEnAttenteEchangerCarte(myId, client_socket);
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE") == 0) {
            printf("Commande REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE détectée\n");
            
            reponseSiClientEnAttenteEchangerCarte(client_socket);
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "CONSULTE ECHANGER_CARTE") == 0) {
            printf("Commande CONSULTE ECHANGER_CARTE détectée\n");
            
            envoyerConsulteEchangerCarte(client_socket);
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "REPONSE ECHANGER_CARTE") == 0) {
            printf("Commande REPONSE ECHANGER_CARTE détectée\n");
            
            reponseEchangerCarte(myId, client_socket);
            continue; // retour au début de la boucle
        }
        /// Fin Echanger Carte ///
        // Récupération arguments Supprimer Carte
        if (strcmp(line, "SUPPRIMER_CARTE") == 0) {
            printf("Commande SUPPRIMER_CARTE détectée\n");
            
            if (supprimerCarte(myId ,client_socket) < 0) {
                printf("Erreur lors de la suppression de la carte\n");
                char message[] = "ERREUR SUPPRIMER_CARTE\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }

        if (strcmp(line, "AJOUTER_MAIN") == 0) {
            printf("Commande AJOUTER_MAIN détectée\n");
            
            if (ajouterMain(myId ,client_socket) < 0) {
                printf("Erreur lors de l'ajout de la main\n");
                char message[] = "ERREUR AJOUTER_MAIN\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "RETIRER_MAIN") == 0) {
            printf("Commande RETIRER_MAIN détectée\n");
            
            if (retirerMain(myId ,client_socket) < 0) {
                printf("Erreur lors retirer de la main\n");
                char message[] = "ERREUR RETIRER_MAIN\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        
        // Récupération arguments Inscription Client
        if (strcmp(line, "INSCRIPTION_CLIENT") == 0) {
            printf("Commande INSCRIPTION_CLIENT détectée\n");
            
            int result = inscriptionClient(client_socket);
            if(result < 0) {
                printf("Erreur lors de l'inscription du client\n");
                char message[256];
                if(result == -1){
                    snprintf(message, sizeof(message),
                            "ERREUR INSCRIPTION_CLIENT\nInscription non réussie du client\n");
                }
                if(result == -2){
                    snprintf(message, sizeof(message),
                            "ERREUR INSCRIPTION_CLIENT\nCet identifiant est déjà utilisé\n");
                }
                
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        
        if (strcmp(line, "NOM_CLIENT") == 0) {
            printf("Commande NOM_CLIENT détectée\n");
            
            if (modifierNom(myId ,client_socket) < 0) {
                printf("Erreur lors de la modification du Nom\n");
                char message[] = "ERREUR NOM_CLIENT\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "CARTE_PREF") == 0) {
            printf("Commande CARTE_PREF détectée\n");
            
            if (modifierCartePref(myId ,client_socket) < 0) {
                printf("Erreur lors modification Carte Pref\n");
                char message[] = "ERREUR CARTE_PREF\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "IMAGE_PROFIL") == 0) {
            printf("Commande IMAGE_PROFIL détectée\n");
            
            if (modifierImageProfil(myId ,client_socket) < 0) {
                printf("Erreur lors modification Image Profil\n");
                char message[] = "ERREUR IMAGE_PROFIL\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }

        // Récupération arguments Inscription Client
        if (strcmp(line, "CONNEXION_CLIENT") == 0) {
            printf("Commande CONNEXION_CLIENT détectée\n");
            
            if (connexionClient(&myId, client_socket) < 0) {
                printf("Erreur lors de la connexion du client\n");
                char message[] = "ERREUR CONNEXION_CLIENT\n0\n0\n0\n0\n0\n0\n0\nf\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "DECONNEXION_CLIENT") == 0) {
            printf("Commande DECONNEXION_CLIENT détectée\n");
            
            if (deconnexionClient(&myId, client_socket) < 0) {
                printf("Erreur lors de la deconnexion du client\n");
                char message[] = "ERREUR DECONNEXION_CLIENT\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "GET_FREE_ID_CARTE") == 0) {
            printf("Commande GET_FREE_ID_CARTE détectée\n");
            
            if (getFreeIdCarte(client_socket) < 0) {
                printf("Erreur lors de récupération d'un Id librepour Carte\n");
                char message[] = "ERREUR GET_FREE_ID_CARTE\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "GET_CLIENT") == 0) {
            printf("Commande GET_CLIENT détectée\n");
            
            if (getClient(client_socket) < 0) {
                printf("Erreur lors de récupération du client\n");
                char message[] = "ERREUR GET_CLIENT\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "GET_CARTE") == 0) {
            printf("Commande GET_CARTE détectée\n");
            
            if (getCarte(client_socket) < 0) {
                printf("Erreur lors de récupération de la carte\n");
                char message[] = "ERREUR GET_CARTE\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "GET_ID_ACTIVE_CLIENT") == 0) {
            printf("Commande GET_ID_ACTIVE_CLIENT détectée\n");
            
            if (getIdActiveClient(client_socket) < 0) {
                printf("Erreur lors de récupération des id des clients actifs\n");
                char message[] = "ERREUR GET_ID_ACTIVE_CLIENT\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "GET_ID_MAIN_CLIENT") == 0) {
            printf("Commande GET_ID_MAIN_CLIENT détectée\n");
            
            if (getIdCarteDansMain(client_socket) < 0) {
                printf("Erreur lors de la récupération des id de la main d'un client\n");
                char message[] = "ERREUR GET_ID_MAIN_CLIENT\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }
        if (strcmp(line, "RECUP_ACTION_CLIENT") == 0) {
            printf("Commande RECUP_ACTION_CLIENT détectée\n");
            
            if (recupererActionClient(client_socket) < 0) {
                printf("Erreur lors de la récupération des actions du client\n");
                char message[] = "ERREUR RECUP_ACTION_CLIENT\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }

        if (strcmp(line, "GET_ID_FREE_BOT") == 0) {
            printf("Commande GET_ID_FREE_BOT détectée\n");
            
            if (getIdFreeBot(client_socket) < 0) {
                printf("Erreur lors de récupération des id des bots libres\n");
                char message[] = "ERREUR GET_ID_FREE_BOT\n0\n";
                send(client_socket, message, strlen(message), 0);
                continue;
            }
            continue; // retour au début de la boucle
        }

        // Messages texte classiques
        printf("Message reçu de %d: %s\n", myId, line);

        int destId;
        char *token = strtok(line, " ");
        if (token != NULL && sscanf(token, "%d", &destId) == 1) {
            char *msgStart = line + strlen(token) + 1;
            if (strlen(msgStart) > 0) {
                int destSocket = get_socket_by_id(destId);
                if (destSocket != -1) {
                    char finalMsg[1100];
                    snprintf(finalMsg, sizeof(finalMsg), "De %d: %s\n", myId, msgStart);
                    send(destSocket, finalMsg, strlen(finalMsg), 0);
                } else {
                    char err[] = "Destinataire introuvable.\n";
                    send(client_socket, err, strlen(err), 0);
                }
            } else {
                char err[] = "Message vide.\n";
                send(client_socket, err, strlen(err), 0);
            }
        } else {
            char err[] = "Format invalide. Utilise: id message\n";
            send(client_socket, err, strlen(err), 0);
        }
    }

    close(client_socket); // ferme le socket directement
    return NULL;
}


// ========== THREAD COMMANDE SERVEUR ==========

void* command_listener() {
    char cmd[64];
    while (fgets(cmd, sizeof(cmd), stdin)) {
        cmd[strcspn(cmd, "\r\n")] = 0; // enlever \n
        
        if (strcmp(cmd, "ls") == 0) {
            affichageDesCommandesServeur();
        }
        else if (strcmp(cmd, "stop") == 0) {
            if (checkConnection(conn) == 1) {fermerBDD(conn);}
            stopServeur();
        }
        else if (strcmp(cmd, "show thread") == 0) {
            affichageDesThreads();
        }
        else if (strcmp(cmd, "show Blockchain") == 0) {
            afficheBlockchain(bc);
        }
        else if (strcmp(cmd, "creer Bloc") == 0) {
            char data[256];
            printf("Entrez les données du bloc : ");
            if (fgets(data, sizeof(data), stdin)) {
                data[strcspn(data, "\r\n")] = 0; // retirer \n
                Block* newBlock = creerBloc(bc, data);
                insererBlocDansBlockchain(bc, newBlock);
            } else {
                printf("Erreur lors de la saisie des données du bloc.\n");
            }
        }
        else if (strcmp(cmd, "verify Blockchain") == 0) {
            verificationBlockchain(bc);
        }
        else if (strcmp(cmd, "connect BDD") == 0) {
            char info_bdd[256];
            printf("Entrez les infos de la BDD : ");
            if (fgets(info_bdd, sizeof(info_bdd), stdin)) {
                info_bdd[strcspn(info_bdd, "\r\n")] = 0; // retirer \n
                conn = connexionBDD(info_bdd);
                libereBlockchain(bc);
                bc = creerBlockchain();
                if(checkConnection(conn) == 1){ // Si bien connecté à la BDD
                    verificationBlockchainVide();
                    verificationBlockchain(bc);
                    verificationImagesOriginalesManquantes();
                }
            }
        }
        else if (strcmp(cmd, "deconnect BDD") == 0) {
            fermerBDD(conn);
        }
        else if (strcmp(cmd, "check connexion BDD") == 0) {
            if (checkConnection(conn) == 1) {
                printf("Connecté à la base : %s\n", PQdb(conn));
            } else {
                printf("Connexion invalide : %s", PQerrorMessage(conn));
            }
        }
        else if (strcmp(cmd, "vide BDD") == 0) {
            viderBDD(conn);
        }
        else if (strcmp(cmd, "ajout image manquante") == 0) {
            verificationImagesOriginalesManquantes();
        }
        else if (strcmp(cmd, "ajout carte manquante") == 0) {
            verificationCartesOriginalesManquantes();
        }
        else if (strcmp(cmd, "connexion bot") == 0) {
            char identifiant[256];
            printf("Identifiant du bot : ");
            fgets(identifiant, sizeof(identifiant), stdin);
            identifiant[strcspn(identifiant, "\r\n")] = 0; // retirer \n
            
            char mdp[256];
            printf("Mot de passe du bot : ");
            fgets(mdp, sizeof(mdp), stdin);
            mdp[strcspn(mdp, "\r\n")] = 0; // retirer \n

            char requete[1024];
            snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_user = '%s' AND mot_de_passe = '%s' AND est_bot = 't';", identifiant, mdp);
            PGresult *result = requeteBDDReturnPGresult(conn, requete);

            if(PQntuples(result) == 1){ // Si un bot est trouvé dans la BDD
                connexionBot(atoi(PQgetvalue(result, 0, 0)));
            }else{
                printf("Aucun compte bot trouvé dans la BDD avec ces identifiants\n");
            }

            for(int kk = 0; kk<nbBots; kk++){
                printf("%d, ", bots[kk].idBot);
            }
            printf("\n");
        }
        else if (strcmp(cmd, "creer carte bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char titreCarte[256];
            printf("Titre de la carte : ");
            fgets(titreCarte, sizeof(titreCarte), stdin);
            titreCarte[strcspn(titreCarte, "\r\n")] = 0; // retirer \n
            char pv[256];
            printf("pv de la carte : ");
            fgets(pv, sizeof(pv), stdin);
            pv[strcspn(pv, "\r\n")] = 0; // retirer \n
            char atq[256];
            printf("atq de la carte : ");
            fgets(atq, sizeof(atq), stdin);
            atq[strcspn(atq, "\r\n")] = 0; // retirer \n
            char idImage[256];
            printf("Id de l'image de la carte (1-50) : ");
            fgets(idImage, sizeof(idImage), stdin);
            idImage[strcspn(idImage, "\r\n")] = 0; // retirer \n
            char rarete[256];
            printf("Rarete de la carte (COMMUNE/RARE/EPIQUE/MYTHIQUE/CREATEUR/LEGENDAIRE) : ");
            fgets(rarete, sizeof(rarete), stdin);
            rarete[strcspn(rarete, "\r\n")] = 0; // retirer \n
            char description[256];
            printf("Description de la carte : ");
            fgets(description, sizeof(description), stdin);
            description[strcspn(description, "\r\n")] = 0; // retirer \n

            creerCarteBot(idBot, titreCarte, pv, atq, idImage, rarete, description);
        }
        else if (strcmp(cmd, "debloquer carte bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char idCarte[256];
            printf("Id de la carte : ");
            fgets(idCarte, sizeof(idCarte), stdin);
            idCarte[strcspn(idCarte, "\r\n")] = 0; // retirer \n

            debloquerCarteBot(idBot, idCarte);
        }
        else if (strcmp(cmd, "deconnexion bot") == 0) {
            char id[256];
            printf("Id du bot : ");
            if (fgets(id, sizeof(id), stdin)) {
                id[strcspn(id, "\r\n")] = 0; // retirer \n
            }

            deconnexionBot(atoi(id));

            for(int kk = 0; kk< nbBots; kk++){
                printf("%d, ", bots[kk].idBot);
            }
            printf("\n");
        }
        else {
            printf("Commande inconnue: %s\n", cmd);
        }
    }
    return NULL;
}

// ========== Affichage des Threads ==========
void affichageDesThreads() {
    printf("\n===== THREADS ACTIFS =====\n");
    printf("Thread principal (main) : %lu\n", (unsigned long)pthread_self());
    //printf("Thread commande         : %lu\n", (unsigned long)command_thread);

    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbClients; i++) {
        printf("Thread client %d (socket %d) : %lu\n",
               clients[i].idClient,
               clients[i].socketClient,
               (unsigned long)clients[i].threadId);
    }
    pthread_mutex_unlock(&lock);
    printf("==========================\n\n");
}