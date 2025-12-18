#ifndef ACTIONS_CARTE_H
#define ACTIONS_CARTE_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

int creerCarte(int idClient, int client_socket);
int debloquerCarte(int idClient, int client_socket);
int supprimerCarte(int idClient, int client_socket);

#endif // ACTIONS_CARTE_H