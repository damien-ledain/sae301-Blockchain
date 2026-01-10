/*
 * test_bdd.c
 * Comprehensive Unit Tests for BDD.c using Mocks.
 *
 * Tested Functions:
 * - connexionBDD, checkConnection, fermerBDD
 * - requeteBDD, requeteBDDReturnPGresult
 * - insererImageBDD, recuperer_image, getIdImageBDD
 * - ajouterBlocDansBDD, creerCarteDansBDD
 * - ajouterMainDansBDD, retirerMainDansBDD, nombreCarteDansMainDansBDD
 * - modifierNomDansBDD, modifierCartePrefDansBDD, modifierImageProfilDansBDD
 * - ajouterActionDansBDD, ajouterJoueurDansBDD
 * - viderBDD
 */

// --- PREVENT REAL HEADER INCLUSION ---
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <time.h> 

// --- MOCK TYPES ---
typedef struct pg_conn PGconn;
typedef struct pg_result PGresult;
typedef unsigned int Oid;

typedef enum {
    CONNECTION_OK,
    CONNECTION_BAD
} ConnStatusType;

typedef enum {
    PGRES_COMMAND_OK,
    PGRES_TUPLES_OK,
    PGRES_FATAL_ERROR
} ExecStatusType;

// --- MOCK CONTROL VARIABLES ---
static int mock_conn_status = CONNECTION_OK;
static int mock_exec_status = PGRES_COMMAND_OK;
static int mock_ntuples = 0;
static char mock_result_val[256] = "";
static char mock_cmd_tuples[16] = "1"; // Default: 1 row affected

// --- LIBPQ MOCKS IMPLEMENTATION ---

PGconn* PQconnectdb(const char *conninfo) {
    (void)conninfo;
    return (PGconn*)0x1234; 
}

ConnStatusType PQstatus(const PGconn *conn) {
    (void)conn;
    return (ConnStatusType)mock_conn_status;
}

char* PQerrorMessage(const PGconn *conn) {
    (void)conn;
    return "Mock Error";
}

void PQfinish(PGconn *conn) { (void)conn; }
char* PQdb(const PGconn *conn) { (void)conn; return "MockDB"; }

PGresult* PQexec(PGconn *conn, const char *query) {
    (void)conn; (void)query;
    // printf("  [MockDB] Executing: %s\n", query); // Uncomment for debug
    return (PGresult*)0x5678;
}

ExecStatusType PQresultStatus(const PGresult *res) {
    (void)res;
    return (ExecStatusType)mock_exec_status;
}

int PQntuples(const PGresult *res) {
    (void)res;
    return mock_ntuples;
}

char* PQgetvalue(const PGresult *res, int tup_num, int field_num) {
    (void)res; (void)tup_num; (void)field_num;
    return mock_result_val;
}

char* PQcmdTuples(PGresult *res) {
    (void)res;
    return mock_cmd_tuples;
}

void PQclear(PGresult *res) { (void)res; }

unsigned char* PQescapeByteaConn(PGconn *conn, const unsigned char *from, size_t from_length, size_t *to_length) {
    (void)conn;
    *to_length = from_length;
    unsigned char* res = malloc(from_length + 1);
    if(res) { memcpy(res, from, from_length); res[from_length] = 0; }
    return res;
}

unsigned char* PQunescapeBytea(const unsigned char *strtext, size_t *retbuflen) {
    size_t len = strlen((char*)strtext);
    *retbuflen = len;
    unsigned char* res = malloc(len);
    if(res) memcpy(res, strtext, len);
    return res;
}

void PQfreemem(void *ptr) { free(ptr); }

// --- INCLUDE SOURCE ---
#include "../src/BDD.c"

// --- TEST UTILS ---
void reset_mocks() {
    mock_conn_status = CONNECTION_OK;
    mock_exec_status = PGRES_COMMAND_OK;
    mock_ntuples = 0;
    strcpy(mock_result_val, "");
    strcpy(mock_cmd_tuples, "1");
}

// =====================================================
// ====================    TESTS    ====================
// =====================================================

void test_connexion_et_check() {
    printf("[TEST] Connexion & Check... ");
    reset_mocks();
    
    // 1. Success
    PGconn *c = connexionBDD("info");
    assert(c != NULL);
    assert(checkConnection(c) == 1);

    // 2. Bad Connection
    mock_conn_status = CONNECTION_BAD;
    assert(checkConnection(c) == -2);

    // 3. NULL Connection
    assert(checkConnection(NULL) == -1);
    
    printf("PASSED\n");
}

void test_requete_execution() {
    printf("[TEST] Requete Execution... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;

    // 1. Command OK (INSERT/UPDATE)
    mock_exec_status = PGRES_COMMAND_OK;
    assert(requeteBDD(c, "INSERT...") == 0);

    // 2. Tuples OK (SELECT)
    mock_exec_status = PGRES_TUPLES_OK;
    assert(requeteBDD(c, "SELECT...") == 0);

    // 3. Error
    mock_exec_status = PGRES_FATAL_ERROR;
    assert(requeteBDD(c, "BAD QUERY") == -1);

    printf("PASSED\n");
}

void test_requete_return_result() {
    printf("[TEST] Requete Return Result... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;

    // 1. Success
    mock_exec_status = PGRES_TUPLES_OK;
    PGresult *res = requeteBDDReturnPGresult(c, "SELECT...");
    assert(res != NULL);

    // 2. Failure
    mock_exec_status = PGRES_FATAL_ERROR;
    res = requeteBDDReturnPGresult(c, "BAD SELECT");
    assert(res == NULL);

    printf("PASSED\n");
}

void test_images() {
    printf("[TEST] Gestion Images (Insert/Recup/GetId)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;
    unsigned char data[] = "IMG";

    // 1. Insert Image
    mock_exec_status = PGRES_COMMAND_OK;
    assert(insererImageBDD(c, 1, "test.png", 3, data) == 0);

    // 2. Get All IDs
    mock_exec_status = PGRES_TUPLES_OK;
    assert(getIdImageBDD(c) != NULL);

    // 3. Recover Image
    mock_ntuples = 1;
    strcpy(mock_result_val, "FakeData"); // Will be used for name, size(atol=0), data
    
    char *name; long size; unsigned char *outData;
    assert(recuperer_image(c, 1, &name, &size, &outData) == 0);
    
    assert(strcmp(name, "FakeData") == 0);
    free(name); free(outData);

    printf("PASSED\n");
}

void test_blocs() {
    printf("[TEST] Blocs (Ajout)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;

    mock_exec_status = PGRES_COMMAND_OK;
    // ajouterBlocDansBDD(conn, id, time, data, prev, nonce, hash)
    assert(ajouterBlocDansBDD(c, 1, 12345, "Data", "000", 0, "ABC") == 0);

    // Fail case
    mock_exec_status = PGRES_FATAL_ERROR;
    assert(ajouterBlocDansBDD(c, 1, 12345, "Data", "000", 0, "ABC") == -1);

    printf("PASSED\n");
}

void test_cartes() {
    printf("[TEST] Cartes (Creation)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;

    mock_exec_status = PGRES_COMMAND_OK;
    assert(creerCarteDansBDD(c, "10", "Titre", "10", "Desc", "10", "Rare", "1") == 0);

    printf("PASSED\n");
}

void test_main_joueur() {
    printf("[TEST] Main Joueur (Ajout/Retrait/Compte)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;

    // 1. Ajouter
    mock_exec_status = PGRES_COMMAND_OK;
    assert(ajouterMainDansBDD(c, "10", "1") == 0);

    // 2. Retirer (Success: 1 row affected)
    mock_exec_status = PGRES_COMMAND_OK; // Or Tuples OK depending on implementation
    // retirerMainDansBDD calls requeteBDDReturnPGresult which checks for COMMAND_OK or TUPLES_OK
    mock_exec_status = PGRES_TUPLES_OK; // PQcmdTuples works on result
    strcpy(mock_cmd_tuples, "1"); 
    assert(retirerMainDansBDD(c, "10", "1") == 0);

    // 3. Retirer (Fail: 0 rows affected)
    strcpy(mock_cmd_tuples, "0");
    assert(retirerMainDansBDD(c, "10", "1") == -1);

    // 4. Compte
    mock_ntuples = 5;
    assert(nombreCarteDansMainDansBDD(c, "1") == 5);

    printf("PASSED\n");
}

void test_joueur_profile() {
    printf("[TEST] Joueur Profile (Modifs/Ajout)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;
    mock_exec_status = PGRES_COMMAND_OK;

    assert(modifierNomDansBDD(c, "1", "NewName") == 0);
    assert(modifierCartePrefDansBDD(c, "1", "99") == 0);
    assert(modifierImageProfilDansBDD(c, "1", "5") == 0);
    
    assert(ajouterJoueurDansBDD(c, "1", "Nom", "Login", "Pass", "false") == 0);

    printf("PASSED\n");
}

void test_actions() {
    printf("[TEST] Actions (Ajout)... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;
    mock_exec_status = PGRES_COMMAND_OK;

    assert(ajouterActionDansBDD(c, "TYPE", "DATA", 1, 1, 2) == 0);

    printf("PASSED\n");
}

void test_vider() {
    printf("[TEST] Vider BDD... ");
    reset_mocks();
    PGconn *c = (PGconn*)0x1234;
    mock_exec_status = PGRES_COMMAND_OK;

    assert(viderBDD(c) == 0);

    printf("PASSED\n");
}

// =====================================================
// ===================    MAIN    ======================
// =====================================================

int main() {
    printf("\n===== UNIT TESTS: BDD.c (BICEP with Mocks) =====\n\n");

    test_connexion_et_check();
    test_requete_execution();
    test_requete_return_result();
    test_images();
    test_blocs();
    test_cartes();
    test_main_joueur();
    test_joueur_profile();
    test_actions();
    test_vider();

    printf("\n>>> ALL BDD TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}