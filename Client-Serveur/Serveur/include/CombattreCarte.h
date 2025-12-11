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
#include "../include/GestionBot.h"

int envoyerDemandeCombattreCarte(int idClient, int client_socket);
int annulerDemandeCombattreCarte(int idClient, int client_socket);
int refuserCombattreCarte(int client_socket);
int demanderSiClientEnAttenteCombattreCarte(int idClient, int client_socket);
int reponseSiClientEnAttenteCombattreCarte(int client_socket);
int lancerCombattreCarte(int idClient, int client_socket);
int attaqueCombattreCarte(int client_socket);
int resultatCombattreCarte(int client_socket);

#endif // COMBATTRE_CARTE_H