#ifndef ACTIONS_CARTE_H
#define ACTIONS_CARTE_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

/* Handles creation of a custom card (DB insert + Blockchain log). */
int creerCarte(int idClient, int client_socket);

/* Handles unlocking a standard card (DB insert + Blockchain log). */
int debloquerCarte(int idClient, int client_socket);

/* Handles deletion of a custom card (DB update + Blockchain log). */
int supprimerCarte(int idClient, int client_socket);

#endif // ACTIONS_CARTE_H