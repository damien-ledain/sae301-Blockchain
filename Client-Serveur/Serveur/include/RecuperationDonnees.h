#ifndef RECUPERATION_DONNEES_H
#define RECUPERATION_DONNEES_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <libpq-fe.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

int getFreeIdCarte(int client_socket);
int getClient(int client_socket);
int getCarte(int client_socket);
int getIdActiveClient(int client_socket);
int getIdCarteDansMain(int client_socket);
int recupererActionClient(int client_socket);
int getIdFreeBot(int client_socket);

#endif // RECUPERATION_DONNEES_H