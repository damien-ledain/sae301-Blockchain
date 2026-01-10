/*
 * test_action_carte.c
 * Unit tests for ActionsCarte.c using Mocks.
 *
 * Tested Functions:
 * - creerCarte()
 * - debloquerCarte()
 * - supprimerCarte()
 *
 * BICEP Method:
 * B -> Boundary : Card limits, existing cards
 * I -> Invalid  : DB errors, missing data
 * C -> Correct  : Nominal execution
 * E -> Error    : Rollback on failure
 * P -> Path     : Socket Read -> DB -> Blockchain
 */

// --- PREVENT REAL HEADER INCLUSION ---
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <pthread.h>
#include <time.h> 

// --- MOCK TYPES ---
typedef struct pg_conn PGconn;
typedef struct pg_result PGresult;
typedef unsigned int Oid;

// --- FORWARD DECLARATIONS OF MOCKS ---
// Essential: These must be declared BEFORE including the source file
// so the compiler knows their signatures.

size_t PQescapeStringConn(PGconn *conn, char *to, const char *from, size_t length, int *error);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
int requeteBDD(PGconn *c, const char *req);
PGresult* requeteBDDReturnPGresult(PGconn* c, const char* q);

// BDD Action Mocks Prototypes
int creerCarteDansBDD(PGconn* c, char* id, char* titre, char* atq, char* desc, char* pv, char* rarete, char* idImg);
int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* data, char* prev, int nonce, char* hash);
int ajouterActionDansBDD(PGconn* c, char* type, char* data, int idBloc, int src, int tgt);
int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/Blockchain.h"

// Include the source code to test it
#include "../src/ActionsCarte.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Server Globals ---
Client clients[MAX_CLIENTS];
int nbClients = 0;
Bot bots[MAX_BOTS];
int nbBots = 0;
pthread_mutex_t lock;
int server_fd;
Blockchain* bc;
pthread_t command_thread;
PGconn *conn;
char *info_bdd;

// --- Mock Utils ---
int read_index = 0;
char* read_script[32];
char last_send_msg[256];
int send_called = 0;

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

// --- Mock BDD Control ---
int mock_creerCarteBDD_ret = 0;
int mock_ajouterBlocBDD_ret = 0;
int mock_ajouterActionBDD_ret = 0;
int mock_retirerMain_ret = 0;

// --- Mock BDD Functions Implementation ---
int creerCarteDansBDD(PGconn* c, char* id, char* titre, char* atq, char* desc, char* pv, char* rarete, char* idImg) {
    (void)c; (void)id; (void)titre; (void)atq; (void)desc; (void)pv; (void)rarete; (void)idImg;
    return mock_creerCarteBDD_ret;
}

int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* data, char* prev, int nonce, char* hash) {
    (void)c; (void)id; (void)ts; (void)data; (void)prev; (void)nonce; (void)hash;
    return mock_ajouterBlocBDD_ret;
}

int ajouterActionDansBDD(PGconn* c, char* type, char* data, int idBloc, int src, int tgt) {
    (void)c; (void)type; (void)data; (void)idBloc; (void)src; (void)tgt;
    return mock_ajouterActionBDD_ret;
}

int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient) {
    (void)c; (void)idCarte; (void)idClient;
    return mock_retirerMain_ret;
}

int requeteBDD(PGconn *c, const char *req) {
    (void)c; (void)req;
    return 0; // Success
}

// --- Mock libpq Functions Implementation ---
PGresult* requeteBDDReturnPGresult(PGconn* c, const char* q) {
    (void)c; (void)q;
    return (PGresult*)0x1; // Dummy pointer
}

char* PQgetvalue(const PGresult* r, int row, int col) {
    (void)r; (void)row; (void)col;
    return "MockValue"; // Default return
}

void PQclear(PGresult* r) { (void)r; }

// String Escaping Mocks
size_t PQescapeStringConn(PGconn *conn, char *to, const char *from, size_t length, int *error) {
    (void)conn; (void)error;
    strncpy(to, from, length);
    to[length] = '\0';
    return length;
}

// --- Mock Blockchain ---
// Updated signature to match header: char data[256] instead of char* data
Block* creerBloc(Blockchain* bc, char data[256]) {
    (void)bc;
    Block* b = malloc(sizeof(Block));
    b->index = 1;
    b->timestamp = 12345;
    strncpy(b->data, data, 255);
    strcpy(b->prevHash, "0000");
    strcpy(b->hash, "HASHOK");
    b->nonce = 42;
    b->next = NULL;
    return b;
}

void insererBlocDansBlockchain(Blockchain* bc, Block* b) {
    (void)bc;
    // Mock: just free the block to simulate it being consumed/stored
    free(b); 
}

// --- Mock Threading ---
int pthread_mutex_lock(pthread_mutex_t* m) { (void)m; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* m) { (void)m; return 0; }


// =====================================================
// ===============        TEST UTILS       =============
// =====================================================
void reset_mocks() {
    read_index = 0;
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    
    // Default success for BDD mocks
    mock_creerCarteBDD_ret = 0;
    mock_ajouterBlocBDD_ret = 0;
    mock_ajouterActionBDD_ret = 0;
    mock_retirerMain_ret = 0;
    
    // Reset script
    for(int i=0; i<32; i++) read_script[i] = NULL;
}


// =====================================================
// ===============    TESTS: creerCarte    =============
// =====================================================

/* * Test: creerCarte (Nominal)
 * Scenario: Successfully create a card, log block, log action.
 */
void test_creerCarte_nominal() {
    printf("[TEST] creerCarte (Correct / Path)... ");
    reset_mocks();

    read_script[0] = "C1";
    read_script[1] = "Excalibur";
    read_script[2] = "20";
    read_script[3] = "10";
    read_script[4] = "5";
    read_script[5] = "RARE";
    read_script[6] = "Description";

    int ret = creerCarte(1, 2);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strcmp(last_send_msg, "OK CREER_CARTE\n") == 0);

    printf("PASSED\n");
}

/* * Test: creerCarte (BDD Error)
 * Scenario: Database fails to insert card. Should trigger rollback (not fully checked here but logic runs).
 */
void test_creerCarte_erreur_BDD() {
    printf("[TEST] creerCarte (Invalid / Error BDD)... ");
    reset_mocks();
    mock_creerCarteBDD_ret = -1;

    read_script[0] = "C2";
    read_script[1] = "Test";
    read_script[2] = "10";
    read_script[3] = "5";
    read_script[4] = "3";
    read_script[5] = "EPIC";
    read_script[6] = "Desc";

    assert(creerCarte(1, 1) == -1);
    printf("PASSED\n");
}

/* * Test: creerCarte (Block Error)
 * Scenario: Database fails to insert block.
 */
void test_creerCarte_erreur_bloc() {
    printf("[TEST] creerCarte (Invalid / Error Block)... ");
    reset_mocks();
    mock_ajouterBlocBDD_ret = -1;

    read_script[0] = "C3";
    read_script[1] = "Test";
    read_script[2] = "10";
    read_script[3] = "5";
    read_script[4] = "3";
    read_script[5] = "EPIC";
    read_script[6] = "Desc";

    assert(creerCarte(1, 1) == -1);
    printf("PASSED\n");
}

/* * Test: creerCarte (Action Error)
 * Scenario: Database fails to insert action log.
 */
void test_creerCarte_erreur_action() {
    printf("[TEST] creerCarte (Invalid / Error Action)... ");
    reset_mocks();
    mock_ajouterActionBDD_ret = -1;

    read_script[0] = "C4";
    read_script[1] = "Test";
    read_script[2] = "10";
    read_script[3] = "5";
    read_script[4] = "3";
    read_script[5] = "EPIC";
    read_script[6] = "Desc";

    assert(creerCarte(1, 1) == -1);
    printf("PASSED\n");
}


// =====================================================
// ===============  TESTS: debloquerCarte  =============
// =====================================================

/* * Test: debloquerCarte (Nominal)
 * Scenario: Unlock a card successfully.
 */
void test_debloquerCarte_nominal() {
    printf("[TEST] debloquerCarte (Correct / Path)... ");
    reset_mocks();

    read_script[0] = "C1";

    int ret = debloquerCarte(1, 2);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strcmp(last_send_msg, "OK DEBLOQUER_CARTE\n") == 0);

    printf("PASSED\n");
}

/* * Test: debloquerCarte (BDD Error)
 * Scenario: Failure during block insertion.
 */
void test_debloquerCarte_erreur() {
    printf("[TEST] debloquerCarte (Invalid / Error BDD)... ");
    reset_mocks();
    mock_ajouterBlocBDD_ret = -1;

    read_script[0] = "C2";

    assert(debloquerCarte(1, 2) == -1);
    printf("PASSED\n");
}


// =====================================================
// ===============  TESTS: supprimerCarte  =============
// =====================================================

/* * Test: supprimerCarte (Nominal)
 * Scenario: Delete a custom card successfully.
 */
void test_supprimerCarte_nominal() {
    printf("[TEST] supprimerCarte (Correct / Path)... ");
    reset_mocks();
    mock_retirerMain_ret = 1;

    read_script[0] = "C1";

    int ret = supprimerCarte(1, 2);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strcmp(last_send_msg, "OK SUPPRIMER_CARTE\n") == 0);

    printf("PASSED\n");
}

/* * Test: supprimerCarte (Action Error)
 * Scenario: Failure during action insertion.
 */
void test_supprimerCarte_erreur() {
    printf("[TEST] supprimerCarte (Invalid / Error Action)... ");
    reset_mocks();
    mock_ajouterActionBDD_ret = -1;

    read_script[0] = "C2";

    assert(supprimerCarte(1, 2) == -1);
    printf("PASSED\n");
}


// =====================================================
// ===================    MAIN    ======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: ActionsCarte (BICEP) =====\n\n");

    test_creerCarte_nominal();
    test_creerCarte_erreur_BDD();
    test_creerCarte_erreur_bloc();
    test_creerCarte_erreur_action();

    test_debloquerCarte_nominal();
    test_debloquerCarte_erreur();

    test_supprimerCarte_nominal();
    test_supprimerCarte_erreur();

    printf("\n>>> ALL ACTION CARD TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}