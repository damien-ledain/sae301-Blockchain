#include <stdio.h>
#include <stdlib.h>
#include "../include/BDD.h"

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

void afficheBDD(PGconn *conn) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return;
    }
    
    PGresult *res = PQexec(conn, "SELECT id, nom, prenom, age FROM personne ORDER BY id;");

    if (PQresultStatus(res) != PGRES_TUPLES_OK) {
        fprintf(stderr, "Erreur dans la requête : %s\n", PQerrorMessage(conn));
        PQclear(res);
        PQfinish(conn);
        exit(1);
    }

    int nrows = PQntuples(res);
    int ncols = PQnfields(res);

    // En-tête
    for (int i = 0; i < ncols; i++) {
        printf(" %-12s", PQfname(res, i));
        if (i < ncols - 1) printf("|");
    }
    printf("\n");

    // Ligne de séparation
    for (int i = 0; i < ncols; i++) {
        printf("--------------");
        if (i < ncols - 1) printf("+");
    }
    printf("\n");

    // Données
    for (int i = 0; i < nrows; i++) {
        for (int j = 0; j < ncols; j++) {
            printf(" %-12s", PQgetvalue(res, i, j));
            if (j < ncols - 1) printf("|");
        }
        printf("\n");
    }

    PQclear(res);
}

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

int insererImageBDD(PGconn *conn, int idImage, const char *fileName, long fileSize, unsigned char *fileData) {
    char path[64];
    snprintf(path, sizeof(path), "images_cartes/%s", fileName);
    
    if (checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return -1;
    }

    // Convertir le contenu binaire en texte SQL échappé
    size_t escapedLen;
    unsigned char *escapedData = PQescapeByteaConn(conn, fileData, fileSize, &escapedLen);
    if (!escapedData) {
        fprintf(stderr, "Erreur PQescapeByteaConn\n");
        return -1;
    }

    // Construire la requête SQL complète
    char *requete = malloc(escapedLen + 512);
    if (!requete) {
        fprintf(stderr, "Erreur malloc requete\n");
        PQfreemem(escapedData);
        return -1;
    }

    snprintf(requete, escapedLen + 512,
        "INSERT INTO Image (id, nom, taille, data) VALUES (%d, '%s', %ld, '%s');",
        idImage, fileName, fileSize, escapedData);

    // Exécuter la requête
    PGresult *res = PQexec(conn, requete);
    if (PQresultStatus(res) != PGRES_COMMAND_OK) {
        fprintf(stderr, "Erreur insertion : %s", PQerrorMessage(conn));
        
        // Libérations
        PQfreemem(escapedData);
        PQclear(res);
        free(requete);
        
        return -1;
    } else {
        printf("Image insérée avec succès !\n");
        
        // Libérations
        PQfreemem(escapedData);
        PQclear(res);
        free(requete);
        
        return 0;
    }
}

PGresult *getIdImageBDD(PGconn *conn){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id FROM Image;");

    return requeteBDDReturnPGresult(conn, requete);
}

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
        printf("Aucune image trouvée avec id=%d\n", imageId);
        PQclear(res);
        return -1;
    }

    // --- Récupérer le nom ---
    const char *name = PQgetvalue(res, 0, 0);
    *fileName = malloc(strlen(name) + 1);
    strcpy(*fileName, name);

    // --- Récupérer la taille ---
    const char *sizeStr = PQgetvalue(res, 0, 1);
    *fileSize = atol(sizeStr);

    // --- Récupérer les données ---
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

int ajouterBlocDansBDD(PGconn *conn, int idBloc, time_t timestamp, char *data, char *prevHash, int nonce, char *hash) {
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Bloc VALUES (%d, %ld, '%s', '%s', %d, '%s')"
                                        ,idBloc, timestamp, data, prevHash, nonce, hash);

    return requeteBDD(conn, requete);
}

int creerCarteDansBDD(PGconn *conn, char *idCarte, char *titreCarte, char *atqCarte, char *descriptionCarte, char *pvCarte, char *rareteCarte, char *idImage) {
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Carte VALUES (%s, '%s', %s, '%s', %s, '%s', %s)"
                                        ,idCarte, titreCarte, atqCarte, descriptionCarte, pvCarte, rareteCarte, idImage);

    return requeteBDD(conn, requete);
}

int ajouterMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO MainJoueur VALUES (%s, %s)"
                                        ,idCarte, idJoueur);

    return requeteBDD(conn, requete);
}

int retirerMainDansBDD(PGconn *conn, char *idCarte, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "DELETE FROM MainJoueur WHERE id_carte = %s AND id_joueur = %s;", idCarte, idJoueur);
    
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    int lignes = atoi(PQcmdTuples(result));
    
    PQclear(result);
    
    if(lignes != 1) return -1;
    
    return 0;
}

int nombreCarteDansMainDansBDD(PGconn *conn, char *idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM MainJoueur WHERE id_joueur = %s;", idJoueur);
    
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    int nbCartes = PQntuples(result);
    
    PQclear(result);
    
    return nbCartes;
}

int modifierNomDansBDD(PGconn *conn, char *idJoueur, char *nom){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET nom = '%s' WHERE id_joueur = %s;"
                                        ,nom, idJoueur);

    return requeteBDD(conn, requete);
}
int modifierCartePrefDansBDD(PGconn *conn, char *idJoueur, char *idCarte){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET idCartePref = %s WHERE id_joueur = %s;"
                                        ,idCarte, idJoueur);

    return requeteBDD(conn, requete);
}
int modifierImageProfilDansBDD(PGconn *conn, char *idJoueur, char *idImage){
    char requete[256];
    snprintf(requete, sizeof(requete), "UPDATE joueur SET idImageProfil = %s WHERE id_joueur = %s;"
                                        ,idImage, idJoueur);

    return requeteBDD(conn, requete);
}

int ajouterActionDansBDD(PGconn *conn, char *typeAction, char *data, int idBloc, int joueurSource, int joueurCible){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Action (type_action, data, id_bloc, joueur_source, joueur_cible) VALUES ('%s', '%s', %d, %d, %d)"
                                        ,typeAction, data, idBloc, joueurSource, joueurCible);

    return requeteBDD(conn, requete);
}

int ajouterJoueurDansBDD(PGconn *conn, char *idJoueur, char *nomClient, char *idClient, char *mdpClient, char *estBot){
    char requete[256];
    snprintf(requete, sizeof(requete), "INSERT INTO Joueur (id_joueur, nom, id_user, mot_de_passe, est_bot) VALUES ('%s', '%s', '%s', '%s', %s)"
                                        , idJoueur, nomClient, idClient, mdpClient, estBot);

    return requeteBDD(conn, requete);
}

void fermerBDD(PGconn *conn) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return;
    }
    
    PQfinish(conn);
    printf("Déconnexion de la base de données.\n");
}

int checkConnection(PGconn *conn) {
    if (conn == NULL) {
        // Aucune connexion
        return -1;
    }

    if (PQstatus(conn) == CONNECTION_OK) {
        // Connecté à la BDD
        return 1;
    } else {
        // Problème de connection
        return -2;
    }
    return 0;
}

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

