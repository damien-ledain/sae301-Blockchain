/*
 * test_main_joueur.c
 * Unit tests for MainJoueur.c using Mocks.
 *
 * Tested Functions:
 * - ajouterMain()
 * - retirerMain()
 *
 * BICEP Method:
 * B -> Boundary : Empty card IDs
 * I -> Invalid  : Non-existent cards or clients
 * C -> Correct  : Successful addition/removal
 * E -> Error    : DB errors
 * P -> Path     : Socket -> DB -> Response
 */

// --- PREVENT REAL HEADER INCLUSION ---
// Defines guards to prevent conflicting types with real libpq-fe.h
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <pthread.h> // UTILISER LE VRAI PTHREAD POUR EVITER LES CONFLITS

// --- MOCK TYPES ---
// We define these manually because we blocked libpq-fe.h
typedef struct pg_conn PGconn;
typedef struct pg_result PGresult; // AJOUT : Nécessaire pour BDD.h

// --- FORWARD DECLARATIONS OF MOCKS ---
// Essential prototypes needed before including source file
int ajouterMainDansBDD(PGconn* c, char* idCarte, char* idClient);
int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient);
int read_line(int sock, char *buf, int max);
ssize_t send(int sock, const void *msg, size_t len, int flags);

// --- INCLUDES ---
// We include the header to get function prototypes
#include "../include/MainJoueur.h"

// We include the source directly to test it
#include "../src/MainJoueur.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Globals ---
PGconn *conn = NULL;
pthread_mutex_t lock;

// --- Mock Socket ---
static int read_index = 0;
static char* read_script[32];
static char last_send_msg[256];
static int send_called = 0;

/*
 * Mock: read_line
 * Simulates reading from a socket using a predefined script.
 */
int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return strlen(buf);
}

/*
 * Mock: send
 * Captures the message sent to the client.
 */
ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    strncpy(last_send_msg, msg, len);
    send_called = 1;
    return len;
}

// --- Mock BDD ---
static int mock_ajouterMain_ret = 0;
static int mock_retirerMain_ret = 0;

int ajouterMainDansBDD(PGconn* c, char* idCarte, char* idClient) {
    (void)c; (void)idCarte; (void)idClient;
    return mock_ajouterMain_ret;
}

int retirerMainDansBDD(PGconn* c, char* idCarte, char* idClient) {
    (void)c; (void)idCarte; (void)idClient;
    return mock_retirerMain_ret;
}

// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    read_index = 0;
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    for(int i=0; i<32; i++) read_script[i] = NULL;

    mock_ajouterMain_ret = 0;
    mock_retirerMain_ret = 0;
}

// =====================================================
// ===================== TESTS =========================
// =====================================================

/*
 * Test: test_ajouterMain_nominal
 * ----------------------------
 * Objective: Verify adding a card to a player's hand.
 * Scenario: Valid Card ID "42".
 * Expected: Returns 0, calls DB insert, sends OK message.
 */
void test_ajouterMain_nominal() {
    printf("[TEST] ajouterMain (Nominal)... ");
    reset_all();

    read_script[0] = "42"; // idCarte

    int ret = ajouterMain(10, 100);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strcmp(last_send_msg, "OK AJOUTER_MAIN\n") == 0);
    printf("PASSED\n");
}

/*
 * Test: test_ajouterMain_erreur_BDD
 * ---------------------------------
 * Objective: Handle DB insertion errors.
 * Scenario: DB insert returns -1.
 * Expected: Returns -1, no success message sent.
 */
void test_ajouterMain_erreur_BDD() {
    printf("[TEST] ajouterMain (DB Error)... ");
    reset_all();

    read_script[0] = "42";
    mock_ajouterMain_ret = -1;

    int ret = ajouterMain(10, 100);

    assert(ret == -1);
    assert(send_called == 0); // Should not confirm success
    printf("PASSED\n");
}

/*
 * Test: test_ajouterMain_idCarte_vide
 * -----------------------------------
 * Objective: Check behavior with empty card ID.
 * Scenario: Client sends empty string for ID.
 * Expected: Logic attempts insert (mock returns 0), returns success.
 */
void test_ajouterMain_idCarte_vide() {
    printf("[TEST] ajouterMain (Boundary: Empty ID)... ");
    reset_all();

    read_script[0] = "";

    int ret = ajouterMain(10, 100);

    assert(ret == 0);
    printf("PASSED\n");
}

/*
 * Test: test_retirerMain_nominal
 * ------------------------------
 * Objective: Verify removing a card from a player's hand.
 * Scenario: Valid removal.
 * Expected: Returns 0, sends OK message.
 */
void test_retirerMain_nominal() {
    printf("[TEST] retirerMain (Nominal)... ");
    reset_all();

    read_script[0] = "42";

    int ret = retirerMain(10, 100);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strcmp(last_send_msg, "OK RETIRER_MAIN\n") == 0);
    printf("PASSED\n");
}

/*
 * Test: test_retirerMain_erreur_BDD
 * ---------------------------------
 * Objective: Handle DB removal errors (e.g., card not found in hand).
 * Scenario: DB delete returns -1.
 * Expected: Returns -1.
 */
void test_retirerMain_erreur_BDD() {
    printf("[TEST] retirerMain (DB Error)... ");
    reset_all();

    read_script[0] = "42";
    mock_retirerMain_ret = -1;

    int ret = retirerMain(10, 100);

    assert(ret == -1);
    assert(send_called == 0);
    printf("PASSED\n");
}

// =====================================================
// ===================    MAIN    ======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: MainJoueur (BICEP) =====\n\n");

    test_ajouterMain_nominal();
    test_ajouterMain_erreur_BDD();
    test_ajouterMain_idCarte_vide();

    test_retirerMain_nominal();
    test_retirerMain_erreur_BDD();

    printf("\n>>> ALL HAND TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}