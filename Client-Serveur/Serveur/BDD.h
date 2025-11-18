#ifndef BDD_H
#define BDD_H

#include <string.h>
#include <time.h>
#include <libpq-fe.h>

// Fonctions principales
PGconn* connexionBDD();
int requeteBDD(PGconn *conn, const char *requete);
PGresult * requeteBDDReturnPGresult(PGconn *conn, const char *requete);

// Fonctions Action
int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData);
PGresult *getIdImageBDD(PGconn *conn);
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData);
int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char data[256], char prevHash[65], int nonce, char hash[65]);
int creerCarteDansBDD(PGconn *conn, char idCarte[64], char titreCarte[64], char atqCarte[64], char descriptionCarte[64], char pvCarte[64], char rareteCarte[64], char etatCarte[64], char idClient[64], char idImage[64]);
int ajouterMainDansBDD(PGconn *conn, char idCarte[64], char idJoueur[64]);
int retirerMainDansBDD(PGconn *conn, char idCarte[64], char idJoueur[64]);
int modifierNomDansBDD(PGconn *conn, char idJoueur[64], char nom[64]);
int modifierCartePrefDansBDD(PGconn *conn, char idJoueur[64], char idCarte[64]);
int modifierImageProfilDansBDD(PGconn *conn, char idJoueur[64], char idImage[64]);
int ajouterActionDansBDD(PGconn *conn, char typeAction[20], char data[256], int idBloc, int joueurSource, int joueurCible);
int ajouterJoueurDansBDD(PGconn *conn, char nomClient[50], char idClient[50], char mdpClient[255], char estBot[5]);

// Fonctions techniques BDD
void afficheBDD(PGconn *conn);
int viderBDD(PGconn *conn);
void fermerBDD(PGconn *conn);
int checkConnection(PGconn *conn);

// Fonctions encore vides
void recupererBlochain();
void echangerCarteDansBDD();
void combattreCarteDansBDD();

#endif

