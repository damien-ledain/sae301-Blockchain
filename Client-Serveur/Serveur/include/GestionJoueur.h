#ifndef GESTION_JOUEUR_H
#define GESTION_JOUEUR_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <libpq-fe.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

int inscriptionClient(int client_socket);
int connexionClient(int *myId, int client_socket);
int deconnexionClient(int *myId, int client_socket);
int modifierNom(int idClient, int client_socket);
int modifierCartePref(int idClient, int client_socket);
int modifierImageProfil(int idClient, int client_socket);

#endif // GESTION_JOUEUR_H