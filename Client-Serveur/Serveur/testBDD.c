#include <stdio.h>
#include "BDD.h"

int main() {
    PGconn *conn = connexionBDD();

    printf("\n--- Contenu initial de la table ---\n");
    afficheBDD(conn);

    printf("\n--- Test d'une requête INSERT ---\n");
    requeteBDD(conn, "INSERT INTO personne (nom, prenom, age) VALUES ('Le Dain', 'Damien', 20), ('Lassauniere', 'Nathan', 20);");

    printf("\n--- Table après insertion ---\n");
    afficheBDD(conn);

    printf("\n--- Vidage de la table ---\n");
    viderBDD(conn);

    printf("\n--- Table après vidage ---\n");
    afficheBDD(conn);

    fermerBDD(conn);
    return 0;
}

