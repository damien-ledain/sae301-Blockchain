#ifndef GESTION_BOT_H
#define GESTION_BOT_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/socket.h>
#include <libpq-fe.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"

int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp);
int connexionBot(int idBot);
int deconnexionBot(int idBot);
int getIdFreeBotByIdBot(int idBot);
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description);
int debloquerCarteBot(char *idBot, char *idCarte);
int ajouterMainBot(char *idBot, char *idCarte);
int retirerMainBot(char *idBot, char *idCarte);

#endif // GESTION_BOT_H