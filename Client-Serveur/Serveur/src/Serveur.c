// Serveur.c
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <sys/socket.h>
#include <arpa/inet.h>

#include "Serveur.h"
#include "Thread.h"
#include "Blockchain.h"
#include "BDD.h"

// Compilation : gcc Serveur.c Thread.c Blockchain.c BDD.c -o serveur -lcrypto -I/usr/include/postgresql -lpq -pthread
// Makefile : make run DB_INFO="host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"
// host=linserv-info-01.campus.unice.fr dbname=ln406275 user=ln406275 password=ln406275

Client clients[MAX_CLIENTS];
int nbClients = 0;
pthread_mutex_t lock = PTHREAD_MUTEX_INITIALIZER;
int server_fd;
Blockchain* bc;
pthread_t creer_bloc_thread;
pthread_t command_thread;
char *info_bdd;

// ========== GESTION CLIENTS ==========

void stopServeur() {
    // Fais quitter tous les clients et ferme le serveur
    pthread_mutex_lock(&lock);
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

int getIdActiveClientByIdJoueur(int idJoueur) {
    for (int i = 0; i < MAX_CLIENTS; i++) {
        if (clients[i].idClient == idJoueur) {
            return i;
        }
    }
    return -1;  // pas trouvé
}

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

Joueur *getJoueurByID(int idJoueur){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT id_joueur, nom, est_bot, idcartepref, idimageprofil FROM Joueur WHERE id_joueur = %d;", idJoueur);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){
        return NULL;
    }

    Joueur *joueur = malloc(sizeof(Joueur));
    joueur->idJoueur = atoi(PQgetvalue(result, 0, 0));
    snprintf(joueur->nom, sizeof(joueur->nom), PQgetvalue(result, 0, 1));
    snprintf(joueur->estBot, sizeof(joueur->estBot), PQgetvalue(result, 0, 2));
    joueur->idCartePref = atoi(PQgetvalue(result, 0, 3));
    joueur->idImageProfil = atoi(PQgetvalue(result, 0, 4));

    return joueur;
}

Carte *getCarteByID(int idCarte){
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT * FROM Carte WHERE id_carte = %d;", idCarte);
    PGresult *result = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(result) != 1){
        return NULL;
    }

    Carte *carte = malloc(sizeof(Carte));
    carte->idCarte = atoi(PQgetvalue(result, 0, 0));
    snprintf(carte->titre, sizeof(carte->titre), PQgetvalue(result, 0, 1));
    carte->atq = atoi(PQgetvalue(result, 0, 2));
    snprintf(carte->description, sizeof(carte->description), PQgetvalue(result, 0, 3));
    carte->pv = atoi(PQgetvalue(result, 0, 4));
    snprintf(carte->rarete, sizeof(carte->rarete), PQgetvalue(result, 0, 5));
    snprintf(carte->etat, sizeof(carte->etat), PQgetvalue(result, 0, 6));
    carte->idJoueur = atoi(PQgetvalue(result, 0, 7));
    carte->idImage = atoi(PQgetvalue(result, 0, 8));    

    return carte;
}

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


void remove_client(int id) {
    pthread_mutex_lock(&lock);
    char deconnexionClient[256];
    snprintf(deconnexionClient, sizeof(deconnexionClient), "DECONNEXION_CLIENT_DISTANT\n%d\n", id);
    for (int i = 0; i < nbClients; i++) {
        // Envoie à tous les clients la déconnexion de celui-ci
        send(clients[i].socketClient, deconnexionClient, strlen(deconnexionClient), 0);

        if (clients[i].idClient == id) {
            clients[i] = clients[nbClients - 1];
            if(i < nbClients-1){
                // Envoie la deconnexion à celui qui vient d'être remplacer
                send(clients[i].socketClient, deconnexionClient, strlen(deconnexionClient), 0);
            }
            nbClients--;
        }
    }
    pthread_mutex_unlock(&lock);
}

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
        if(nbLignes == 0){ // La Blochchain est vide (cold start)
            // Ajout du bloc Genesis
            Block* Genesis = bc->head;
            ajouterBlocDansBDD(conn, Genesis->index, Genesis->timestamp, Genesis->data, Genesis->prevHash, Genesis->nonce, Genesis->hash);
        }
        else{
            // Récupération de la Blockchain via la BDD (hot start)
            free(bc->head);
            bc->head = bc->tail = NULL;
            bc->length = 0;

            char requete[] = "SELECT * FROM Bloc;";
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

// Envoyé images manquantes
void traiterImageLocal(PGconn *conn, int idImage, const char *fileName, FILE *img) {
    // Lire tout le fichier
    fseek(img, 0, SEEK_END);
    long size = ftell(img);
    rewind(img);

    unsigned char *data = malloc(size);
    fread(data, 1, size, img);
    fclose(img);

    // Envoyer l'image dans la BDD
    insererImageBDD(conn, idImage, fileName, size, data);

    free(data);
}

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

    // Récupération Id
    int i = 0;
    while (fileName[i] != '.' && fileName[i] != '\0') {
        idImageStr[i] = fileName[i];
        i++;
    }
    idImageStr[i] = '\0'; // terminer la chaîne

    // convertir en int
    idImage = atoi(idImageStr);

    traiterImageLocal(conn, idImage, fileName, img);
}

// Vérification d'images Originales manquantes dans la BDD
void verificationImagesOriginalesManquantes(){
    // Requête SQL pour récupérer tous les ids des images Originales manquantes de la BDD
    char requete[256];
    snprintf(requete, sizeof(requete), "SELECT i AS missing_id FROM generate_series(1, 50) AS s(i) WHERE i NOT IN (SELECT id FROM Image);");
    PGresult *res = requeteBDDReturnPGresult(conn, requete);

    int nbLignes = PQntuples(res);
    if(nbLignes > 0){ // Il y a des images manquantes
        int idImageOriginaleManquante;
        for(int i = 0; i<nbLignes; i++){
            idImageOriginaleManquante = atoi(PQgetvalue(res, i, 0));

            envoyerImagesOriginalesManquantes(idImageOriginaleManquante);
        }
        printf("Récupération de %d images Originales manquante\n", nbLignes);
    }
    else{printf("La BDD n'a pas d'image Originale manquante\n");}
    PQclear(res);
}

void envoyerCartesOriginalesManquantes(){
    char *filename = "scripts/carte.sql";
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
    printf("Insertion des cartes originales effectuée avec succés\n");
    return;
}

void verificationCartesOriginalesManquantes() {
    char *requete = "SELECT id_carte FROM Carte WHERE 1 <= id_carte AND id_carte <= 50;";
    PGresult *allCarteOriginale = requeteBDDReturnPGresult(conn, requete);

    if(PQntuples(allCarteOriginale) != 50){
        PQclear(allCarteOriginale);
        envoyerCartesOriginalesManquantes();
        return;
    }

    PQclear(allCarteOriginale);
    printf("La BDD n'a pas de carte Originale manquante\n");
    return;
}

// Commandes //
void affichageDesCommandesServeur() {
    printf("\n===== Commandes du serveur =====\n");

    printf("  ls                     : Affiche les commandes serveurs\n");
    printf("  stop                   : Arrête proprement le serveur\n");
    printf("  show thread            : Affiche les threads actifs\n");
    printf("  show Blockchain        : Affiche le contenu actuel de la Blockchain\n");
    printf("  creer Bloc             : Crée un nouveau bloc dans la Blockchain\n");
    printf("  verify Blockchain      : Vérifie si la Blockchain est valide\n");
    printf("  connect BDD            : Établit la connexion à la base de données\n");
    printf("  deconnect BDD          : Ferme la connexion à la base de données\n");
    printf("  check connexion BDD    : Vérifie si la connexion à la base de données est active\n");
    printf("  vide BDD               : Suprime les attributs de Bloc, Action, Carte et Collection\n");
    printf("  ajout image manquante  : Ajoutes les images Originales manquantes de la BDD dans la BDD\n");
    printf("  ajout carte manquante  : Ajoutes les cartes Originales manquantes de la BDD dans la BDD\n");

    printf("================================\n\n");
}

// ========== MAIN SERVEUR ==========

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
    system("hostname -I | awk '{print $1}'"); // Affiche uniquement la première IP trouvée

    command_thread = creerThread(command_listener, NULL);
    
    // Connexion automatique à la BDD
    if (argc < 2) { // Aucun argument pour la connexion à la BDD
        conn = NULL;
    }else{
        info_bdd = argv[1];
        conn = connexionBDD(info_bdd);
    }
    
    // Créer Blockchain
    bc = creerBlockchain();

    if(checkConnection(conn) == 1){ // Si bien connecté à la BDD
        // Vérifie si la Blockchain de la BDD est vide
        verificationBlockchainVide();

        // Vérification de la validité de la Blockchain
        verificationBlockchain(bc);

        // Vérification d'images Originales manquantes dans la BDD
        verificationImagesOriginalesManquantes();

        // Vérification des cartes Originales manquantes dans la BDD
        verificationCartesOriginalesManquantes();
    }


    while (1) {
        // Nouvelle connexion client
        verificationConnexion(address, addrlen);
    }

    close(server_fd);
    return 0;
}

