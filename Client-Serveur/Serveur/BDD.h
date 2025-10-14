#ifndef BDD_H
#define BDD_H

#include <libpq-fe.h>

// Fonctions principales
PGconn* connexionBDD();
void afficheBDD(PGconn *conn);
void requeteBDD(PGconn *conn, const char *requete);
void inserer_image_simple(PGconn *conn, const char *fileName, long fileSize, unsigned char *fileData);
void viderBDD(PGconn *conn);
void fermerBDD(PGconn *conn);
int checkConnection(PGconn *conn);

// Fonctions encore vides
void recupererBlochain();
void creerCarteDansBDD();
void echangerCarteDansBDD();
void combattreCarteDansBDD();

#endif

