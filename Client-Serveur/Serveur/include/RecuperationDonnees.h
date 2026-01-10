#ifndef RECUPERATION_DONNEES_H
#define RECUPERATION_DONNEES_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

/* Calculates and returns the next available ID for a custom card. */
int getFreeIdCarte(int client_socket);

/* Retrieves a player's public profile information. */
int getClient(int client_socket);

/* Retrieves details of a specific card. */
int getCarte(int client_socket);

/* Returns a list of IDs of all currently connected players. */
int getIdActiveClient(int client_socket);

/* Returns a list of Card IDs in a player's hand. */
int getIdCarteDansMain(int client_socket);

/* Reconstructs action history for a client from Blockchain data. */
int recupererActionClient(int client_socket);

/* Returns a list of IDs of available (non-busy) bots. */
int getIdFreeBot(int client_socket);

#endif // RECUPERATION_DONNEES_H