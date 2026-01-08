#ifndef SERVEUR_H
#define SERVEUR_H

#include <pthread.h>
#include <arpa/inet.h>
#include <libpq-fe.h>

#include "Blockchain.h"

#define PORT 65432
#define MAX_CLIENTS 10
#define MAX_BOTS 10

// Protocol Separator (Unit Separator ASCII 31)
#define SEP "\x1F"

// Structure representing a connected client
typedef struct {
int idClient;           // Database ID of the player
    int socketClient;       // Socket file descriptor
    pthread_t threadId;     // Thread handling this client
    int isConnected;        // Status flag
} Client;

// Structure representing a Bot
typedef struct {
    int idBot;                  // Bot ID (0-19)
    int isOccupied;             // Status flag (0: Free, 1: Busy)
    int idOccupiedWithClient;   // ID of the client interacting with the bot
} Bot;

// --- Global Variables (Extern) ---
extern Client clients[MAX_CLIENTS];
extern Bot bots[MAX_BOTS];
extern int nbClients;
extern int nbBots;
extern pthread_mutex_t lock;
extern int server_fd;
extern Blockchain* bc;

// Thread Handles
extern pthread_t command_thread;

// Database Connection
extern PGconn *conn;
extern char *info_bdd;

// --- Server Functions ---

/* Stops the server, closes connections, and frees memory. */
void stopServeur();

// --- Client/Bot Lookup Functions ---
int get_id_by_socket(int socketClient);
int get_socket_by_id(int id);
int getIdActiveClientByIdJoueur(int idJoueur);
int get_free_id();

// --- Connection Management ---
void remove_client(int id);
void libereLeBotOccupeAvecCeClient(int idClient);

// --- Broadcast Notifications ---
void previentPourTousLesClientsUneConnexionClientDistant(int id);
void previentPourTousLesClientsUneDeconnexionClientDistant(int id);

// --- Initialization & Verification ---
void verificationBlockchainVide();
void verificationImagesOriginalesManquantes();
void verificationCartesOriginalesManquantes();
void verificationConnexionBot();

// --- Utilities ---
void affichageDesCommandesServeur();

#endif

