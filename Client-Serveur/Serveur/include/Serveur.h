// Serveur.h
#ifndef SERVEUR_H
#define SERVEUR_H

#include <pthread.h>
#include <arpa/inet.h>
#include <libpq-fe.h>

#include "Blockchain.h"

#define PORT 65432
#define MAX_CLIENTS 10
#define MAX_BOTS 10

#define SEP "\x1F"

typedef struct {
    int idClient;
    int socketClient;
    pthread_t threadId;
    int isConnected;
} Client;

typedef struct {
    int idBot;
    int isOccupied;
    int idOccupiedWithClient;
} Bot;

extern Client clients[MAX_CLIENTS];
extern Bot bots[MAX_BOTS];
extern int nbClients;
extern int nbBots;
extern pthread_mutex_t lock;
extern int server_fd;
extern Blockchain* bc;
// Threads
extern pthread_t command_thread;
// BDD
extern PGconn *conn;
extern char *info_bdd;

// Fonctions accessibles ailleurs
void stopServeur();
int get_id_by_socket(int socketClient);
int get_socket_by_id(int id);
int getIdActiveClientByIdJoueur(int idJoueur);
int get_free_id();
void remove_client(int id);
void libereLeBotOccupeAvecCeClient(int idClient);
void previentPourTousLesClientsUneConnexionClientDistant(int id);
void previentPourTousLesClientsUneDeconnexionClientDistant(int id);
void verificationBlockchainVide();
void verificationImagesOriginalesManquantes();
void verificationCartesOriginalesManquantes();
void verificationConnexionBot();
void affichageDesCommandesServeur();

#endif

