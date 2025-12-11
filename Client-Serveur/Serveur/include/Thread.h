// Thread.h
#ifndef THREAD_H
#define THREAD_H

#include <pthread.h>

// Fonction thread
void* handle_client(void* arg);
void* command_listener();

// Fonction
int read_line(int sock, char* buf, int maxlen);
pthread_t creerThread(void* (*fonction)(void*), void* arg);

#endif

