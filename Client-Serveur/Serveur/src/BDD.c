// BDD.c
#include <stdio.h>
#include <stdlib.h>
#include "../include/BDD.h"

/*
 * Function: connexionBDD
 * ----------------------
 * Establishes a connection to the PostgreSQL database using the provided connection string.
 *
 * info_bdd: The connection string (e.g., "host=... dbname=... user=...").
 *
 * returns: A pointer to the PGconn object if successful, NULL otherwise.
 */
PGconn* connexionBDD(char *info_bdd) {
    PGconn *conn = PQconnectdb(info_bdd);

    if (checkConnection(conn) != 1) {
        fprintf(stderr, "Erreur de connexion à la BDD : %s\n", PQerrorMessage(conn));
        //PQfinish(conn);
        return NULL;
    }

    printf("Connexion réussie à PostgreSQL ! (%s)\n", PQdb(conn));
    return conn;
}

/*
 * Function: requeteBDD
 * --------------------
 * Executes a SQL query that does not return a dataset (INSERT, UPDATE, DELETE).
 *
 * conn: The database connection.
 * requete: The SQL query string.
 *
 * returns: 0 on success, -1 on error.
 */
int requeteBDD(PGconn *conn, const char *requete) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return - 1;
    }
    
    PGresult *res = PQexec(conn, requete);

    if (PQresultStatus(res) != PGRES_COMMAND_OK && PQresultStatus(res) != PGRES_TUPLES_OK) {
        fprintf(stderr, "Erreur dans la requête : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return -1;
    }
    PQclear(res);
    return 0;
}

/*
 * Function: requeteBDDReturnPGresult
 * ----------------------------------
 * Executes a SQL query and returns the result object (SELECT).
 *
 * conn: The database connection.
 * requete: The SQL query string.
 *
 * returns: A pointer to PGresult containing the data, or NULL on error.
 */
PGresult * requeteBDDReturnPGresult(PGconn *conn, const char *requete) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return NULL;
    }
    
    PGresult *res = PQexec(conn, requete);

    if (PQresultStatus(res) != PGRES_COMMAND_OK && PQresultStatus(res) != PGRES_TUPLES_OK) {
        fprintf(stderr, "Erreur dans la requête : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return NULL;
    }
    return res;
}

/*
 * Function: insererImageBDD
 * -------------------------
 * Inserts an image into the database. It handles escaping the binary data (bytea)
 * to ensure it can be safely stored in the SQL query.
 *
 * conn: The database connection.
 * idImage: The ID of the image.
 * fileName: The name of the file.
 * fileSize: The size of the file in bytes.
 * fileData: The binary content of the file.
 *
 * returns: 0 on success, -1 on error.
 */
int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData) {
    char path[64];
    snprintf(path, sizeof(path), "images_cartes/%s", fileName);
    
    if (checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return -1;
    }

    // Convert binary content to escaped SQL text
    size_t escapedLen;
    unsigned char *escapedData = PQescapeByteaConn(conn, fileData, fileSize, &escapedLen);
    if (!escapedData) {
        fprintf(stderr, "Erreur PQescapeByteaConn\n");
        return -1;
    }

    // Build the complete SQL query
    char *requete = malloc(escapedLen + 512);
    if (!requete) {
        fprintf(stderr, "Erreur malloc requete\n");
        PQfreemem(escapedData);
        return -1;
    }

    snprintf(requete, escapedLen + 512,
        "INSERT INTO Image (id, nom, taille, data) VALUES (%d, '%s', %ld, '%s');",
        idImage, fileName, fileSize, escapedData);

    // Execute the query
    PGresult *res = PQexec(conn, requete);
    if (PQresultStatus(res) != PGRES_COMMAND_OK) {
        fprintf(stderr, "Erreur insertion : %s", PQerrorMessage(conn));
        
        // Cleanup
        PQfreemem(escapedData);
        PQclear(res);
        free(requete);
        
        return -1;
    } else {
        //printf("Image insérée avec succès !\n");
        
        // Cleanup
        PQfreemem(escapedData);
        PQclear(res);
        free(requete);
        
        return 0;
    }
}

/*
 * Function: getIdImageBDD
 * -----------------------
 * Retrieves all image IDs from the database.
 *
 * conn: The database connection.
 *
 * returns: A PGresult containing the IDs.
 */
PGresult *getIdImageBDD(PGconn *conn){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id FROM Image;");

    return requeteBDDReturnPGresult(conn, requete);
}

/*
 * Function: recuperer_image
 * -------------------------
 * Fetches an image's data (name, size, binary content) from the DB by its ID.
 * Unescapes the bytea data back into binary format.
 *
 * conn: The database connection.
 * imageId: The ID of the image to retrieve.
 * fileName: Output pointer for the file name.
 * fileSize: Output pointer for the file size.
 * fileData: Output pointer for the binary data.
 *
 * returns: 0 on success, -1 on error.
 */
int recuperer_image(PGconn *conn, int imageId, char **fileName, long *fileSize, unsigned char **fileData) {
    if (!conn) return -1;

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom, taille, data FROM Image WHERE id = %d;", imageId);

    PGresult *res = PQexec(conn, requete);
    if (PQresultStatus(res) != PGRES_TUPLES_OK) {
        fprintf(stderr, "Erreur récupération image : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return -1;
    }

    if (PQntuples(res) != 1) {
        //printf("Aucune image trouvée avec id=%d\n", imageId);
        PQclear(res);
        return -1;
    }

    // --- Retrieve Name ---
    const char *name = PQgetvalue(res, 0, 0);
    *fileName = malloc(strlen(name) + 1);
    strcpy(*fileName, name);

    // --- Retrieve Size ---
    const char *sizeStr = PQgetvalue(res, 0, 1);
    *fileSize = atol(sizeStr);

    // --- Retrieve Data ---
    size_t dataLen;
    unsigned char *data = PQunescapeBytea((unsigned char*)PQgetvalue(res, 0, 2), &dataLen);
    if (!data) {
        fprintf(stderr, "Erreur PQunescapeBytea\n");
        PQclear(res);
        free(*fileName);
        return -1;
    }

    *fileData = data;
    *fileSize = dataLen;

    PQclear(res);
    return 0;
}

/*
 * Function: ajouterBlocDansBDD
 * ----------------------------
 * Inserts a mined block into the 'Bloc' table.
 */
int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char *data, char *prevHash, int nonce, char *hash) {
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Bloc VALUES (%d, %ld, '%s', '%s', %d, '%s')"
                                        ,idBloc, timestamp, data, prevHash, nonce, hash);

    return requeteBDD(conn, requete);
}

/*
 * Function: creerCarteDansBDD
 * ---------------------------
 * Inserts a new card into the 'Carte' table.
 */
int creerCarteDansBDD(PGconn *conn, char *idCarte, char *titreCarte, char *atqCarte, char *descriptionCarte, char *pvCarte, char *rareteCarte, char *idImage) {
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Carte VALUES (%s, '%s', %s, '%s', %s, '%s', %s)"
                                        ,idCarte, titreCarte, atqCarte, descriptionCarte, pvCarte, rareteCarte, idImage);

    return requeteBDD(conn, requete);
}

/*
 * Function: ajouterMainDansBDD
 * ----------------------------
 * Links a card to a player in the 'MainJoueur' table.
 */
int ajouterMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO MainJoueur VALUES (%s, %s)"
                                        ,idCarte, idJoueur);

    return requeteBDD(conn, requete);
}

/*
 * Function: retirerMainDansBDD
 * ----------------------------
 * Removes a specific card from a player's hand in the 'MainJoueur' table.
 * Returns -1 if no row was deleted (card not found in hand).
 */
int retirerMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "DELETE FROM MainJoueur WHERE id_carte = %s AND id_joueur = %s;", idCarte, idJoueur);
    
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    int lignes = atoi(PQcmdTuples(result));
    
    PQclear(result);
    
    if(lignes != 1) return -1;
    
    return 0;
}

/*
 * Function: nombreCarteDansMainDansBDD
 * ------------------------------------
 * Counts the number of cards currently in a player's hand.
 */
int nombreCarteDansMainDansBDD(PGconn *conn, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM MainJoueur WHERE id_joueur = %s;", idJoueur);
    
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    int nbCartes = PQntuples(result);
    
    PQclear(result);
    
    return nbCartes;
}

/*
 * Function: modifierNomDansBDD
 * ----------------------------
 * Updates the 'nom' field for a player in the 'Joueur' table.
 */
int modifierNomDansBDD(PGconn *conn, char *idJoueur, char *nom){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET nom = '%s' WHERE id_joueur = %s;"
                                        ,nom, idJoueur);

    return requeteBDD(conn, requete);
}

/*
 * Function: modifierCartePrefDansBDD
 * ----------------------------------
 * Updates the preferred card ID for a player.
 */
int modifierCartePrefDansBDD(PGconn *conn, char *idJoueur, char *idCarte){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET idCartePref = %s WHERE id_joueur = %s;"
                                        ,idCarte, idJoueur);

    return requeteBDD(conn, requete);
}

/*
 * Function: modifierImageProfilDansBDD
 * ------------------------------------
 * Updates the profile image ID for a player.
 */
int modifierImageProfilDansBDD(PGconn *conn, char *idJoueur, char *idImage){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET idImageProfil = %s WHERE id_joueur = %s;"
                                        ,idImage, idJoueur);

    return requeteBDD(conn, requete);
}

/*
 * Function: ajouterActionDansBDD
 * ------------------------------
 * Logs a game action into the 'Action' table linked to a specific block.
 */
int ajouterActionDansBDD(PGconn *conn, char *typeAction, char *data, int idBloc, int joueurSource, int joueurCible){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Action (type_action, data, id_bloc, joueur_source, joueur_cible) VALUES ('%s', '%s', %d, %d, %d)"
                                        ,typeAction, data, idBloc, joueurSource, joueurCible);

    return requeteBDD(conn, requete);
}

/*
 * Function: ajouterJoueurDansBDD
 * ------------------------------
 * Registers a new player or bot into the 'Joueur' table.
 */
int ajouterJoueurDansBDD(PGconn *conn, char *idJoueur, char *nomClient, char *idClient, char *mdpClient, char *estBot){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Joueur (id_joueur, nom, id_user, mot_de_passe, est_bot) VALUES ('%s', '%s', '%s', '%s', %s)"
                                        , idJoueur, nomClient, idClient, mdpClient, estBot);

    return requeteBDD(conn, requete);
}

/*
 * Function: fermerBDD
 * -------------------
 * Closes the active database connection.
 */
void fermerBDD(PGconn *conn) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return;
    }
    
    PQfinish(conn);
    printf("Déconnexion de la base de données.\n");
}

/*
 * Function: checkConnection
 * -------------------------
 * Verifies the status of the PostgreSQL connection.
 *
 * returns: 
 * 1  : Connection OK
 * -1  : Connection pointer is NULL
 * -2  : Connection status is bad
 */
int checkConnection(PGconn *conn) {
    if (conn == NULL) {
        // No connection object
        return -1;
    }

    if (PQstatus(conn) == CONNECTION_OK) {
        // Connected to DB
        return 1;
    } else {
        // Connection issue
        return -2;
    }
    return 0;
}

/*
 * Function: viderBDD
 * ------------------
 * Drops all main tables (Clean slate). 
 * Use with caution as it destroys all data.
 */
int viderBDD(PGconn *conn){
    char requete[256];
    snprintf(requete, sizeof(requete), "DROP TABLE IF EXISTS mainjoueur CASCADE; DROP TABLE IF EXISTS action CASCADE; DROP TABLE IF EXISTS bloc CASCADE; DROP TABLE IF EXISTS joueur CASCADE; DROP TABLE IF EXISTS carte CASCADE; DROP TABLE IF EXISTS image CASCADE;");

    if(requeteBDD(conn, requete) < 0){
        printf("Erreur dans les suppressions des lignes de la BDD\n");
        return -1;
    }

    printf("Suppressions des tables de la BDD réussis\n");
    return 0;
}

