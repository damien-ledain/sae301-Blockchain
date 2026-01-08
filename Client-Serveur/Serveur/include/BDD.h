#ifndef BDD_H
#define BDD_H

#include <string.h>
#include <time.h>
#include <libpq-fe.h>

// --- Core Database Functions ---

/* Connects to PostgreSQL. */
PGconn* connexionBDD(char *info_bdd);

/* Executes a query without return (INSERT/UPDATE/DELETE). */
int requeteBDD(PGconn *conn, const char *requete);

/* Executes a query and returns results (SELECT). */
PGresult * requeteBDDReturnPGresult(PGconn *conn, const char *requete);


// --- Data Insertion & Modification ---

/* Inserts binary image data. */
int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData);

/* Inserts a mined block. */
int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char *data, char *prevHash, int nonce, char *hash);

/* Creates a new card entry. */
int creerCarteDansBDD(PGconn *conn, char *idCarte, char *titreCarte, char *atqCarte, char *descriptionCarte, char *pvCarte, char *rareteCarte, char *idImage);

/* Adds a card to a player's hand. */
int ajouterMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur);

/* Removes a card from a player's hand. */
int retirerMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur);

/* Inserts an action log linked to a block. */
int ajouterActionDansBDD(PGconn *conn, char *typeAction, char *data, int idBloc, int joueurSource, int joueurCible);

/* Registers a new player or bot. */
int ajouterJoueurDansBDD(PGconn *conn, char *idJoueur, char *nomClient, char *idClient, char *mdpClient, char *estBot);

/* Updates player profile fields. */
int modifierNomDansBDD(PGconn *conn, char *idJoueur, char *nom);
int modifierCartePrefDansBDD(PGconn *conn, char *idJoueur, char *idCarte);
int modifierImageProfilDansBDD(PGconn *conn, char *idJoueur, char *idImage);


// --- Data Retrieval ---

/* Gets all Image IDs. */
PGresult *getIdImageBDD(PGconn *conn);

/* Retrieves image binary data and metadata. */
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData);

/* counts cards in a player's hand. */
int nombreCarteDansMainDansBDD(PGconn *conn, char *idJoueur);


// --- Technical & Maintenance Functions ---

/* Debug: displays DB info. */
void afficheBDD(PGconn *conn);

/* Drops all tables (Reset). */
int viderBDD(PGconn *conn);

/* Closes connection. */
void fermerBDD(PGconn *conn);

/* Checks connection status (1=OK, -1=NULL, -2=BAD). */
int checkConnection(PGconn *conn);

#endif