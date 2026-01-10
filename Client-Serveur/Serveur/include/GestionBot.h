#ifndef GESTION_BOT_H
#define GESTION_BOT_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

/* Registers a new bot in the database. */
int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp);

/* Connects a bot to the active server session. */
int connexionBot(int idBot);

/* Disconnects a bot from the server. */
int deconnexionBot(int idBot);

/* Finds the array index of a specific bot ID. */
int getIdFreeBotByIdBot(int idBot);

/* Creates a custom card owned by a bot (DB + Blockchain). */
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description);

/* Unlocks a standard card for a bot. */
int debloquerCarteBot(char *idBot, char *idCarte);

/* Adds a card to the bot's hand in DB. */
int ajouterMainBot(char *idBot, char *idCarte);

/* Removes a card from the bot's hand in DB. */
int retirerMainBot(char *idBot, char *idCarte);

#endif // GESTION_BOT_H