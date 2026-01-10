#ifndef GESTION_JOUEUR_H
#define GESTION_JOUEUR_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

/* Registers a new human player in the database. */
int inscriptionClient(int client_socket);

/* Authenticates a player and loads their profile. */
int connexionClient(int *myId, int client_socket);

/* Logs out a player and resets socket to guest ID. */
int deconnexionClient(int *myId, int client_socket);

/* Updates the player's display name. */
int modifierNom(int idClient, int client_socket);

/* Updates the player's preferred card. */
int modifierCartePref(int idClient, int client_socket);

/* Updates the player's profile picture ID. */
int modifierImageProfil(int idClient, int client_socket);

#endif // GESTION_JOUEUR_H