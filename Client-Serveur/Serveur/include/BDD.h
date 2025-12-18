#ifndef BDD_H
#define BDD_H

#include <string.h>
#include <time.h>
#include <libpq-fe.h>

// Fonctions principales
PGconn* connexionBDD(char *info_bdd);
int requeteBDD(PGconn *conn, const char *requete);
PGresult * requeteBDDReturnPGresult(PGconn *conn, const char *requete);

// Fonctions Action
int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData);
PGresult *getIdImageBDD(PGconn *conn);
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData);
int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char *data, char *prevHash, int nonce, char *hash);
int creerCarteDansBDD(PGconn *conn, char *idCarte, char *titreCarte, char *atqCarte, char *descriptionCarte, char *pvCarte, char *rareteCarte, char *idImage);
int ajouterMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur);
int retirerMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur);
int nombreCarteDansMainDansBDD(PGconn *conn, char *idJoueur);
int modifierNomDansBDD(PGconn *conn, char *idJoueur, char *nom);
int modifierCartePrefDansBDD(PGconn *conn, char *idJoueur, char *idCarte);
int modifierImageProfilDansBDD(PGconn *conn, char *idJoueur, char *idImage);
int ajouterActionDansBDD(PGconn *conn, char *typeAction, char *data, int idBloc, int joueurSource, int joueurCible);
int ajouterJoueurDansBDD(PGconn *conn, char *idJoueur, char *nomClient, char *idClient, char *mdpClient, char *estBot);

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

