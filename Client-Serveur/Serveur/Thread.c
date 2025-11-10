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
        printf("ID : %d \nImage récupérée : %s (%ld octets)\n", imageId, nom, taille);

        // Créer un buffer pour envoyer entêtes + saut de ligne
        char header[512];
        int header_len = snprintf(header, sizeof(header), 
                                  "RECUP IMAGE\n%d\n%s\n%ld\n", imageId, nom, taille);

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

int creerCarte(int client_socket, char idLine[64], char titreCarte[64], char pvLine[64], char atqLine[64], char rareteCarte[64], char descriptionCarte[64]){
    // 
    char data[256];
    //snprintf(data, sizeof(data), "%s %s %s", message1, message2, message3);
    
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
    nbClients++;
    pthread_mutex_unlock(&lock);

    // Envoyer l'ID au client
    char msg[64];
    snprintf(msg, sizeof(msg), "Ton ID est %d\n", myId);
    send(client_socket, msg, strlen(msg), 0);
    
    char message[64] = "RETURN ID\n";
    send(client_socket, message, strlen(message), 0);
    snprintf(message, sizeof(message), "%d", get_id_by_socket(client_socket));
    send(client_socket, message, strlen(message), 0);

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

        // Détecter GET ID + Envoyer ID
        if (strcmp(line, "GET ID") == 0) {
            char message[64] = "RETURN ID\n";
            send(client_socket, message, strlen(message), 0);
            snprintf(message, sizeof(message), "%d", get_id_by_socket(client_socket));
            send(client_socket, message, strlen(message), 0);
            continue; // retour au début de la boucle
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

        // Récupération arguments Creer Carte
        if (strcmp(line, "CREER_CARTE") == 0) {
            printf("Commande CREER_CARTE détectée\n");
            
            char idLine[64];
            if (!read_line(client_socket, idLine, sizeof(idLine))) {
                printf("Erreur lecture ID carte\n");
                continue;
            }

            char titreCarte[64];
            if (!read_line(client_socket, titreCarte, sizeof(titreCarte))) {
                printf("Erreur lecture Titre carte\n");
                continue;
            }

            char pvLine[64];
            if (!read_line(client_socket, pvLine, sizeof(pvLine))) {
                printf("Erreur lecture PV carte\n");
                continue;
            }

            char atqLine[64];
            if (!read_line(client_socket, atqLine, sizeof(atqLine))) {
                printf("Erreur lecture ATQ carte\n");
                continue;
            }

            char rareteCarte[64];
            if (!read_line(client_socket, rareteCarte, sizeof(rareteCarte))) {
                printf("Erreur lecture Titre carte\n");
                continue;
            }

            char descriptionCarte[64];
            if (!read_line(client_socket, descriptionCarte, sizeof(descriptionCarte))) {
                printf("Erreur lecture Titre carte\n");
                continue;
            }
            

            printf("Info Creer Carte reçu :\n");
            printf("ID : %s\n", idLine);
            printf("Titre : %s\n", titreCarte);
            printf("PV : %s\n", pvLine);
            printf("ATQ : %s\n", atqLine);
            printf("Rarete : %s\n", rareteCarte);
            printf("Description : %s\n", descriptionCarte);
            
            if (creerCarte(client_socket, idLine, titreCarte, pvLine, atqLine, rareteCarte, descriptionCarte) < 0) {
                printf("Erreur lors de la création de la carte\n");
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
                creerBloc(bc, data);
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
