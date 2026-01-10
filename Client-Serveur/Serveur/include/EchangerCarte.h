#ifndef ECHANGER_CARTE_H
#define ECHANGER_CARTE_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"
#include "../include/GestionBot.h"

/* Initiates a trade request between clients or with a bot. */
int envoyerDemandeEchangerCarte(int idClient, int client_socket);

/* Cancels a pending trade request. */
int annulerDemandeEchangerCarte(int idClient, int client_socket);

/* Notifies peer that the trade offer is being viewed. */
int envoyerConsulteEchangerCarte(int client_socket);

/* Handles trade response; swaps cards in DB and logs to Blockchain if accepted. */
int reponseEchangerCarte(int idClient, int client_socket);

/* Specific logic for trading with a bot (Auto-accepts). */
int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idBot, char *idCarte2);

#endif // ECHANGER_CARTE_H