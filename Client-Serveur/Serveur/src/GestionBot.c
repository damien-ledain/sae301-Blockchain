#include "../include/GestionBot.h"

int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp){
    if(atoi(idBot) < 0 || atoi(idBot) > 19){
        printf("Id du bot incorrect\n");
        return -1;
    }

    // échapper les apostrophes du titre
    char *escNom = malloc(strlen(nom)*2 + 1);
    PQescapeStringConn(conn, escNom, nom, strlen(nom), NULL);
    char *escIdentifiant = malloc(strlen(identifiant)*2 + 1);
    PQescapeStringConn(conn, escIdentifiant, identifiant, strlen(identifiant), NULL);
    char *escMDP = malloc(strlen(mdp)*2 + 1);
    PQescapeStringConn(conn, escMDP, mdp, strlen(mdp), NULL);

    char requete[1024];
    snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur = %s OR id_user = '%s';", idBot, escIdentifiant);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 0){ // C'est id est libre est les identifiants ne sont pas utilisés
        printf("L'id ou l'identifiants sont déjà utilisés\n");
        return -1;
    }
    
    pthread_mutex_lock(&lock);
    ajouterJoueurDansBDD(conn, idBot, escNom, escIdentifiant, escMDP, "true");
    pthread_mutex_unlock(&lock);

    printf("Inscription du bot %s\n", idBot);

    return 0;
}

int connexionBot(int idBot){
    if(getIdFreeBotByIdBot(idBot) != -1){ // Le bot est déjà connecté
        printf("Bot déjà connecté\n");
        return -1;
    }

    char requete[1024];
    snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur = %d AND est_bot = 't';", idBot);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){ // Si un bot n'est pas trouvé dans la BDD
        printf("Aucun compte bot trouvé dans la BDD avec ces identifiants\n");
        return -1;
    }

    if(nbBots >= MAX_BOTS){
        printf("Le nombre max d'ordi connectés est atteint : %d\n", MAX_BOTS);
        return -1;
    }
    pthread_mutex_lock(&lock);
    bots[nbBots].idBot = idBot;
    nbBots++;

    previentPourTousLesClientsUneConnexionClientDistant(idBot);
    pthread_mutex_unlock(&lock);

    return 0;
}

int deconnexionBot(int idBot){
    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbBots; i++) {
        if (bots[i].idBot == idBot) {
            bots[i] = bots[nbBots - 1];
            nbBots--;
        }
    }

    previentPourTousLesClientsUneDeconnexionClientDistant(idBot);
    pthread_mutex_unlock(&lock);

    return 0;
}

int getIdFreeBotByIdBot(int idBot) {
    for (int i = 0; i < MAX_BOTS; i++) {
        if (bots[i].idBot == idBot) {
            return i;
        }
    }
    return -1;  // pas trouvé
}

int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description){
    // Récupération des données de la Carte
    char idCarte[64];
    // Free id carte
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT MAX(id_carte) FROM Carte;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    int freeIdCarte = atoi(PQgetvalue(result, 0, 0)); // Récupérer l'id le plus haut
    if(freeIdCarte < 50) freeIdCarte = 50;
    freeIdCarte++; // Utiliser l'id suivant non utilisé
    pthread_mutex_unlock(&lock);
    snprintf(idCarte, sizeof(idCarte), "%d", freeIdCarte);

    char requeteAnnulerInsert[256];
    
    // Ajout de la Carte dans la BDD
    pthread_mutex_lock(&lock);
    if(creerCarteDansBDD(conn, idCarte, titreCarte, atq, description, pv, rarete, idImage) < 0){
        //printf("Erreur insertion carte dans BDD\n");
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Carte insérée dans la BDD\n");

    // Création du bloc creer carte
    char data[256];
    snprintf(data, sizeof(data), "CREER_CARTE%s%d%s%s%s%s", SEP, atoi(idBot), SEP, idCarte, SEP, titreCarte);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action creer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        // Annule la carte
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc creerCarte inséré dans la BDD\n");

    // Ajout l'Action creer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "CREER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annule la carte et le bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Carte WHERE id_carte = %s;", idCarte);
        requeteBDD(conn, requeteAnnulerInsert);
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action creerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc creerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    ajouterMainBot(idBot, idCarte);
    
    return 0;
}

int debloquerCarteBot(char *idBot, char *idCarte){
    // Récupération nom de la carte
    pthread_mutex_lock(&lock);

    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarteDebloquer = PQgetvalue(result, 0, 0);
    PQclear(result);

    char requeteAnnulerInsert[256];

    // Création du bloc debloquer carte
    char data[256];
    snprintf(data, sizeof(data), "DEBLOQUER_CARTE%s%s%s%s%s%s", SEP, idBot, SEP, idCarte, SEP, nomCarteDebloquer);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action debloquer carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc debloquerCarte inséré dans la BDD\n");

    // Ajout l'Action debloquer carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "DEBLOQUER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idBot), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action debloquerCarte insérée dans la BDD\n");

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc debloquerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);

    ajouterMainBot(idBot, idCarte);
    
    return 0;
}

int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idBot, char *idCarte2){
    char reponseEchange[64] = "true";
    char isSurCarteInexistante[64] = "false";

    // Affichage sur serveur
    //printf("Le bot %s accepte l'échange\n", idBot);
    

    // Envoyé le résultat à client 2
    char clientDeconnecte[256];
    snprintf(clientDeconnecte, sizeof(clientDeconnecte), "RESULTAT ECHANGER_CARTE\n%s\n%s\nfalse\n", reponseEchange, isSurCarteInexistante);
    send(client_socket, clientDeconnecte, strlen(clientDeconnecte), 0);

    char requeteAnnulerInsert[256];

    // Récupération nom des cartes
    pthread_mutex_lock(&lock);
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte1);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte1 = PQgetvalue(result, 0, 0);
    snprintf(requete, sizeof(requete), "SELECT nom FROM Carte WHERE id_carte = %s;", idCarte2);
    result = requeteBDDReturnPGresult(conn, requete);
    char *nomCarte2 = PQgetvalue(result, 0, 0);
    PQclear(result);

    // Création du bloc échanger carte
    char data[512];
    snprintf(data, sizeof(data), "ECHANGER_CARTE%s%s%s%s%s%s%s%s%s%s%s%s", SEP, idClient1, SEP, idCarte1, SEP, nomCarte1, SEP, idBot, SEP, idCarte2, SEP, nomCarte2);
    // échapper les apostrophes
    char *esc = malloc(strlen(data)*2 + 1);
    PQescapeStringConn(conn, esc, data, strlen(data), NULL);
    Block* newBlock = creerBloc(bc, data);
    
    // Ajout du Bloc de l'action echanger carte dans la BDD
    if(ajouterBlocDansBDD(conn, newBlock->index, newBlock->timestamp, esc, newBlock->prevHash, newBlock->nonce, newBlock->hash) < 0){
        //printf("Erreur insertion bloc dans BDD\n");
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Bloc echangerCarte inséré dans la BDD\n");

    // Ajout l'Action echanger carte dans la BDD
    char typeAction[20];
    snprintf(typeAction, sizeof(typeAction), "ECHANGER_CARTE");
    if(ajouterActionDansBDD(conn, typeAction, esc, newBlock->index, atoi(idClient1), atoi(idBot)) < 0){
        //printf("Erreur insertion action dans BDD\n");
        // Annuler Bloc
        snprintf(requeteAnnulerInsert, sizeof(requeteAnnulerInsert), "DELETE FROM Bloc WHERE id_bloc = %d;", newBlock->index);
        requeteBDD(conn, requeteAnnulerInsert);
        free(newBlock); // Evite fuite de mémoire
        pthread_mutex_unlock(&lock);
        return -1;
    }
    //printf("Action echangerCarte insérée dans la BDD\n");

    // Retire de la main les carte de chaque joueurs
    retirerMainDansBDD(conn, idCarte1, idClient1);
    retirerMainDansBDD(conn, idCarte2, idBot);

    // Ajoute dans la main du bot la carte echangée
    ajouterMainBot(idBot, idCarte1);

    // Ajout du Bloc dans la Blockchain
    insererBlocDansBlockchain(bc, newBlock);
    //printf("Bloc echangerCarte créé dans Blockchain\n");
    pthread_mutex_unlock(&lock);
    
    return 0;
}

int ajouterMainBot(char *idBot, char *idCarte){
    ajouterMainDansBDD(conn, idCarte, idBot);
    
    return 0;
}

int retirerMainBot(char *idBot, char *idCarte){
    retirerMainDansBDD(conn, idCarte, idBot);
    
    return 0;
}