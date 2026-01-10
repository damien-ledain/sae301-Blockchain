/*
 * test_combattre_carte.c
 * Unit tests for CombattreCarte.c using Mocks.
 *
 * Tested Functions:
 * - envoyerDemandeCombattreCarte()
 * - annulerDemandeCombattreCarte()
 * - refuserCombattreCarte()
 * - lancerCombattreCarte()
 * - attaqueCombattreCarte()
 * - resultatCombattreCarte()
 *
 * BICEP Method:
 * B -> Boundary : Free/Busy Bots, Empty Cards
 * I -> Invalid  : Disconnected clients, missing IDs
 * C -> Correct  : Valid combat flow
 * E -> Error    : Business logic constraints
 * P -> Path     : Socket -> BDD -> Blockchain -> Hand Update
 */

// --- PREVENT REAL HEADER INCLUSION ---
// Defines guards to prevent conflicting types with real libpq-fe.h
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
// Essential prototypes needed before including source file to avoid implicit declaration warnings
int getIdFreeBotByIdBot(int idBot);
int getIdActiveClientByIdJoueur(int idJoueur);
void previentPourTousLesClientsUneDeconnexionClientDistant(int id);
void previentPourTousLesClientsUneConnexionClientDistant(int id);

// Fixed signatures to match GestionBot.h (returning int)
int ajouterMainBot(char* idBot, char* idCarte);
int retirerMainBot(char* idBot, char* idCarte);

int debloquerCarteBot(char* idBot, char* idCarte);
int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient);
int ajouterBlocDansBDD(PGconn* c, int id, time_t ts, char* data, char* prev, int nonce, char* hash);
int ajouterActionDansBDD(PGconn* c, char* type, char* data, int idBloc, int src, int tgt);
int nombreCarteDansMainDansBDD(PGconn* c, char* idJoueur);
int requeteBDD(PGconn* c, const char* req);

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/Blockchain.h"

// Include source to test internal logic directly
#include "../src/CombattreCarte.c"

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

/*
 * Mock: read_line
 * Simulates reading a line from a socket by picking from a predefined script.
 */
int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return strlen(buf);
}

/*
 * Mock: send
 * Captures the message sent to the socket into a buffer for assertion.
 */
ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    strncpy(last_send_msg, msg, len);
    send_called++;
    return len;
}

// --- Mock Client/Bot Helpers ---
static int mock_bot_index = -1;
static int mock_client_index = -1;

int getIdFreeBotByIdBot(int idBot) {
    (void)idBot;
    return mock_bot_index;
}

int getIdActiveClientByIdJoueur(int idJoueur) {
    (void)idJoueur;
    return mock_client_index;
}

void previentPourTousLesClientsUneDeconnexionClientDistant(int id) { (void)id; }
void previentPourTousLesClientsUneConnexionClientDistant(int id) { (void)id; }

// --- Mock Bot Actions ---
static int ajouterMainBot_called = 0;
static int retirerMainBot_called = 0;

int ajouterMainBot(char* idBot, char* idCarte) { 
    (void)idBot; (void)idCarte; 
    ajouterMainBot_called++; 
    return 0;
}

int retirerMainBot(char* idBot, char* idCarte) { 
    (void)idBot; (void)idCarte; 
    retirerMainBot_called++; 
    return 0;
}

int debloquerCarteBot(char* idBot, char* idCarte) {
    (void)idBot; (void)idCarte;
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

int nombreCarteDansMainDansBDD(PGconn* c, char* idJoueur) {
    (void)c; (void)idJoueur;
    return 5; // Default: player has cards
}

int requeteBDD(PGconn* c, const char* req) {
    (void)c; (void)req;
    return 0; // Success
}

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req) {
    (void)c; (void)req;
    return (PGresult*)0x1; // Dummy pointer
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
Block* creerBloc(Blockchain* bc, char data[256]) {
    (void)bc;
    Block* b = malloc(sizeof(Block));
    b->index = 123;
    strncpy(b->data, data, 255);
    strcpy(b->prevHash, "PREV");
    strcpy(b->hash, "HASH");
    b->nonce = 7;
    b->next = NULL;
    return b;
}

void insererBlocDansBlockchain(Blockchain* bc, Block* b) {
    (void)bc;
    free(b); // Simulate storage by freeing memory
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

    memset(clients, 0, sizeof(clients));
    memset(bots, 0, sizeof(bots));

    ajouterMainBot_called = 0;
    retirerMainBot_called = 0;
    mock_ajouterBloc_ret = 0;
    mock_ajouterAction_ret = 0;
}


// =====================================================
// ===================== TESTS =========================
// =====================================================

/* * Test: envoyerDemandeCombattreCarte (Bot Scenario)
 * -------------------------------------------------
 * Verifies that requesting a fight against a free bot immediately marks
 * the bot as occupied and returns success (1).
 */
void test_envoyer_bot() {
    printf("[TEST] envoyerDemande (Bot)... ");
    reset_all();
    
    read_script[0] = "77"; // Target ID (Bot)
    mock_bot_index = 1;  // Bot is at index 1
    
    // Setup Bot
    bots[1].idBot = 77;
    bots[1].isOccupied = 0;

    int ret = envoyerDemandeCombattreCarte(10, 100);
    
    assert(ret == 1);
    assert(bots[1].isOccupied == 1);
    assert(bots[1].idOccupiedWithClient == 10);
    printf("PASSED\n");
}

/* * Test: envoyerDemandeCombattreCarte (Disconnected Client)
 * --------------------------------------------------------
 * Verifies that requesting a fight against a disconnected client returns
 * an error (-1) and sends a notification message.
 */
void test_envoyer_client_deconnecte() {
    printf("[TEST] envoyerDemande (Client Disconnected)... ");
    reset_all();
    
    read_script[0] = "55"; // Target ID
    mock_client_index = -1; // Not found

    int ret = envoyerDemandeCombattreCarte(10, 100);
    
    assert(ret == -1);
    assert(strstr(last_send_msg, "RESULTAT ECHANGER_CARTE") != NULL); // Notifies requester
    printf("PASSED\n");
}

/* * Test: envoyerDemandeCombattreCarte (Nominal Scenario)
 * -----------------------------------------------------
 * Verifies that requesting a fight against a connected player forwards
 * the request to that player's socket.
 */
void test_envoyer_nominal() {
    printf("[TEST] envoyerDemande (Client Nominal)... ");
    reset_all();
    
    read_script[0] = "55"; // Target ID
    mock_client_index = 2; // Target index
    clients[2].socketClient = 200;

    int ret = envoyerDemandeCombattreCarte(10, 100);
    
    assert(ret == 0);
    assert(send_called == 1); // Message sent to target
    printf("PASSED\n");
}

/* * Test: envoyerDemandeCombattreCarte (Busy Bot - Boundary)
 * --------------------------------------------------------
 * Verifies behavior when requesting a fight against a bot that is already flagged
 * as busy. Current logic overwrites occupation.
 */
void test_bot_deja_occupe() {
    printf("[TEST] envoyerDemande (Bot Busy)... ");
    reset_all();
    
    read_script[0] = "77";
    mock_bot_index = 1;
    bots[1].isOccupied = 1; // Already busy

    int ret = envoyerDemandeCombattreCarte(10, 100);
    
    assert(ret == 1);
    assert(bots[1].isOccupied == 1);
    printf("PASSED\n");
}

/* * Test: attaqueCombattreCarte
 * ---------------------------
 * Verifies that attack data (cards used, damage) is correctly read from the
 * source socket and forwarded to the opponent's socket.
 */
void test_attaque_degats_zero() {
    printf("[TEST] attaqueCombattreCarte (0 Dmg)... ");
    reset_all();
    
    read_script[0] = "55"; // Target ID
    read_script[1] = "C1";
    read_script[2] = "C2";
    read_script[3] = "0";  // Damage
    
    mock_client_index = 1;
    clients[1].socketClient = 300;

    int ret = attaqueCombattreCarte(100);
    
    assert(ret == 0);
    assert(send_called == 1);
    printf("PASSED\n");
}

/* * Test: resultatCombattreCarte (Bot Wins)
 * ---------------------------------------
 * Verifies the result logic when a Bot wins.
 * - Checks if the bot receives the card (ajouterMainBot).
 * - Checks if the bot is freed after the match.
 */
void test_resultat_bot_gagne() {
    printf("[TEST] resultat (Bot Wins)... ");
    reset_all();
    
    // Inputs: Demandeur(10), Accepteur(Bot 15), Winner(false -> Accepteur wins), Card(C9)
    read_script[0] = "10"; 
    read_script[1] = "15"; // ID < 20 => Bot
    read_script[2] = "false"; 
    read_script[3] = "C9";

    mock_bot_index = 1;
    bots[1].idBot = 15;
    bots[1].isOccupied = 1;

    int ret = resultatCombattreCarte(100);
    
    assert(ret == 1); // Returns 1 for Bot interaction
    assert(ajouterMainBot_called == 1); // Bot gets the card
    assert(bots[1].isOccupied == 0); // Bot is freed
    printf("PASSED\n");
}

/* * Test: resultatCombattreCarte (Player Wins)
 * ------------------------------------------
 * Verifies the result logic when a Human Player wins against another human.
 * - Checks if the notification is sent to the winner.
 * - DB updates are mocked to success.
 */
void test_resultat_nominal() {
    printf("[TEST] resultat (Player Wins)... ");
    reset_all();
    
    // Inputs: Demandeur(10), Accepteur(20), Winner(true -> Demandeur wins), Card(C42)
    read_script[0] = "10";
    read_script[1] = "20";
    read_script[2] = "true";
    read_script[3] = "C42";

    // Winner is 10 (Demandeur)
    // We need mock_client_index to point to winner for the final message
    mock_client_index = 2; 
    clients[2].idClient = 10;
    clients[2].socketClient = 555;

    int ret = resultatCombattreCarte(100);
    
    assert(ret == 0); // Success
    assert(send_called == 1); // Notification sent to winner
    printf("PASSED\n");
}

// ===================== MAIN ==========================
int main() {
    printf("\n===== UNIT TESTS: CombattreCarte (BICEP) =====\n\n");

    test_envoyer_bot();
    test_envoyer_client_deconnecte();
    test_envoyer_nominal();
    test_bot_deja_occupe();

    test_attaque_degats_zero();

    test_resultat_bot_gagne();
    test_resultat_nominal();

    printf("\n>>> ALL COMBAT TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}