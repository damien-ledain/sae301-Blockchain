#ifndef THREAD_H
#define THREAD_H

#include <pthread.h>

// --- Thread Entry Points ---

/* Main worker thread for a connected client. */
void* handle_client(void* arg);

/* Thread listening for server-side console commands. */
void* command_listener();

// --- Command Handlers ---
// These functions return 1 if the command was handled, 0 otherwise.
int handleGeneralCommands(char *line, int myId, int client_socket);
int handleImageCommands(char *line, int client_socket);
int handleCarteActionsCommands(char *line, int myId, int client_socket);
int handleEchangerCarteCommands(char *line, int myId, int client_socket);
int handleCombattreCarteCommands(char *line, int myId, int client_socket);
int handleMainJoueurCommands(char *line, int myId, int client_socket);
int handleJoueurCommands(char *line, int *myId, int client_socket);
int handleGetCommands(char *line, int client_socket);

/* Handles text messages that are not specific commands. */
void handleDefaultMessage(char *line, int myId, int client_socket);

// --- Utilities ---

/* Reads a line from a socket (until \n). */
int read_line(int sock, char* buf, int maxlen);

/* Helper to create and detach a thread. */
pthread_t creerThread(void* (*fonction)(void*), void* arg);

#endif

