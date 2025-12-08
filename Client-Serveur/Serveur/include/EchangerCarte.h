#ifndef ECHANGER_CARTE_H
#define ECHANGER_CARTE_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"
#include "../include/GestionBot.h"

int envoyerDemandeEchangerCarte(int idClient, int client_socket);
int annulerDemandeEchangerCarte(int idClient, int client_socket);
int demanderSiClientEnAttenteEchangerCarte(int idClient, int client_socket);
int reponseSiClientEnAttenteEchangerCarte(int client_socket);
int envoyerConsulteEchangerCarte(int client_socket);
int reponseEchangerCarte(int idClient, int client_socket);
int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idBot, char *idCarte2);

#endif // ECHANGER_CARTE_H