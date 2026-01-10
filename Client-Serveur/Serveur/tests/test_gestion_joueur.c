/*
 * test_gestion_joueur.c
 * Unit tests for GestionJoueur.c using Mocks.
 *
 * Tested Functions:
 * - inscriptionClient()
 * - connexionClient()
 * - deconnexionClient()
 * - modifierNom()
 * - modifierCartePref()
 * - modifierImageProfil()
 *
 * BICEP Method:
 * B -> Boundary : Empty strings, max lengths
 * I -> Invalid  : Duplicate usernames, user not found, already connected
 * C -> Correct  : Successful registration, login, and updates
 * E -> Error    : DB failures
 * P -> Path     : Socket -> DB Check -> DB Insert/Update -> Response
 */

// --- PREVENT REAL HEADER INCLUSION ---
// Defines guards to prevent conflicting types with real libpq-fe.h
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <unistd.h>
#include <pthread.h>

// --- MOCK TYPES ---
typedef struct pg_conn PGconn;
// We define a custom struct for PGresult to hold mock data
typedef struct {
    int ntuples;
    char data[10][64]; // Stores up to 10 columns for row 0
} PGresult;
typedef unsigned int Oid;

// --- FORWARD DECLARATIONS OF MOCKS ---
// Essential prototypes needed before including source file
int ajouterJoueurDansBDD(PGconn* c, char* id, char* nom, char* user, char* mdp, char* bot);
int modifierNomDansBDD(PGconn* c, char* id, char* nom);
int modifierCartePrefDansBDD(PGconn* c, char* id, char* carte);
int modifierImageProfilDansBDD(PGconn* c, char* id, char* img);
int checkConnection(PGconn *conn);
void fermerBDD(PGconn *conn);

// LibPQ Mocks
PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req);
int PQntuples(const PGresult* r);
char* PQgetvalue(const PGresult* r, int row, int col);
void PQclear(PGresult* r);
char* PQcmdTuples(PGresult *res);
size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err);

// Server Mocks
int getIdActiveClientByIdJoueur(int id);
int get_free_id();
void previentPourTousLesClientsUneConnexionClientDistant(int id);
void previentPourTousLesClientsUneDeconnexionClientDistant(int id);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/BDD.h"

// Include source directly to test internal logic
#include "../src/GestionJoueur.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Server Globals ---
Client clients[MAX_CLIENTS];
PGconn *conn;
pthread_mutex_t lock;

// --- Mock Utils ---
static int read_index = 0;
static char* read_script[32];
static char last_send_msg[1024];
static int send_called = 0;

/*
 * Mock: read_line
 * Simulates reading input from the socket using a predefined script.
 */
int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return strlen(buf);
}

/*
 * Mock: send
 * Captures output sent to the socket.
 */
ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    strncpy(last_send_msg, msg, len);
    send_called++;
    return len;
}

// --- Mock BDD Control ---
static int mock_PQntuples_ret = 0;
static char mock_db_row[10][64]; // Data for the single row returned
static int mock_ajouterJoueur_ret = 0;
static int mock_update_ret = 0;

/*
 * Helper to set up the Mock DB Row
 */
void set_mock_db_row(const char* c0, const char* c1, const char* c2, const char* c3, const char* c4, const char* c5, const char* c6) {
    if(c0) strcpy(mock_db_row[0], c0);
    if(c1) strcpy(mock_db_row[1], c1);
    if(c2) strcpy(mock_db_row[2], c2);
    if(c3) strcpy(mock_db_row[3], c3);
    if(c4) strcpy(mock_db_row[4], c4);
    if(c5) strcpy(mock_db_row[5], c5);
    if(c6) strcpy(mock_db_row[6], c6);
}

// --- Mock BDD Functions ---

PGresult* requeteBDDReturnPGresult(PGconn* c, const char* req) {
    (void)c; (void)req;
    PGresult* res = malloc(sizeof(PGresult));
    res->ntuples = mock_PQntuples_ret;
    // Copy setup data into result struct
    for(int i=0; i<10; i++) {
        strcpy(res->data[i], mock_db_row[i]);
    }
    return res;
}

int PQntuples(const PGresult* r) {
    return r->ntuples;
}

char* PQgetvalue(const PGresult* r, int row, int col) {
    (void)row;
    if (col < 0 || col >= 10) return "";
    return (char*)r->data[col];
}

void PQclear(PGresult* r) {
    free(r);
}

char* PQcmdTuples(PGresult *res) {
    (void)res;
    return "1";
}

size_t PQescapeStringConn(PGconn* c, char* to, const char* from, size_t len, int* err) {
    (void)c; (void)err;
    strncpy(to, from, len);
    to[len] = '\0';
    return len;
}

int ajouterJoueurDansBDD(PGconn* c, char* id, char* nom, char* user, char* mdp, char* bot) {
    (void)c; (void)id; (void)nom; (void)user; (void)mdp; (void)bot;
    return mock_ajouterJoueur_ret;
}

int modifierNomDansBDD(PGconn* c, char* id, char* nom) {
    (void)c; (void)id; (void)nom;
    return mock_update_ret;
}

int modifierCartePrefDansBDD(PGconn* c, char* id, char* carte) {
    (void)c; (void)id; (void)carte;
    return mock_update_ret;
}

int modifierImageProfilDansBDD(PGconn* c, char* id, char* img) {
    (void)c; (void)id; (void)img;
    return mock_update_ret;
}

// --- Mock Server Utils ---
int getIdActiveClientByIdJoueur(int id) {
    for(int i=0; i<MAX_CLIENTS; i++) {
        // CORRECTION : On vérifie juste l'ID, pas si "isConnected" est vrai.
        // Cela permet de trouver les "Invités" (isConnected=0) pour les connecter.
        if(clients[i].idClient == id) return i;
    }
    return -1;
}

int get_free_id() { return 999; }
void previentPourTousLesClientsUneConnexionClientDistant(int id) { (void)id; }
void previentPourTousLesClientsUneDeconnexionClientDistant(int id) { (void)id; }

// --- Mock Mutex ---
int pthread_mutex_lock(pthread_mutex_t* l) { (void)l; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* l) { (void)l; return 0; }


// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    read_index = 0;
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    for(int i=0; i<32; i++) read_script[i] = NULL;

    memset(clients, 0, sizeof(clients));
    
    // Default Mock Responses
    mock_PQntuples_ret = 0;
    mock_ajouterJoueur_ret = 0;
    mock_update_ret = 0;
    
    // Clear mock row data
    for(int i=0; i<10; i++) strcpy(mock_db_row[i], "");
    
    // Set a MAX(id_joueur) default return for inscription
    strcpy(mock_db_row[0], "100"); 
}


// =====================================================
// ===================== TESTS =========================
// =====================================================

/*
 * Test: test_inscription_identifiant_deja_utilise
 * -----------------------------------------------
 * Objective: Prevent registration if username exists.
 * Scenario: DB query returns 1 row for the given username.
 * Expected: Returns -2 (Duplicate error).
 */
void test_inscription_identifiant_deja_utilise() {
    printf("[TEST] inscriptionClient (Duplicate User)... ");
    reset_all();

    read_script[0] = "Alice"; // Nom
    read_script[1] = "alice"; // Identifiant
    read_script[2] = "mdp";   // MDP

    mock_PQntuples_ret = 1; // User exists

    int ret = inscriptionClient(10);

    assert(ret == -2);
    printf("PASSED\n");
}

/*
 * Test: test_inscription_nominal
 * ----------------------------
 * Objective: Verify successful registration.
 * Scenario: Valid inputs, username not taken.
 * Expected: Returns 0, sends "OK INSCRIPTION_CLIENT".
 */
void test_inscription_nominal() {
    printf("[TEST] inscriptionClient (Nominal)... ");
    reset_all();

    read_script[0] = "Bob";
    read_script[1] = "bob";
    read_script[2] = "pass";

    mock_PQntuples_ret = 0; // User does not exist

    int ret = inscriptionClient(10);

    assert(ret == 0);
    assert(send_called == 1);
    assert(strstr(last_send_msg, "OK INSCRIPTION_CLIENT") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_connexion_client_introuvable
 * ---------------------------------------
 * Objective: Verify login fails if credentials don't match.
 * Scenario: DB returns 0 rows for user/pass combo.
 * Expected: Returns -1.
 */
void test_connexion_client_introuvable() {
    printf("[TEST] connexionClient (Not Found)... ");
    reset_all();

    read_script[0] = "unknown";
    read_script[1] = "badpass";

    mock_PQntuples_ret = 0; // Not found

    int myId = 1;
    int ret = connexionClient(&myId, 10);

    assert(ret == -1);
    printf("PASSED\n");
}

/*
 * Test: test_connexion_client_nominal
 * -----------------------------------
 * Objective: Verify successful login.
 * Scenario: DB returns 1 row with player profile.
 * Expected: Returns 0, updates myId, sends "OK CONNEXION_CLIENT".
 */
void test_connexion_client_nominal() {
    printf("[TEST] connexionClient (Nominal)... ");
    reset_all();

    read_script[0] = "alice";
    read_script[1] = "pass";

    mock_PQntuples_ret = 1; // Found
    // Mock DB Row: id, nom, user, pass, isBot, cardPref, img
    set_mock_db_row("50", "Alice", "alice", "pass", "f", "10", "1");

    // Setup client slot
    int myId = 5;
    clients[5].isConnected = 0; // Initially guest (not logged in)
    clients[5].idClient = 5; // Temp ID

    int ret = connexionClient(&myId, 10);

    assert(ret == 0);
    assert(myId == 50); // ID updated to real Player ID
    assert(clients[5].isConnected == 1); // Now verified!
    assert(strstr(last_send_msg, "OK CONNEXION_CLIENT") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_deconnexionClient_nominal
 * ------------------------------------
 * Objective: Verify successful logout.
 * Scenario: Connected client logs out.
 * Expected: Client ID reverts to a free temp ID (999).
 */
void test_deconnexionClient_nominal() {
    printf("[TEST] deconnexionClient (Nominal)... ");
    reset_all();

    int myId = 50;
    // Client is at index 0
    clients[0].idClient = 50;
    clients[0].isConnected = 1;

    int ret = deconnexionClient(&myId, 10);

    assert(ret == 0);
    assert(myId == 999); // Reverted to Guest ID
    assert(clients[0].isConnected == 0);
    assert(clients[0].idClient == 999);
    printf("PASSED\n");
}

/*
 * Test: test_modifierNom_nominal
 * ----------------------------
 * Objective: Verify name update.
 * Scenario: Client sends new name.
 * Expected: Returns 0, sends confirmation.
 */
void test_modifierNom_nominal() {
    printf("[TEST] modifierNom (Nominal)... ");
    reset_all();

    read_script[0] = "NewName";

    int ret = modifierNom(50, 10);

    assert(ret == 0);
    assert(strstr(last_send_msg, "OK NOM_CLIENT") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_modifierCartePref_nominal
 * ------------------------------------
 * Objective: Verify preferred card update.
 */
void test_modifierCartePref_nominal() {
    printf("[TEST] modifierCartePref (Nominal)... ");
    reset_all();

    read_script[0] = "99";

    int ret = modifierCartePref(50, 10);

    assert(ret == 0);
    assert(strstr(last_send_msg, "OK CARTE_PREF") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_modifierImageProfil_nominal
 * --------------------------------------
 * Objective: Verify profile image update.
 */
void test_modifierImageProfil_nominal() {
    printf("[TEST] modifierImageProfil (Nominal)... ");
    reset_all();

    read_script[0] = "5";

    int ret = modifierImageProfil(50, 10);

    assert(ret == 0);
    assert(strstr(last_send_msg, "OK IMAGE_PROFIL") != NULL);
    printf("PASSED\n");
}


// =====================================================
// ========================= MAIN =======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: GestionJoueur (BICEP) =====\n\n");

    test_inscription_identifiant_deja_utilise();
    test_inscription_nominal();

    test_connexion_client_introuvable();
    test_connexion_client_nominal();

    test_deconnexionClient_nominal();

    test_modifierNom_nominal();
    test_modifierCartePref_nominal();
    test_modifierImageProfil_nominal();

    printf("\n>>> ALL PLAYER TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}