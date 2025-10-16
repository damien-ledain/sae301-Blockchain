// Thread.c
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/socket.h>

#include "Serveur.h"
#include "Thread.h"
#include "Blockchain.h"
#include "BDD.h"

// Déclaration fonctions
void affichageDesThreads();

// Déclaration variables extern
PGconn *conn;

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
    if(inserer_image_simple(conn, idImage, fileName, fileSize, fileData) < 0){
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
        printf("ID : %d Image récupérée : %s (%ld octets)\n", imageId, nom, taille);
        
        // 1️⃣ prévenir le client qu'une image arrive
        const char *message = "RECUP IMAGE\n";
        send(client_socket, message, strlen(message), 0);
        

        // 1) Longueur du nom (4 octets)
        uint32_t len = htonl(strlen(nom));
        send(client_socket, &len, sizeof(len), 0);

        // 2) Nom du fichier (bytes)
        send(client_socket, nom, strlen(nom), 0);

        // 3) Taille du fichier (8 octets en Big Endian manuel)
        uint64_t taille64 = (uint64_t)taille;
        unsigned char tailleBytes[8];
        for (int i = 0; i < 8; i++)
            tailleBytes[7 - i] = (taille64 >> (i * 8)) & 0xFF;
        send(client_socket, tailleBytes, 8, 0);

        // 4) Données binaires
        long totalSent = 0;
        while (totalSent < taille) {
            ssize_t sent = send(client_socket, data + totalSent, taille - totalSent, 0);
            if (sent <= 0) break;
            totalSent += sent;
        }

        printf("Image envoyée au client (%ld octets).\n", totalSent);

        free(nom);
        PQfreemem(data);
        return 0;
    } else {
        const char *msg = "Image non récupérée...\n";
        send(client_socket, msg, strlen(msg), 0);
        return -1;
    }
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
    nbClients++;
    pthread_mutex_unlock(&lock);

    // Envoyer l'ID au client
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

        // Détecter IMAGE
        if (strcmp(line, "IMAGE") == 0) {
            printf("Commande IMAGE détectée\n");
            if (traiter_Image(client_socket) < 0) {
                printf("Erreur lors de la réception de l'image\n");
                break;
            }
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

void* command_listener(void* arg) {
    char cmd[64];
    while (fgets(cmd, sizeof(cmd), stdin)) {
        cmd[strcspn(cmd, "\r\n")] = 0; // enlever \n
        
        if (strcmp(cmd, "stop") == 0) {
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
                CreerBlocArgs* args = malloc(sizeof(CreerBlocArgs));
                args->bc = bc;
                strncpy(args->data, data, 256); // copie de data
                creerThread(creerBloc, args); // Lancement de la création du bloc et de son thread
            } else {
                printf("Erreur lors de la saisie des données du bloc.\n");
            }
        }
        else if (strcmp(cmd, "connect BDD") == 0) {
            conn = connexionBDD();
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
    printf("Thread commande         : %lu\n", (unsigned long)command_thread);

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


// ========== FONCTIONS DE TRAITEMENT DE MESSAGES ==========

void traiterMessage(const char *message, int idClient) {
    printf("[Client %d] Message reçu à traiter : %s\n", idClient, message);

    // TODO : analyse du message et appel de la bonne fonction
    // ex: si message commence par "creer"
    // -> verificationCreerCarte(message, idClient);
}

void verificationCreerCarte(const char *message, int idClient) {
    printf("[Client %d] Vérification création de carte : %s\n", idClient, message);
}

void verificationEchangerCarte(const char *message, int idClient) {
    printf("[Client %d] Vérification échange de carte : %s\n", idClient, message);
}

void verificationCombattreCarte(const char *message, int idClient) {
    printf("[Client %d] Vérification combat de carte : %s\n", idClient, message);
}
