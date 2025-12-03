// Serveur.h
#ifndef SERVEUR_H
#define SERVEUR_H

#include <pthread.h>
#include <arpa/inet.h>

#include "Blockchain.h"

#define PORT 65432
#define MAX_CLIENTS 10

typedef struct {
    int idClient;
    int socketClient;
    pthread_t threadId;
    int isConnected;
} Client;

typedef struct {
    int idJoueur;
    char nom[64];
    char estBot[6];
    int idCartePref;
    int idImageProfil;
} Joueur;

typedef struct {
    int idCarte;
    char titre[64];
    int atq;
    char description[64];
    int pv;
    char rarete[64];
    char etat[64];
    int idJoueur;
    int idImage;
} Carte;

extern Client clients[MAX_CLIENTS];
extern int nbClients;
extern pthread_mutex_t lock;
extern int server_fd;
extern Blockchain* bc;
extern pthread_t creer_bloc_thread;
extern pthread_t command_thread;
extern char *info_bdd;

// Fonctions accessibles ailleurs
void stopServeur();
int get_id_by_socket(int socketClient);
int get_socket_by_id(int id);
int getIdActiveClientByIdJoueur(int idJoueur);
int get_free_id();
Joueur *getJoueurByID(int idJoueur);
Carte *getCarteByID(int idCarte);
void remove_client(int id);
void verificationBlockchainVide();
void verificationImagesOriginalesManquantes();
void verificationCartesOriginalesManquantes();
void affichageDesCommandesServeur();

#endif

