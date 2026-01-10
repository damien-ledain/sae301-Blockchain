/*
 * test_gestion_bot.c
 * Unit tests for GestionBot.c using Mocks.
 *
 * Tested Functions:
 * - inscriptionBot()
 * - connexionBot()
 * - deconnexionBot()
 * - getIdFreeBotByIdBot()
 * - creerCarteBot()
 * - debloquerCarteBot()
 *
 * BICEP Method:
 * B -> Boundary : Invalid IDs, Max bots reached
 * I -> Invalid  : ID already taken, bot account missing
 * C -> Correct  : Nominal execution
 * E -> Error    : DB errors
 * P -> Path     : Registration -> Connection -> Action -> Disconnection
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
int ajouterJoueurDansBDD(PGconn* c, char* id, char* nom, char* user, char* mdp, char* bot);
int creerCarteDansBDD(PGconn* c, char* id, char* ti, char* at, char* de, char* pv, char* ra, char* im);
int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* da, char* pr, int no, char* ha);
int ajouterActionDansBDD(PGconn* c, char* ty, char* da, int idb, int s, int t);
int ajouterMainDansBDD(PGconn* c, char* idC, char* idJ);
int retirerMainDansBDD(PGconn* c, char* idC, char* idJ);
int requeteBDD(PGconn* c, const char* req);
void previentPourTousLesClientsUneConnexionClientDistant(int id);
void previentPourTousLesClientsUneDeconnexionClientDistant(int id);

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req);
int PQntuples(PGresult* r);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/Blockchain.h"

// Include source directly
#include "../src/GestionBot.c"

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

// --- Mock BDD Control ---
static int mock_PQntuples_ret = 0;
static int mock_creerCarte_ret = 0;
static int mock_ajouterBloc_ret = 0;
static int mock_ajouterAction_ret = 0;

// --- Mock BDD Functions ---
PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req) {
    (void)c; (void)req;
    return (PGresult*)0x1; 
}

int PQntuples(PGresult* r) { 
    (void)r;
    return mock_PQntuples_ret; 
}

char* PQgetvalue(const PGresult* r, int row, int col) {
    (void)r; (void)row; (void)col;
    return "50"; 
}

void PQclear(PGresult* r) { (void)r; }

size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err) {
    (void)c; (void)err;
    strncpy(to, from, len);
    to[len] = '\0';
    return len;
}

int ajouterJoueurDansBDD(PGconn* c, char* id, char* nom, char* user, char* mdp, char* bot) {
    (void)c; (void)id; (void)nom; (void)user; (void)mdp; (void)bot;
    return 0;
}

int creerCarteDansBDD(PGconn* c, char* id, char* ti, char* at, char* de, char* pv, char* ra, char* im) {
    (void)c; (void)id; (void)ti; (void)at; (void)de; (void)pv; (void)ra; (void)im;
    return mock_creerCarte_ret;
}

int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* da, char* pr, int no, char* ha) {
    (void)c; (void)id; (void)ts; (void)da; (void)pr; (void)no; (void)ha;
    return mock_ajouterBloc_ret;
}

int ajouterActionDansBDD(PGconn* c, char* ty, char* da, int idb, int s, int t) {
    (void)c; (void)ty; (void)da; (void)idb; (void)s; (void)t;
    return mock_ajouterAction_ret;
}

int ajouterMainDansBDD(PGconn* c, char* idC, char* idJ) { (void)c; (void)idC; (void)idJ; return 0; }
int retirerMainDansBDD(PGconn* c, char* idC, char* idJ) { (void)c; (void)idC; (void)idJ; return 0; }
int requeteBDD(PGconn* c, const char* req) { (void)c; (void)req; return 0; }

// --- Mock Notifications ---
void previentPourTousLesClientsUneConnexionClientDistant(int id) { (void)id; }
void previentPourTousLesClientsUneDeconnexionClientDistant(int id) { (void)id; }

// --- Mock Blockchain ---
static int insererBloc_called = 0;

Block* creerBloc(Blockchain* bc, char data[256]) {
    (void)bc;
    Block* b = malloc(sizeof(Block));
    b->index = 1;
    strncpy(b->data, data, 255);
    strcpy(b->prevHash, "PREV");
    strcpy(b->hash, "HASH");
    b->nonce = 1;
    b->next = NULL;
    return b;
}

void insererBlocDansBlockchain(Blockchain* bc, Block* b) {
    (void)bc;
    free(b); // Consume block
    insererBloc_called++;
}

// --- Mock Mutex ---
int pthread_mutex_lock(pthread_mutex_t* l) { (void)l; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* l) { (void)l; return 0; }


// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    memset(bots, 0, sizeof(bots));
    nbBots = 0;

    mock_PQntuples_ret = 0;
    mock_creerCarte_ret = 0;
    mock_ajouterBloc_ret = 0;
    mock_ajouterAction_ret = 0;
    insererBloc_called = 0;
}


// =====================================================
// ===================== TESTS =========================
// =====================================================

/*
 * Test: test_inscriptionBot_id_invalide
 * -------------------------------------
 * Objective: Verify that registering a bot with an out-of-bounds ID fails.
 * Scenario: Calling inscriptionBot with ID "-1".
 * Expected: Returns -1 (Error).
 */
void test_inscriptionBot_id_invalide() {
    printf("[TEST] inscriptionBot (Boundary ID)... ");
    reset_all();

    int ret = inscriptionBot("-1", "Bot", "bot1", "mdp");

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_inscriptionBot_id_deja_utilise
 * -----------------------------------------
 * Objective: Verify that registering a duplicate Bot ID fails.
 * Scenario: Mock DB returning 1 tuple (user exists) for the given ID.
 * Expected: Returns -1 (Error).
 */
void test_inscriptionBot_id_deja_utilise() {
    printf("[TEST] inscriptionBot (ID Taken)... ");
    reset_all();

    mock_PQntuples_ret = 1; // Simulate existing user
    int ret = inscriptionBot("1", "Bot", "bot1", "mdp");

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_inscriptionBot_nominal
 * ---------------------------------
 * Objective: Verify successful bot registration.
 * Scenario: Valid ID (1) and DB reports no existing user (0 tuples).
 * Expected: Returns 0 (Success).
 */
void test_inscriptionBot_nominal() {
    printf("[TEST] inscriptionBot (Nominal)... ");
    reset_all();

    int ret = inscriptionBot("1", "Bot", "bot1", "mdp");

    assert(ret == 0);
    printf("PASSED\n");
}

/*
 * Test: test_connexionBot_deja_connecte
 * -------------------------------------
 * Objective: Prevent a bot from connecting if it is already online.
 * Scenario: Bot ID 2 is already in the 'bots' array.
 * Expected: Returns -1 (Error).
 */
void test_connexionBot_deja_connecte() {
    printf("[TEST] connexionBot (Already Connected)... ");
    reset_all();

    bots[0].idBot = 2;
    nbBots = 1;

    int ret = connexionBot(2);

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_connexionBot_aucun_compte
 * ------------------------------------
 * Objective: Verify authentication failure if bot is not in DB.
 * Scenario: Mock DB returns 0 tuples for the given ID.
 * Expected: Returns -1 (Error).
 */
void test_connexionBot_aucun_compte() {
    printf("[TEST] connexionBot (No Account)... ");
    reset_all();

    mock_PQntuples_ret = 0; // Bot not found in DB
    int ret = connexionBot(3);

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_connexionBot_nominal
 * -------------------------------
 * Objective: Verify successful bot connection.
 * Scenario: Valid ID, Bot is offline, and DB finds the account.
 * Expected: Returns 0 (Success) and nbBots increments.
 */
void test_connexionBot_nominal() {
    printf("[TEST] connexionBot (Nominal)... ");
    reset_all();

    mock_PQntuples_ret = 1; // Bot found
    int ret = connexionBot(3);

    assert(ret == 0);
    assert(nbBots == 1);
    printf("PASSED\n");
}

/*
 * Test: test_deconnexionBot_nominal
 * ---------------------------------
 * Objective: Verify successful bot disconnection.
 * Scenario: Bot is in the list, then deconnexionBot is called.
 * Expected: Returns 0 and nbBots decrements.
 */
void test_deconnexionBot_nominal() {
    printf("[TEST] deconnexionBot (Nominal)... ");
    reset_all();

    bots[0].idBot = 4;
    nbBots = 1;

    int ret = deconnexionBot(4);

    assert(ret == 0);
    assert(nbBots == 0);
    printf("PASSED\n");
}

/*
 * Test: test_getIdFreeBotByIdBot
 * ------------------------------
 * Objective: Verify helper function to find a bot index.
 * Scenario: Bot with ID 7 is at index 0.
 * Expected: Returns 0.
 */
void test_getIdFreeBotByIdBot() {
    printf("[TEST] getIdFreeBotByIdBot... ");
    reset_all();

    bots[0].idBot = 7;
    int idx = getIdFreeBotByIdBot(7);

    assert(idx == 0);
    printf("PASSED\n");
}

/*
 * Test: test_creerCarteBot_erreur_BDD
 * -----------------------------------
 * Objective: Verify error handling when DB insertion fails.
 * Scenario: Mock creerCarteDansBDD returns -1.
 * Expected: Returns -1.
 */
void test_creerCarteBot_erreur_BDD() {
    printf("[TEST] creerCarteBot (DB Error)... ");
    reset_all();

    mock_creerCarte_ret = -1;
    int ret = creerCarteBot("1", "Carte", "10", "5", "1", "RARE", "Desc");

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_creerCarteBot_nominal
 * --------------------------------
 * Objective: Verify successful creation of a custom card for a bot.
 * Scenario: DB insertions succeed.
 * Expected: Returns 0, Blockchain updated (insererBloc_called == 1).
 */
void test_creerCarteBot_nominal() {
    printf("[TEST] creerCarteBot (Nominal)... ");
    reset_all();

    int ret = creerCarteBot("1", "Carte", "10", "5", "1", "RARE", "Desc");

    assert(ret == 0);
    assert(insererBloc_called == 1);
    printf("PASSED\n");
}

/*
 * Test: test_debloquerCarteBot_nominal
 * ------------------------------------
 * Objective: Verify unlocking a standard card for a bot.
 * Scenario: Standard execution flow.
 * Expected: Returns 0, Blockchain updated.
 */
void test_debloquerCarteBot_nominal() {
    printf("[TEST] debloquerCarteBot (Nominal)... ");
    reset_all();

    int ret = debloquerCarteBot("1", "50");

    assert(ret == 0);
    assert(insererBloc_called == 1);
    printf("PASSED\n");
}


// =====================================================
// ===================    MAIN    ======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: GestionBot (BICEP) =====\n\n");

    test_inscriptionBot_id_invalide();
    test_inscriptionBot_id_deja_utilise();
    test_inscriptionBot_nominal();

    test_connexionBot_deja_connecte();
    test_connexionBot_aucun_compte();
    test_connexionBot_nominal();

    test_deconnexionBot_nominal();
    test_getIdFreeBotByIdBot();

    test_creerCarteBot_erreur_BDD();
    test_creerCarteBot_nominal();

    test_debloquerCarteBot_nominal();

    printf("\n>>> ALL BOT TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}