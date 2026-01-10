#ifndef MAIN_JOUEUR_H
#define MAIN_JOUEUR_H

#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

/* Adds a card to the player's inventory (hand). */
int ajouterMain(int idClient, int client_socket);

/* Removes a card from the player's inventory (hand). */
int retirerMain(int idClient, int client_socket);

#endif // MAIN_JOUEUR_H