/*
 * test_recuperation_donnees.c
 * Unit tests for RecuperationDonnees.c using Mocks.
 *
 * Tested Functions:
 * - getFreeIdCarte()
 * - getClient()
 * - getCarte()
 * - getIdActiveClient()
 * - getIdCarteDansMain()
 * - getIdFreeBot()
 * - recupererActionClient()
 *
 * BICEP Method:
 * B -> Boundary : Empty hands, no actions, max ID limits
 * I -> Invalid  : Non-existent IDs
 * C -> Correct  : Valid data retrieval
 * E -> Error    : DB connection issues (simulated via empty results)
 * P -> Path     : DB -> Blockchain -> Socket Response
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

// =====================================================
//             MOCK TYPES (MUST BE BEFORE INCLUDES)
// =====================================================
// We define these types HERE so Serveur.h and BDD.h can use them.

typedef struct pg_conn PGconn;

// Custom Mock Result to handle multiple rows and columns
// Expanded to 8 columns to support getCarte() which retrieves 7 fields
typedef struct {
    int ntuples;
    char data[10][8][64]; // [Row][Col][Value] - Max 10 rows, 8 cols
} PGresult;

typedef unsigned int Oid;

// =====================================================
//                HEADER INCLUSION
// =====================================================
#include "../include/Serveur.h"
#include "../include/Blockchain.h"
#include "../include/RecuperationDonnees.h"

// --- FIX SEP REDEFINITION ---
// Serveur.h defines SEP as "\x1F". We undefine it and force it to "|"
// so we can easily test strings in our script.
#ifdef SEP
#undef SEP
#endif
#define SEP "|"

// --- FORWARD DECLARATIONS OF MOCKS ---
int checkConnection(PGconn *conn);
PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req);
int PQntuples(const PGresult* r);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
int read_line(int sock, char *buf, int max);
ssize_t send(int sock, const void *msg, size_t len, int flags);

// --- INCLUDE SOURCE ---
// Include source directly to test internal logic with our defined SEP
#include "../src/RecuperationDonnees.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Server Globals ---
Client clients[MAX_CLIENTS];
int nbClients = 0;
Bot bots[MAX_BOTS];
int nbBots = 0;
PGconn *conn = NULL;
pthread_mutex_t lock;
Blockchain *bc = NULL;

// --- Mock Socket ---
static int read_index = 0;
static char* read_script[32];
static char last_send_buffer[4096]; // Larger buffer for history
static int send_called = 0;

/*
 * Mock: read_line
 * ----------------
 * Simulates reading input from the socket using a predefined script.
 * Returns the length of the string read.
 */
int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return strlen(buf);
}

/*
 * Mock: send
 * ----------
 * Captures output sent to the socket.
 * Appends to a buffer to verify sequence of messages (useful for lists).
 */
ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    strncat(last_send_buffer, msg, len);
    send_called++;
    return len;
}

// --- Mock BDD Control ---
static int mock_ntuples = 0;
static char mock_db_data[10][8][64]; // [Row][Col]

/*
 * Helper: clear_db_mock
 * ---------------------
 * Resets the simulated database content.
 */
void clear_db_mock() {
    mock_ntuples = 0;
    memset(mock_db_data, 0, sizeof(mock_db_data));
}

/*
 * Helper: add_mock_row
 * --------------------
 * Adds a row to the mock database result set.
 * accepts 8 arguments to match the widest query (getCarte).
 * Pass NULL for unused columns.
 */
void add_mock_row(const char* c0, const char* c1, const char* c2, const char* c3, 
                  const char* c4, const char* c5, const char* c6, const char* c7) {
    int r = mock_ntuples;
    if(r >= 10) return;
    
    if(c0) strcpy(mock_db_data[r][0], c0);
    if(c1) strcpy(mock_db_data[r][1], c1);
    if(c2) strcpy(mock_db_data[r][2], c2);
    if(c3) strcpy(mock_db_data[r][3], c3);
    if(c4) strcpy(mock_db_data[r][4], c4);
    if(c5) strcpy(mock_db_data[r][5], c5);
    if(c6) strcpy(mock_db_data[r][6], c6);
    if(c7) strcpy(mock_db_data[r][7], c7);
    
    mock_ntuples++;
}

// --- Mock BDD Functions ---

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req) {
    (void)c; (void)req;
    PGresult* res = malloc(sizeof(PGresult));
    res->ntuples = mock_ntuples;
    memcpy(res->data, mock_db_data, sizeof(mock_db_data));
    return res;
}

int PQntuples(const PGresult* r) {
    return r->ntuples;
}

char* PQgetvalue(const PGresult* r, int row, int col) {
    if (row < 0 || row >= 10 || col < 0 || col >= 8) return "";
    return (char*)r->data[row][col];
}

void PQclear(PGresult* r) {
    free(r);
}

// --- Mock Mutex ---
int pthread_mutex_lock(pthread_mutex_t* l) { (void)l; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* l) { (void)l; return 0; }


// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    read_index = 0;
    send_called = 0;
    memset(last_send_buffer, 0, sizeof(last_send_buffer));
    memset(read_script, 0, sizeof(read_script));
    
    memset(clients, 0, sizeof(clients));
    memset(bots, 0, sizeof(bots));
    nbClients = 0;
    nbBots = 0;
    
    clear_db_mock();
    
    // Free old blockchain mock if exists
    if(bc) {
        while(bc->head) {
            Block* t = bc->head;
            bc->head = t->next;
            free(t);
        }
        free(bc);
    }
    bc = malloc(sizeof(Blockchain));
    bc->head = NULL;
}

/* Helper to add a block to the mock blockchain */
void add_mock_block(int index, const char* data) {
    Block* b = malloc(sizeof(Block));
    b->index = index;
    b->timestamp = 123456789;
    strcpy(b->data, data);
    b->next = NULL;
    
    if (bc->head == NULL) {
        bc->head = b;
    } else {
        Block* cur = bc->head;
        while(cur->next) cur = cur->next;
        cur->next = b;
    }
}


// =====================================================
// ===================== TESTS =========================
// =====================================================

/*
 * Test: test_getFreeIdCarte_boundary
 * ----------------------------------
 * Objective: Verify logic for generating a new Card ID.
 * Scenario: DB returns max ID "40".
 * Expected: The system should respect the reserved range (0-50) and return "51".
 * Output format: "RETURN GET_FREE_ID_CARTE\n51\n".
 */
void test_getFreeIdCarte_boundary() {
    printf("[TEST] getFreeIdCarte (Boundary)... ");
    reset_all();
    
    // Mock DB: MAX(id) = 40
    add_mock_row("40", NULL, NULL, NULL, NULL, NULL, NULL, NULL);

    getFreeIdCarte(10);

    assert(strstr(last_send_buffer, "RETURN GET_FREE_ID_CARTE\n51\n") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_getClient_nominal
 * ----------------------------
 * Objective: Verify retrieval of a client's public profile.
 * Scenario: Client requests info for ID "10". DB returns valid user data.
 * Expected: Formatted "RETURN GET_CLIENT" message with name, bot status, etc.
 */
void test_getClient_nominal() {
    printf("[TEST] getClient (Nominal)... ");
    reset_all();
    read_script[0] = "10"; // ID to fetch

    // Mock DB: id, nom, bot, pref, img (5 cols used)
    add_mock_row("10", "PlayerOne", "f", "5", "1", NULL, NULL, NULL);

    int ret = getClient(10);

    assert(ret == 0);
    assert(strstr(last_send_buffer, "RETURN GET_CLIENT") != NULL);
    assert(strstr(last_send_buffer, "PlayerOne") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_getClient_inexistant
 * -------------------------------
 * Objective: Verify error handling when client ID is not found.
 * Scenario: DB returns 0 rows.
 * Expected: Function returns -1 (Error).
 */
void test_getClient_inexistant() {
    printf("[TEST] getClient (Not Found)... ");
    reset_all();
    read_script[0] = "999";
    
    // Mock DB: returns 0 rows (default behavior of reset_all/clear_db_mock)
    
    int ret = getClient(10);

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_getCarte_nominal
 * ---------------------------
 * Objective: Verify retrieval of detailed card information.
 * Scenario: Request for Card "50". DB returns full card stats.
 * Expected: "RETURN GET_CARTE" with Title, Atk, PV, Rarity, etc.
 */
void test_getCarte_nominal() {
    printf("[TEST] getCarte (Nominal)... ");
    reset_all();
    read_script[0] = "50";

    // Mock DB: id, titre, atq, desc, pv, rarete, img (7 cols used)
    add_mock_row("50", "Dragon", "10", "Fire", "20", "LEGEND", "1.png", NULL);

    int ret = getCarte(10);

    assert(ret == 0);
    assert(strstr(last_send_buffer, "RETURN GET_CARTE") != NULL);
    assert(strstr(last_send_buffer, "Dragon") != NULL);
    assert(strstr(last_send_buffer, "LEGEND") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_getIdActiveClient_nominal
 * ------------------------------------
 * Objective: Verify the list of currently connected clients.
 * Scenario: 3 clients in array, 2 connected, 1 disconnected.
 * Expected: Returns count "2" and IDs "1" and "3".
 */
void test_getIdActiveClient_nominal() {
    printf("[TEST] getIdActiveClient (Nominal)... ");
    reset_all();

    clients[0].idClient = 1; clients[0].isConnected = 1;
    clients[1].idClient = 2; clients[1].isConnected = 0; // Offline
    clients[2].idClient = 3; clients[2].isConnected = 1;
    nbClients = 3;

    int ret = getIdActiveClient(10);

    assert(ret == 0);
    // Should contain count 2
    assert(strstr(last_send_buffer, "RETURN GET_ID_ACTIVE_CLIENT\n2\n") != NULL);
    // Should verify IDs present
    assert(strstr(last_send_buffer, "1\n") != NULL);
    assert(strstr(last_send_buffer, "3\n") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_getIdCarteDansMain_nominal
 * -------------------------------------
 * Objective: Verify listing of cards in a player's hand.
 * Scenario: DB returns 2 rows (cards) for the player.
 * Expected: "RETURN GET_ID_MAIN_CLIENT" with count "2" and card IDs.
 */
void test_getIdCarteDansMain_nominal() {
    printf("[TEST] getIdCarteDansMain (Nominal)... ");
    reset_all();
    read_script[0] = "10"; // Player ID

    // Mock DB: 2 cards in hand (only col 0 is used for ID)
    add_mock_row("100", NULL, NULL, NULL, NULL, NULL, NULL, NULL);
    add_mock_row("101", NULL, NULL, NULL, NULL, NULL, NULL, NULL);

    int ret = getIdCarteDansMain(10);

    assert(ret == 0);
    assert(strstr(last_send_buffer, "RETURN GET_ID_MAIN_CLIENT\n2\n") != NULL);
    assert(strstr(last_send_buffer, "100\n") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_getIdFreeBot_nominal
 * -------------------------------
 * Objective: Verify listing of available bots.
 * Scenario: 2 bots registered, 1 free, 1 busy.
 * Expected: Returns count "1" and the ID of the free bot.
 */
void test_getIdFreeBot_nominal() {
    printf("[TEST] getIdFreeBot (Nominal)... ");
    reset_all();

    bots[0].idBot = 1; bots[0].isOccupied = 0; // Free
    bots[1].idBot = 2; bots[1].isOccupied = 1; // Busy
    nbBots = 2;

    int ret = getIdFreeBot(10);

    assert(ret == 0);
    assert(strstr(last_send_buffer, "RETURN GET_ID_FREE_BOT\n1\n") != NULL);
    assert(strstr(last_send_buffer, "1\n") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_recupererActionClient_simple
 * ---------------------------------------
 * Objective: Verify reconstructing history from Blockchain.
 * Scenario: 
 * 1. DB returns Block ID "5" associated with client.
 * 2. Blockchain contains Block 5 with data "CREER_CARTE|10|99|Sword".
 * Expected: Server parses the block and returns "RETURN ACTION... CREER_CARTE... Sword".
 */
void test_recupererActionClient_simple() {
    printf("[TEST] recupererActionClient (Create)... ");
    reset_all();
    read_script[0] = "10"; // Client ID

    // 1. Mock DB: Return block ID 5 for this client
    add_mock_row("5", NULL, NULL, NULL, NULL, NULL, NULL, NULL);

    // 2. Setup Blockchain with Block 5
    // Format: "CREER_CARTE|Client|Carte|Titre" using forced SEP "|"
    add_mock_block(5, "CREER_CARTE|10|99|Sword");

    int ret = recupererActionClient(10);

    assert(ret == 0);
    // Check output format header
    assert(strstr(last_send_buffer, "RETURN NBR_ACTION_CLIENT\n1\n") != NULL);
    // Check action details
    assert(strstr(last_send_buffer, "RETURN ACTION\nCREER_CARTE") != NULL);
    assert(strstr(last_send_buffer, "Sword") != NULL);
    printf("PASSED\n");
}


// =====================================================
// ===================    MAIN    ======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: RecuperationDonnees (BICEP) =====\n\n");

    test_getFreeIdCarte_boundary();
    test_getClient_inexistant();
    test_getClient_nominal();
    test_getCarte_nominal();
    test_getIdActiveClient_nominal();
    test_getIdCarteDansMain_nominal();
    test_getIdFreeBot_nominal();
    test_recupererActionClient_simple();

    printf("\n>>> ALL DATA RETRIEVAL TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}