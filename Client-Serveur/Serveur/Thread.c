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

// ========== THREAD CLIENT ==========

void* handle_client(void* arg) {
    int client_socket = *(int*)arg;
    free(arg);
    char buffer[1024];
    int myId;

    pthread_mutex_lock(&lock);
    myId = get_free_id();
    clients[nbClients].idClient = myId;
    clients[nbClients].socketClient = client_socket;
    clients[nbClients].threadId = pthread_self();
    nbClients++;
    pthread_mutex_unlock(&lock);

    char msg[64];
    snprintf(msg, sizeof(msg), "Ton ID est %d\n", myId);
    send(client_socket, msg, strlen(msg), 0);

    while (1) {
        int valread = read(client_socket, buffer, sizeof(buffer) - 1);
        if (valread <= 0) {
            printf("Client %d déconnecté.\n", myId);
            remove_client(myId);
            break;
        }

        buffer[valread] = '\0';
        buffer[strcspn(buffer, "\r\n")] = 0;

        if (strcmp(buffer, "quit") == 0) {
            printf("Client %d a demandé à quitter.\n", myId);
            remove_client(myId);
            break;
        }

        printf("Message reçu de %d: %s\n", myId, buffer);

        int destId;
        char *token = strtok(buffer, " ");
        if (token != NULL && sscanf(token, "%d", &destId) == 1) {
            char *msgStart = buffer + strlen(token) + 1;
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

    close(client_socket);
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
