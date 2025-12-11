#include "Blockchain.h"
#include <stdio.h>

int main() {
    Blockchain* bc = creerBlockchain();

    creerBloc(bc, "Deuxième bloc");
    creerBloc(bc, "Troisième bloc");
    creerBloc(bc, "Quatrième bloc");

    afficheBlockchain(bc);

    printf("\n--- Vérification de la blockchain ---\n");
    verificationBlockchain(bc);

    // Test : modification du hash pour invalider
    bc->head->next->hash[0] = 'A';
    printf("\n--- Vérification après corruption ---\n");
    verificationBlockchain(bc);

    libereBlockchain(bc);
    return 0;
}

