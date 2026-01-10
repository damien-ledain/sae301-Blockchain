#ifndef COMBATTRE_CARTE_H
#define COMBATTRE_CARTE_H

#include <stdlib.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Blockchain.h"
#include "../include/Thread.h"
#include "../include/GestionBot.h"

/* Sends a battle request to a client or initiates a bot fight. */
int envoyerDemandeCombattreCarte(int idClient, int client_socket);

/* Cancels a pending battle request. */
int annulerDemandeCombattreCarte(int idClient, int client_socket);

/* Refuses a battle request. */
int refuserCombattreCarte(int client_socket);

/* Signals the start/acceptance of a battle. */
int lancerCombattreCarte(int idClient, int client_socket);

/* Relays attack data (damage, cards used) between players. */
int attaqueCombattreCarte(int client_socket);

/* Finalizes battle: updates winner, logs to Blockchain/DB, transfers card. */
int resultatCombattreCarte(int client_socket);

#endif // COMBATTRE_CARTE_H