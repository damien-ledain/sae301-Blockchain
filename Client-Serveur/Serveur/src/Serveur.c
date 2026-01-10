// Serveur.c
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/socket.h>
#include <arpa/inet.h>

#include "../include/Serveur.h"
#include "../include/Thread.h"
#include "../include/Blockchain.h"
#include "../include/BDD.h"

#include "../include/GestionBot.h"

/*
 * Compilation command:
 * gcc Serveur.c Thread.c Blockchain.c BDD.c -o serveur -lcrypto -I/usr/include/postgresql -lpq -pthread
 *
 * Makefile usage:
 * make run DB_INFO="host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"
 */

Client clients[MAX_CLIENTS];
int nbClients = 0;
Bot bots[MAX_BOTS];
int nbBots = 0;
pthread_mutex_t lock = PTHREAD_MUTEX_INITIALIZER;
int server_fd;
Blockchain* bc;
pthread_t command_thread;
PGconn *conn;
char *info_bdd;

// ========== CLIENT MANAGEMENT ==========

/*
 * Function: stopServeur
 * ---------------------
 * Stops the server gracefully. It disconnects all active clients,
 * cleans up the blockchain memory, closes the server socket, and exits.
 */
void stopServeur() {
    pthread_mutex_lock(&lock);
    
    // Iterate through all clients to notify them and close their sockets
    for (int i = 0; i < nbClients; i++) {
        char msg[] = "Serveur fermé. Déconnexion...\n";
        send(clients[i].socketClient, msg, strlen(msg), 0);
        close(clients[i].socketClient);
    }
    
    nbClients = 0;
    pthread_mutex_unlock(&lock);
    libereBlockchain(bc);
    printf("Blockchain libérée\n");
    printf("Arrêt du serveur...\n");
    close(server_fd);
    exit(0);
}

/*
 * Function: get_id_by_socket
 * --------------------------
 * Retrieves the client ID associated with a specific socket file descriptor.
 *
 * socketClient: The socket descriptor to search for.
 *
 * returns: The client ID if found, otherwise -1.
 */
int get_id_by_socket(int socketClient) {
    if (socketClient <= 0) return -1;

    pthread_mutex_lock(&lock);

    for (int i = 0; i < nbClients; i++) {
        if (clients[i].socketClient == socketClient && clients[i].idClient > 0) {
            int id = clients[i].idClient;
            pthread_mutex_unlock(&lock);
            return id;
        }
    }

    pthread_mutex_unlock(&lock);
    return -1;
}

/*
 * Function: get_socket_by_id
 * --------------------------
 * Retrieves the socket file descriptor associated with a specific client ID.
 *
 * id: The client ID to search for.
 *
 * returns: The socket descriptor if found, otherwise -1.
 */
int get_socket_by_id(int id) {
    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbClients; i++) {
        if (clients[i].idClient == id) {
            int sock = clients[i].socketClient;
            pthread_mutex_unlock(&lock);
            return sock;
        }
    }
    pthread_mutex_unlock(&lock);
    return -1;
}

/*
 * Function: getIdActiveClientByIdJoueur
 * -------------------------------------
 * Finds the index in the 'clients' array for a given player ID.
 *
 * idJoueur: The player ID (database ID).
 *
 * returns: The index in the clients array if active, otherwise -1.
 */
int getIdActiveClientByIdJoueur(int idJoueur) {
    for (int i = 0; i < MAX_CLIENTS; i++) {
        if (clients[i].idClient == idJoueur) {
            return i;
        }
    }
    return -1; // Not found
}

/*
 * Function: get_free_id
 * ---------------------
 * Finds the lowest available ID that is not currently assigned to a client.
 *
 * returns: A free ID (int), or -1 if no ID is available.
 */
int get_free_id() {
    for (int i = 1; i <= MAX_CLIENTS; i++) {
        int used = 0;
        for (int j = 0; j < nbClients; j++) {
            if (clients[j].idClient == i) {
                used = 1;
                break;
            }
        }
        if (!used) return i;
    }
    return -1;
}

/*
 * Function: verificationConnexion
 * -------------------------------
 * Accepts a new incoming connection request. Checks if the server has reached
 * maximum capacity before accepting. Launches a thread to handle the client.
 *
 * address: Structure containing the client's address information.
 * addrlen: Size of the address structure.
 *
 * returns: 1 if connection was accepted and thread started, 0 otherwise.
 */
int verificationConnexion(struct sockaddr_in address, int addrlen) {
    int *new_socket = malloc(sizeof(int));
    if (!new_socket) {
        perror("malloc failed");
        return 0;
    }

    *new_socket = accept(server_fd, (struct sockaddr *)&address, (socklen_t *)&addrlen);
    if (*new_socket < 0) {
        perror("accept failed");
        free(new_socket);
        return 0;
    }

    pthread_mutex_lock(&lock);
    if (nbClients >= MAX_CLIENTS) {
        pthread_mutex_unlock(&lock);
        char *msg = "Connexion refusée : trop de clients connectés.\n";
        send(*new_socket, msg, strlen(msg), 0);
        close(*new_socket);
        free(new_socket);
        printf("Nouvelle connexion client refusée (trop de clients)\n");
        return 0;
    }
    pthread_mutex_unlock(&lock);

    printf("Nouvelle connexion client acceptée\n");
    creerThread(handle_client, new_socket);
    return 1;
}

/*
 * Function: remove_client
 * -----------------------
 * Removes a client from the active list and shifts the array to fill the gap.
 * Also handles bot liberation and notifies other clients.
 *
 * id: The ID of the client to remove.
 */
void remove_client(int id) {
    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbClients; i++) {
        if (clients[i].idClient == id) {
            clients[i] = clients[nbClients - 1];
            nbClients--;
        }
    }
    // Free any bot that might be currently interacting with this client
    libereLeBotOccupeAvecCeClient(id);

    // Notify other clients that this client has disconnected
    previentPourTousLesClientsUneDeconnexionClientDistant(id);
    pthread_mutex_unlock(&lock);
}

/*
 * Function: libereLeBotOccupeAvecCeClient
 * ---------------------------------------
 * Checks if any bot is currently occupied by the specified client ID
 * and frees the bot if so.
 *
 * idClient: The ID of the client.
 */
void libereLeBotOccupeAvecCeClient(int idClient){
    for (int i = 0; i < nbBots; i++) {
        if(bots[i].isOccupied == 1){ // Est occupé
            if(bots[i].idOccupiedWithClient == idClient){ // Avec ce client
                bots[i].isOccupied = 0;
                bots[i].idOccupiedWithClient = 0;
                previentPourTousLesClientsUneConnexionClientDistant(bots[i].idBot);
            }
        }
    }
}

/*
 * Function: previentPourTousLesClientsUneConnexionClientDistant
 * -------------------------------------------------------------
 * Broadcasts a message to all connected clients notifying them that a 
 * remote client (or bot) has connected.
 *
 * id: The ID of the client/bot that connected.
 */
void previentPourTousLesClientsUneConnexionClientDistant(int id){
    char connexionClient[256];
    snprintf(connexionClient, sizeof(connexionClient), "CONNEXION_CLIENT_DISTANT\n");
    for (int i = 0; i < nbClients; i++) {
        // Send to all clients except the one triggering the event
        if(clients[i].idClient != id){
            send(clients[i].socketClient, connexionClient, strlen(connexionClient), 0);
        }
    }
}

/*
 * Function: previentPourTousLesClientsUneDeconnexionClientDistant
 * ---------------------------------------------------------------
 * Broadcasts a message to all connected clients notifying them that a 
 * remote client has disconnected.
 *
 * id: The ID of the client that disconnected.
 */
void previentPourTousLesClientsUneDeconnexionClientDistant(int id){
    char deconnexionClient[256];
    snprintf(deconnexionClient, sizeof(deconnexionClient), "DECONNEXION_CLIENT_DISTANT\n%d\n", id);
    for (int i = 0; i < nbClients; i++) {
        // Send to all clients except the one triggering the event
        if(clients[i].idClient != id){
            send(clients[i].socketClient, deconnexionClient, strlen(deconnexionClient), 0);
        }
    }
}

/*
 * Function: verificationBlockchainVide
 * ------------------------------------
 * Checks the database to see if the Blockchain is empty.
 * If empty (Cold Start): Initializes the Genesis block and saves it to DB.
 * If not empty (Hot Start): Loads the entire Blockchain from the DB into memory.
 */
void verificationBlockchainVide(){
    char requete[256];
    int nbLignes;
    snprintf(requete, sizeof(requete), "SELECT * FROM Bloc");
    PGresult *res = requeteBDDReturnPGresult(conn, requete);
    if(!res){
        printf("Problème Blockchain de la BDD\n");
    }
    else{
        nbLignes = PQntuples(res);
        if(nbLignes == 0){ // Blockchain is empty (cold start)
            // Add Genesis block
            Block* Genesis = bc->head;
            ajouterBlocDansBDD(conn, Genesis->index, Genesis->timestamp, Genesis->data, Genesis->prevHash, Genesis->nonce, Genesis->hash);
        }
        else{
            // Recover Blockchain from DB (hot start)
            free(bc->head);
            bc->head = bc->tail = NULL;
            bc->length = 0;

            char requete[] = "SELECT * FROM Bloc ORDER BY id_bloc ASC;";
            PGresult *result = requeteBDDReturnPGresult(conn, requete);

            Block *newBloc;

            for(int i = 0; i<PQntuples(result); i++){
                newBloc = malloc(sizeof(Block));

                newBloc->index = atoi(PQgetvalue(result, i, 0));
                newBloc->timestamp = atoll(PQgetvalue(result, i, 1));
                snprintf(newBloc->data, sizeof(newBloc->data), "%s", PQgetvalue(result, i, 2));
                snprintf(newBloc->prevHash, sizeof(newBloc->prevHash), "%s", PQgetvalue(result, i, 3));
                newBloc->nonce = atoi(PQgetvalue(result, i, 4));
                snprintf(newBloc->hash, sizeof(newBloc->hash), "%s", PQgetvalue(result, i, 5));
                newBloc->next = NULL;

                insererBlocDansBlockchain(bc, newBloc);
            }

            PQclear(result);
            printf("Récupération de la Blockchain\n");
        }
    }
}

/*
 * Function: traiterImageLocal
 * ---------------------------
 * Reads an image file from the disk and inserts its binary data into the database.
 *
 * conn: The PostgreSQL connection object.
 * idImage: The ID to assign to the image.
 * fileName: The name of the file.
 * img: File pointer to the open image file.
 */
void traiterImageLocal(PGconn *conn, int idImage, const char *fileName, FILE *img) {
    // Read the entire file
    fseek(img, 0, SEEK_END);
    long size = ftell(img);
    rewind(img);

    unsigned char *data = malloc(size);
    fread(data, 1, size, img);
    fclose(img);

    // Send image data to the DB
    insererImageBDD(conn, idImage, fileName, size, data);

    free(data);
}

/*
 * Function: envoyerImagesOriginalesManquantes
 * -------------------------------------------
 * Locates the local file corresponding to a missing image ID and uploads it.
 *
 * idImageOriginaleManquante: The ID of the image missing from the DB.
 */
void envoyerImagesOriginalesManquantes(int idImageOriginaleManquante){
    char dossierPath[] = "data/images_cartes/";
    char fileName[256];
    char imagePath[512];
    char idImageStr[16];  // pour stocker la partie numérique
    int idImage;

    snprintf(fileName, sizeof(fileName), "%d.png", idImageOriginaleManquante);
    snprintf(imagePath, sizeof(imagePath), "%s%s", dossierPath, fileName);

    FILE *img = fopen(imagePath, "rb");
    if (!img) {
        perror("Erreur ouverture image");
        return;
    }

    // Extract ID
    int i = 0;
    while (fileName[i] != '.' && fileName[i] != '\0') {
        idImageStr[i] = fileName[i];
        i++;
    }
    idImageStr[i] = '\0'; // Null-terminate the string

    // Convert to int
    idImage = atoi(idImageStr);

    traiterImageLocal(conn, idImage, fileName, img);
}

/*
 * Function: verificationImagesOriginalesManquantes
 * ------------------------------------------------
 * Checks the database for missing original images (IDs 1-50).
 * If images are missing, it triggers the upload process for each.
 */
void verificationImagesOriginalesManquantes(){
    // SQL Query to get all IDs of missing original images
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT i AS missing_id FROM generate_series(1, 50) AS s(i) WHERE i NOT IN (SELECT id FROM Image);");
    PGresult *res = requeteBDDReturnPGresult(conn, requete);

    int nbLignes = PQntuples(res);
    if(nbLignes > 0){ // Missing images found
        int idImageOriginaleManquante;
        for(int i = 0; i<nbLignes; i++){
            idImageOriginaleManquante = atoi(PQgetvalue(res, i, 0));

            envoyerImagesOriginalesManquantes(idImageOriginaleManquante);
        }
        printf("Récupération de %d images Originales manquante\n", nbLignes);
    }
    else{printf("La BDD n'a pas d'images Originales manquantes\n");}
    PQclear(res);
}

/*
 * Function: executeSQLFile
 * ------------------------
 * Reads and executes the contents of a .sql file against the database.
 *
 * filename: Path to the .sql file.
 */
void executeSQLFile(char *filename){
    FILE *file = fopen(filename, "r");
    if (!file) {
        fprintf(stderr, "Erreur : impossible d'ouvrir le fichier %s\n", filename);
        return;
    }

    fseek(file, 0, SEEK_END);
    long filesize = ftell(file);
    fseek(file, 0, SEEK_SET);

    char *sql = malloc(filesize + 1);
    if (!sql) {
        printf("Problème d'allocation pour la requête de carte.sql\n");
        fclose(file);
        return;
    }

    fread(sql, 1, filesize, file);
    sql[filesize] = '\0';
    fclose(file);

    PGresult *res = requeteBDDReturnPGresult(conn, sql);
    free(sql);

    if (PQresultStatus(res) != PGRES_COMMAND_OK) {
        fprintf(stderr, "Erreur lors de l'exécution du fichier SQL : %s\n", PQerrorMessage(conn));
        PQclear(res);
        return;
    }

    PQclear(res);
    return;
}

/*
 * Function: verificationCartesOriginalesManquantes
 * ------------------------------------------------
 * Checks if the original cards (1-50) exist in the database.
 * If not, it runs the 'carte.sql' script to insert them.
 */
void verificationCartesOriginalesManquantes() {
    char *requete = "SELECT id_carte FROM Carte WHERE 1 <= id_carte AND id_carte <= 50;";
    PGresult *allCarteOriginale = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(allCarteOriginale) != 50){
        PQclear(allCarteOriginale);
        char *filename = "scripts/carte.sql";
        executeSQLFile(filename);
        printf("Insertion des cartes originales effectuée avec succés\n");
        return;
    }

    PQclear(allCarteOriginale);
    printf("La BDD n'a pas de cartes Originales manquantes\n");
    return;
}

/*
 * Function: verificationTablesManquantes
 * --------------------------------------
 * Checks if the required tables exist in the public schema.
 * If tables are missing, it runs 'init.sql' to create them.
 */
void verificationTablesManquantes() {
    char *requete = "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('image', 'carte', 'joueur', 'bloc', 'action', 'mainjoueur');";
    PGresult *allTables = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(allTables) != 6){
        PQclear(allTables);
        char *filename = "scripts/init.sql";
        executeSQLFile(filename);
        printf("Création des tables effectuée avec succés\n");
        return;
    }

    PQclear(allTables);
    printf("La BDD n'a pas de tables manquantes\n");
    return;
}

/*
 * Function: verificationConnexionBot
 * ----------------------------------
 * Verifies if bots (IDs 1-5) are registered and connected.
 * If not registered, it creates their accounts and assigns starter cards.
 * Finally, it logs them in properly in the server structure.
 */
void verificationConnexionBot(){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur > 0 AND id_joueur < 5;");
    PGresult *result = requeteBDDReturnPGresult(conn, requete);
    if (PQntuples(result) == 0) { // If no bot 1-5 is registered
        char nom[32];
        char login[32];
        char idBotStr[8];
        char idCarteStr[8];

        for (int idBot = 1; idBot <= 5; idBot++) {

            // Bot Registration
            snprintf(nom, sizeof(nom), "Bot%d", idBot);
            snprintf(login, sizeof(login), "bot%d", idBot);
            // Bot ID as string
            snprintf(idBotStr, sizeof(idBotStr), "%d", idBot);
            
            inscriptionBot(idBotStr, nom, login, login);

            // Bot Cards (3 per bot)
            int premiereCarte = (idBot - 1) * 3 + 1;

            for (int i = 0; i < 3; i++) {
                snprintf(idCarteStr, sizeof(idCarteStr), "%d", premiereCarte + i);

                // Unlock the bot card
                debloquerCarteBot(idBotStr, idCarteStr);
            }
        }

        printf("Créations des bots 1-5 réussis\n");
    }

    // Bot Connection (ID as string)
    for (int idBot = 1; idBot <= 5; idBot++) {
        connexionBot(idBot);
    }
    printf("Connexions des bots 1-5 réussis\n");
}

/*
 * Function: affichageDesCommandesServeur
 * --------------------------------------
 * Displays the list of available server commands in the console.
 */
void affichageDesCommandesServeur() {
    printf("\n===== Commandes du serveur =====\n");

    printf("  ls                         : Affiche les commandes serveurs\n");
    printf("  stop                       : Arrête proprement le serveur\n");
    printf("  show thread                : Affiche les threads actifs\n");
    printf("  show Blockchain            : Affiche le contenu actuel de la Blockchain\n");
    printf("  creer Bloc                 : Crée un nouveau bloc dans la Blockchain\n");
    printf("  verify Blockchain          : Vérifie si la Blockchain est valide\n");
    printf("  connect BDD                : Établit la connexion à la base de données\n");
    printf("  deconnect BDD              : Ferme la connexion à la base de données\n");
    printf("  check connexion BDD        : Vérifie si la connexion à la base de données est active\n");
    printf("  vide BDD                   : Supprime les tables Bloc, Action, Carte et Collection\n");
    printf("  ajout image manquante      : Ajoute les images originales manquantes à la BDD\n");
    printf("  ajout carte manquante      : Ajoute les cartes originales manquantes à la BDD\n");

    printf("  inscription bot            : Inscrit un nouveau bot\n");
    printf("  connexion bot              : Connecte un bot via identifiants\n");
    printf("  creer carte bot            : Crée une carte et l'associe à un bot\n");
    printf("  debloquer carte bot        : Débloque une carte pour un bot\n");
    printf("  ajouter main bot           : Ajoute une carte dans la main d’un bot\n");
    printf("  retirer main bot           : Retire une carte de la main d’un bot\n");
    printf("  deconnexion bot            : Déconnecte un bot\n");

    printf("================================\n\n");
}


// ========== MAIN SERVER ==========

int main(int argc, char *argv[]) {

    struct sockaddr_in address;
    int addrlen = sizeof(address);

    server_fd = socket(AF_INET, SOCK_STREAM, 0);
    if (server_fd == -1) { perror("socket failed"); exit(EXIT_FAILURE); }

    int opt = 1;
    setsockopt(server_fd, SOL_SOCKET, SO_REUSEADDR, &opt, sizeof(opt));

    address.sin_family = AF_INET;
    address.sin_addr.s_addr = INADDR_ANY;
    address.sin_port = htons(PORT);

    if (bind(server_fd, (struct sockaddr *)&address, sizeof(address)) < 0) { perror("bind failed"); exit(EXIT_FAILURE); }
    if (listen(server_fd, 5) < 0) { perror("listen failed"); exit(EXIT_FAILURE); }

    printf("Serveur en attente sur le port %d...\n", PORT);
    printf("Adresse IP de cette machine : \n");
    system("hostname -I | tr ' ' '\n' | grep -v '^$' | grep -v ':' | awk '{print \"  - \" $1}'");

    command_thread = creerThread(command_listener, NULL);
    
    // Automatic DB Connection
    if (argc < 2) { // No argument for DB connection provided
        conn = NULL;
    }else{
        info_bdd = argv[1];
        conn = connexionBDD(info_bdd);
    }
    
    // Create Blockchain
    bc = creerBlockchain();

    if(checkConnection(conn) == 1){ // If successfully connected to DB
        // Verify missing tables in DB
        verificationTablesManquantes();

        // Check if DB Blockchain is empty
        verificationBlockchainVide();

        // Verify Blockchain validity
        verificationBlockchain(bc);

        // Verify missing original images in DB
        verificationImagesOriginalesManquantes();

        // Verify missing original cards in DB
        verificationCartesOriginalesManquantes();

        // Verify automatic connection of bots 1 to 5
        verificationConnexionBot();
    }

    while (1) {
        // New client connection
        verificationConnexion(address, addrlen);
    }

    close(server_fd);
    return 0;
}

