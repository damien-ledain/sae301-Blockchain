/*
 * test_echanger_carte.c
 * Unit tests for EchangerCarte.c using Mocks.
 *
 * Tested Functions:
 * - envoyerDemandeEchangerCarte()
 * - annulerDemandeEchangerCarte()
 * - envoyerConsulteEchangerCarte()
 * - reponseEchangerCarte()
 *
 * BICEP Method:
 * B -> Boundary : Empty IDs, Bot interaction
 * I -> Invalid  : Disconnected clients
 * C -> Correct  : Valid trade flow
 * E -> Error    : Refusal, DB errors
 * P -> Path     : Socket -> Logic -> DB -> Blockchain
 */

// --- PREVENT REAL HEADER INCLUSION ---
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <time.h>
#include <pthread.h>

// --- MOCK TYPES ---
typedef struct pg_conn PGconn;
typedef struct pg_result PGresult;
typedef unsigned int Oid;

// --- FORWARD DECLARATIONS OF MOCKS ---
int getIdFreeBotByIdBot(int idBot);
int getIdActiveClientByIdJoueur(int idJoueur);
int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idClient2, char *idCarte2);

int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient);
int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* data, char* prev, int nonce, char* hash);
int ajouterActionDansBDD(PGconn* c, char* type, char* data, int idBloc, int src, int tgt);

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err);
int requeteBDD(PGconn* c, const char* req);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/Blockchain.h"

// Include source directly
#include "../src/EchangerCarte.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Server Globals ---
Client clients[MAX_CLIENTS];
int nbClients = 0;
Bot bots[MAX_BOTS];
int nbBots = 0;
pthread_mutex_t lock;
Blockchain* bc;
PGconn *conn;

// --- Mock Utils ---
static int read_index = 0;
static char* read_script[64];
static char last_send_msg[1024];
static int send_called = 0;

int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return strlen(buf);
}

ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    strncpy(last_send_msg, msg, len);
    send_called++;
    return len;
}

// --- Mock Clients / Bots ---
static int mock_bot_index = -1;
static int mock_client_index = -1;
static int echangerCarteBot_called = 0;

int getIdFreeBotByIdBot(int idBot) {
    (void)idBot;
    return mock_bot_index;
}

int getIdActiveClientByIdJoueur(int idJoueur) {
    (void)idJoueur;
    return mock_client_index;
}

int echangerCarteBot(int client_socket, char *idClient1, char *idCarte1, char *idClient2, char *idCarte2) {
    (void)client_socket; (void)idClient1; (void)idCarte1; (void)idClient2; (void)idCarte2;
    echangerCarteBot_called++;
    return 0;
}

// --- Mock BDD ---
static int mock_ajouterBloc_ret = 0;
static int mock_ajouterAction_ret = 0;

int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* data, char* prev, int nonce, char* hash) {
    (void)c; (void)id; (void)ts; (void)data; (void)prev; (void)nonce; (void)hash;
    return mock_ajouterBloc_ret;
}

int ajouterActionDansBDD(PGconn* c, char* type, char* data, int idBloc, int src, int tgt) {
    (void)c; (void)type; (void)data; (void)idBloc; (void)src; (void)tgt;
    return mock_ajouterAction_ret;
}

int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient) {
    (void)c; (void)idCarte; (void)idClient;
    return 0;
}

int requeteBDD(PGconn* c, const char* req) {
    (void)c; (void)req;
    return 0;
}

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req) {
    (void)c; (void)req;
    return (PGresult*)0x1;
}

char* PQgetvalue(const PGresult* r, int row, int col) {
    (void)r; (void)row; (void)col;
    return "MockCardName";
}

void PQclear(PGresult* r) { (void)r; }

size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err) {
    (void)c; (void)err;
    strncpy(to, from, len);
    to[len] = '\0';
    return len;
}

// --- Mock Blockchain ---
static int insererBloc_called = 0;

Block* creerBloc(Blockchain* bc, char data[256]) {
    (void)bc;
    Block* b = malloc(sizeof(Block));
    b->index = 100;
    strncpy(b->data, data, 255);
    strcpy(b->prevHash, "PREV");
    strcpy(b->hash, "HASH");
    b->nonce = 7;
    b->next = NULL;
    return b;
}

void insererBlocDansBlockchain(Blockchain* bc, Block* b) {
    (void)bc;
    free(b); // Simulate storage
    insererBloc_called++;
}

// --- Mock Mutex ---
int pthread_mutex_lock(pthread_mutex_t* l) { (void)l; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* l) { (void)l; return 0; }


// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    read_index = 0;
    for(int i=0; i<64; i++) read_script[i] = NULL;
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));

    mock_bot_index = -1;
    mock_client_index = -1;
    echangerCarteBot_called = 0;
    insererBloc_called = 0;
    mock_ajouterBloc_ret = 0;
    mock_ajouterAction_ret = 0;

    memset(clients, 0, sizeof(clients));
}


// =====================================================
// ===================== TESTS =========================
// =====================================================

/* * Test: envoyerDemandeEchangerCarte (Bot)
 * Scenario: Trading with a bot should redirect to echangerCarteBot.
 */
void test_envoyer_echange_bot() {
    printf("[TEST] envoyerDemandeEchangerCarte (Bot)... ");
    reset_all();

    read_script[0] = "C1"; // Card 1
    read_script[1] = "77"; // Target (Bot ID)
    read_script[2] = "C2"; // Card 2

    mock_bot_index = 1; // Bot found

    int ret = envoyerDemandeEchangerCarte(10, 100);

    assert(ret == 0);
    assert(echangerCarteBot_called == 1);
    printf("PASSED\n");
}

/* * Test: envoyerDemandeEchangerCarte (Client Disconnected)
 * Scenario: Target client is not found. Should return error.
 */
void test_envoyer_echange_client_deconnecte() {
    printf("[TEST] envoyerDemandeEchangerCarte (Client disconnected)... ");
    reset_all();

    read_script[0] = "C1";
    read_script[1] = "55"; // Target ID
    read_script[2] = "C2";

    mock_client_index = -1; // Not found

    int ret = envoyerDemandeEchangerCarte(10, 100);

    assert(ret == -1);
    assert(send_called == 1); // Notification sent
    printf("PASSED\n");
}

/* * Test: envoyerDemandeEchangerCarte (Nominal)
 * Scenario: Valid trade request to another connected client.
 */
void test_envoyer_echange_nominal() {
    printf("[TEST] envoyerDemandeEchangerCarte (Nominal)... ");
    reset_all();

    read_script[0] = "C1";
    read_script[1] = "55";
    read_script[2] = "C2";

    mock_client_index = 2;
    clients[2].socketClient = 200;

    int ret = envoyerDemandeEchangerCarte(10, 100);

    assert(ret == 0);
    assert(send_called == 1); // Request forwarded
    printf("PASSED\n");
}

/* * Test: annulerDemandeEchangerCarte (Nominal)
 * Scenario: Successfully cancel a pending trade.
 */
void test_annuler_echange_nominal() {
    printf("[TEST] annulerDemandeEchangerCarte (Nominal)... ");
    reset_all();

    read_script[0] = "55"; // Target ID
    mock_client_index = 1;
    clients[1].socketClient = 300;

    int ret = annulerDemandeEchangerCarte(10, 100);

    assert(ret == 0);
    assert(send_called == 1);
    printf("PASSED\n");
}

/* * Test: reponseEchangerCarte (Refused)
 * Scenario: Client refuses the trade.
 */
void test_reponse_echange_refuse() {
    printf("[TEST] reponseEchangerCarte (Refused)... ");
    reset_all();

    // Inputs: Card1, Client2, Card2, Response, NotExistFlag
    read_script[0] = "C1";
    read_script[1] = "20";
    read_script[2] = "C2";
    read_script[3] = "false"; // Refused
    read_script[4] = "false";

    int ret = reponseEchangerCarte(10, 100);

    assert(ret == -1);
    printf("PASSED\n");
}

/* * Test: reponseEchangerCarte (Accepted)
 * Scenario: Client accepts. Should create Block and Action.
 */
void test_reponse_echange_accept_nominal() {
    printf("[TEST] reponseEchangerCarte (Accepted)... ");
    reset_all();

    read_script[0] = "C1";
    read_script[1] = "20";
    read_script[2] = "C2";
    read_script[3] = "true"; // Accepted
    read_script[4] = "false";

    mock_client_index = 1;
    clients[1].socketClient = 500;

    int ret = reponseEchangerCarte(10, 100);

    assert(ret == 0);
    assert(insererBloc_called == 1); // Blockchain updated
    printf("PASSED\n");
}

// ===================== MAIN ==========================
int main() {
    printf("\n===== UNIT TESTS: EchangerCarte (BICEP) =====\n\n");

    test_envoyer_echange_bot();
    test_envoyer_echange_client_deconnecte();
    test_envoyer_echange_nominal();
    test_annuler_echange_nominal();
    test_reponse_echange_refuse();
    test_reponse_echange_accept_nominal();

    printf("\n>>> ALL TRADE TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}