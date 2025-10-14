#ifndef BDD_H
#define BDD_H

#include <string.h>
#include <libpq-fe.h>

// Fonctions principales
PGconn* connexionBDD();
void afficheBDD(PGconn *conn);
void requeteBDD(PGconn *conn, const char *requete);
void inserer_image_simple(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData);
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData);
void viderBDD(PGconn *conn);
void fermerBDD(PGconn *conn);
int checkConnection(PGconn *conn);

// Fonctions encore vides
void recupererBlochain();
void creerCarteDansBDD();
void echangerCarteDansBDD();
void combattreCarteDansBDD();

#endif

