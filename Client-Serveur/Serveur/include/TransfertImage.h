#ifndef TRANSFERT_IMAGE_H
#define TRANSFERT_IMAGE_H

#include <stdlib.h>
#include <unistd.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

/* Receives an image from client (Upload) and saves to DB. */
int traiter_Image(int client_socket);

/* Sends an image to client (Download) from DB. */
int recuperer_envoie_Image(int client_socket, int imageId);

#endif // TRANSFERT_IMAGE_H