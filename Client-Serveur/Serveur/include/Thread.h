// Thread.h
#ifndef THREAD_H
#define THREAD_H

#include <pthread.h>

// Fonction thread
void* handle_client(void* arg);
void* command_listener();

// Fonctions handle
int handleGeneralCommands(char *line, int myId, int client_socket);
int handleImageCommands(char *line, int client_socket);
int handleCarteActionsCommands(char *line, int myId, int client_socket);
int handleEchangerCarteCommands(char *line, int myId, int client_socket);
int handleCombattreCarteCommands(char *line, int myId, int client_socket);
int handleMainJoueurCommands(char *line, int myId, int client_socket);
int handleJoueurCommands(char *line, int *myId, int client_socket);
int handleGetCommands(char *line, int client_socket);
void handleDefaultMessage(char *line, int myId, int client_socket);

// Fonction
int read_line(int sock, char* buf, int maxlen);
pthread_t creerThread(void* (*fonction)(void*), void* arg);

#endif

