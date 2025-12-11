#ifndef TRANSFERT_IMAGE_H
#define TRANSFERT_IMAGE_H

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/socket.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

int traiter_Image(int client_socket);
int recuperer_envoie_Image(int client_socket, int imageId);

#endif // TRANSFERT_IMAGE_H