// Thread.h
#ifndef THREAD_H
#define THREAD_H

#include <pthread.h>

void* handle_client(void* arg);
void* server_worker(void* arg);
void* command_listener();
pthread_t creerThread(void* (*fonction)(void*), void* arg);

// Nouvelles fonctions à implémenter
void traiterMessage(const char *message, int idClient);
void verificationCreerCarte(const char *message, int idClient);
void verificationEchangerCarte(const char *message, int idClient);
void verificationCombattreCarte(const char *message, int idClient);

#endif

