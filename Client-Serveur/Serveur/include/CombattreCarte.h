#ifndef COMBATTRE_CARTE_H
#define COMBATTRE_CARTE_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

int combattreCarte(int idClient, int client_socket);

#endif // COMBATTRE_CARTE_H