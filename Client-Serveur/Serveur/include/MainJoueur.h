#ifndef MAIN_JOUEUR_H
#define MAIN_JOUEUR_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

int ajouterMain(int idClient, int client_socket);
int retirerMain(int idClient, int client_socket);

#endif // MAIN_JOUEUR_H