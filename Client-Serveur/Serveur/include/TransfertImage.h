#ifndef TRANSFERT_IMAGE_H
#define TRANSFERT_IMAGE_H

#include <stdlib.h>
#include <unistd.h>
#include "../include/Serveur.h"
#include "../include/BDD.h"
#include "../include/Thread.h"

int traiter_Image(int client_socket);
int recuperer_envoie_Image(int client_socket, int imageId);

#endif // TRANSFERT_IMAGE_H