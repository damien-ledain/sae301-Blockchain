#ifndef BDD_H
#define BDD_H

#include <string.h>
#include <time.h>
#include <libpq-fe.h>

// Fonctions principales
PGconn* connexionBDD();
void afficheBDD(PGconn *conn);
int requeteBDD(PGconn *conn, const char *requete);
PGresult * requeteBDDReturnPGresult(PGconn *conn, const char *requete);
int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData);
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData);
int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char data[256], char prevHash[65], int nonce, char hash[65]);
int creerCarteDansBDD(PGconn *conn, char idCarte[64], char titreCarte[64], char atqCarte[64], char descriptionCarte[64], char pvCarte[64], char rareteCarte[64], char etatCarte[64], char idClient[64], char idImage[64]);
int viderBDD(PGconn *conn);
void fermerBDD(PGconn *conn);
int checkConnection(PGconn *conn);

// Fonctions encore vides
void recupererBlochain();
void echangerCarteDansBDD();
void combattreCarteDansBDD();

#endif

