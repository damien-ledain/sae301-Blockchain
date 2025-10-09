#include <stdio.h>
#include <stdlib.h>
#include "BDD.h"

PGconn* connexionBDD() {
    const char *conninfo = "host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629";

    PGconn *conn = PQconnectdb(conninfo);

    if(checkConnection(conn) != 1) {
        fprintf(stderr, "Erreur de connexion : %s\n", PQerrorMessage(conn));
        PQfinish(conn);
        exit(1);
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

void requeteBDD(PGconn *conn, const char *requete) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return;
    }
    
    PGresult *res = PQexec(conn, requete);

    if (PQresultStatus(res) != PGRES_COMMAND_OK && PQresultStatus(res) != PGRES_TUPLES_OK) {
        fprintf(stderr, "Erreur dans la requête : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return;
    }

    printf("Requête exécutée avec succès.\n");
    PQclear(res);
}

void viderBDD(PGconn *conn) {
    if(checkConnection(conn) != 1) {
        printf("Problème de connexion BDD\n");
        return;
    }
    
    PGresult *res = PQexec(conn, "DELETE FROM personne;");

    if (PQresultStatus(res) != PGRES_COMMAND_OK) {
        fprintf(stderr, "Erreur lors de la suppression : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return;
    }

    printf("Table 'personne' vidée avec succès.\n");
    PQclear(res);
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

// Fonctions à venir
void recupererBlochain() {}
void creerCarteDansBDD() {}
void echangerCarteDansBDD() {}
void combattreCarteDansBDD() {}

