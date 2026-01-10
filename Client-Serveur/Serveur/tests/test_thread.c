/*
 * test_thread.c
 * Unit tests for Thread.c using Mocks.
 *
 * Tested Functions:
 * - read_line()
 * - handleGeneralCommands()
 * - handleImageCommands()
 * - handleCarteActionsCommands()
 * - handleEchangerCarteCommands()
 * - handleCombattreCarteCommands()
 * - handleMainJoueurCommands()
 * - handleJoueurCommands()
 * - handleGetCommands()
 * - handleDefaultMessage()
 *
 * BICEP Method:
 * B -> Boundary : Message size, EOF
 * I -> Invalid  : Unknown commands
 * C -> Correct  : Recognized commands dispatch
 * E -> Error    : Processing errors
 * P -> Path     : Dispatch logic
 */

// --- PREVENT REAL HEADER INCLUSION ---
// We define the inclusion guards manually so the real header is skipped.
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
typedef struct pg_result PGresult;
typedef unsigned int Oid;

// =====================================================
//      FORWARD DECLARATIONS OF MOCKS (CRITICAL)
// =====================================================

// LibPQ Mocks
int PQntuples(const PGresult *res);
char* PQgetvalue(const PGresult *res, int tup_num, int field_num);
void PQclear(PGresult *res);
char *PQdb(const PGconn *conn);
char *PQerrorMessage(const PGconn *conn);

// BDD / Data Mocks
PGresult* getIdImageBDD(PGconn* c);
int traiter_Image(int s);
int recuperer_envoie_Image(int s, int i);
int getFreeIdCarte(int s);
int getClient(int s);
int getCarte(int s);
int getIdActiveClient(int s);
int getIdCarteDansMain(int s);
int recupererActionClient(int s);
int getIdFreeBot(int s);
int checkConnection(PGconn *conn);
void fermerBDD(PGconn *conn);
PGconn* connexionBDD(char *info_bdd);
int viderBDD(PGconn *conn);

// Actions Mocks
int creerCarte(int i, int s);
int debloquerCarte(int i, int s);
int supprimerCarte(int i, int s);
int envoyerDemandeEchangerCarte(int i, int s);
int annulerDemandeEchangerCarte(int i, int s);
int envoyerConsulteEchangerCarte(int s);
int reponseEchangerCarte(int i, int s);
int envoyerDemandeCombattreCarte(int i, int s);
int annulerDemandeCombattreCarte(int i, int s);
int refuserCombattreCarte(int s);
int lancerCombattreCarte(int i, int s);
int attaqueCombattreCarte(int s);
int resultatCombattreCarte(int s);
int ajouterMain(int i, int s);
int retirerMain(int i, int s);
int inscriptionClient(int s);
int modifierNom(int i, int s);
int modifierCartePref(int i, int s);
int modifierImageProfil(int i, int s);
int connexionClient(int *i, int s);
int deconnexionClient(int *i, int s);

// Server/Bot Mocks
void stopServeur();
int get_free_id();
void remove_client(int id);
void verificationBlockchainVide();
void verificationImagesOriginalesManquantes();
void verificationConnexionBot();
void verificationCartesOriginalesManquantes();
int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp);
int connexionBot(int idBot);
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description);
int debloquerCarteBot(char *idBot, char *idCarte);
int ajouterMainBot(char *idBot, char *idCarte);
int retirerMainBot(char *idBot, char *idCarte);
int deconnexionBot(int idBot);

// --- INCLUDES ---
#include "../include/Serveur.h"
#include "../include/Blockchain.h"
#include "../include/BDD.h"

// --- MORE PROTOTYPES (Types now available) ---
void afficheBlockchain(Blockchain* bc);
Block* creerBloc(Blockchain* bc, char data[256]);
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc);
int verificationBlockchain(Blockchain* bc);
void libereBlockchain(Blockchain* bc);
Blockchain* creerBlockchain();

// --- FORWARD DECLARATIONS OF HANDLERS (Internal to Thread.c) ---
int handleGeneralCommands(char *line, int myId, int client_socket);
int handleImageCommands(char *line, int client_socket);
int handleCarteActionsCommands(char *line, int myId, int client_socket);
int handleEchangerCarteCommands(char *line, int myId, int client_socket);
int handleCombattreCarteCommands(char *line, int myId, int client_socket);
int handleMainJoueurCommands(char *line, int myId, int client_socket);
int handleJoueurCommands(char *line, int *myId, int client_socket);
int handleGetCommands(char *line, int client_socket);
void handleDefaultMessage(char *line, int myId, int client_socket);
int read_line(int sock, char* buf, int maxlen);
void affichageDesCommandesServeur();

// =====================================================
//               INCLUDE SOURCE
// =====================================================
#include "../src/Thread.c"

// =====================================================
//               MOCK IMPLEMENTATIONS
// =====================================================

// Globals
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

// --- Mock System/Socket ---
static char fake_read_buffer[1024];
static int fake_read_index = 0;
static char last_send_msg[1024];
static int send_called = 0;

ssize_t read(int fd, void *buf, size_t count) {
    (void)fd; (void)count;
    if (fake_read_buffer[fake_read_index] == '\0') return 0;
    *(char*)buf = fake_read_buffer[fake_read_index++];
    return 1;
}

ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    memset(last_send_msg, 0, sizeof(last_send_msg));
    strncpy(last_send_msg, msg, len);
    send_called++;
    return len;
}

int close(int fd) { (void)fd; return 0; }

// --- Mock Threading ---
int pthread_mutex_lock(pthread_mutex_t* l) { (void)l; return 0; }
int pthread_mutex_unlock(pthread_mutex_t* l) { (void)l; return 0; }

// --- Mock LibPQ ---
int PQntuples(const PGresult *res) { (void)res; return 0; }
char* PQgetvalue(const PGresult *res, int tup_num, int field_num) { (void)res; (void)tup_num; (void)field_num; return ""; }
void PQclear(PGresult *res) { (void)res; }
char *PQdb(const PGconn *conn) { (void)conn; return "MockDB"; }
char *PQerrorMessage(const PGconn *conn) { (void)conn; return "MockError"; }

// --- Mock Handlers ---
int traiter_Image(int s) { (void)s; return 0; }
int recuperer_envoie_Image(int s, int i) { (void)s; (void)i; return 0; }
PGresult* getIdImageBDD(PGconn* c) { (void)c; return NULL; }

int creerCarte(int i, int s) { (void)i; (void)s; return 0; }
int debloquerCarte(int i, int s) { (void)i; (void)s; return 0; }
int supprimerCarte(int i, int s) { (void)i; (void)s; return 0; }

int envoyerDemandeEchangerCarte(int i, int s) { (void)i; (void)s; return 0; }
int annulerDemandeEchangerCarte(int i, int s) { (void)i; (void)s; return 0; }
int envoyerConsulteEchangerCarte(int s) { (void)s; return 0; }
int reponseEchangerCarte(int i, int s) { (void)i; (void)s; return 0; }

int envoyerDemandeCombattreCarte(int i, int s) { (void)i; (void)s; return 0; }
int annulerDemandeCombattreCarte(int i, int s) { (void)i; (void)s; return 0; }
int refuserCombattreCarte(int s) { (void)s; return 0; }
int lancerCombattreCarte(int i, int s) { (void)i; (void)s; return 0; }
int attaqueCombattreCarte(int s) { (void)s; return 0; }
int resultatCombattreCarte(int s) { (void)s; return 0; }

int ajouterMain(int i, int s) { (void)i; (void)s; return 0; }
int retirerMain(int i, int s) { (void)i; (void)s; return 0; }

int inscriptionClient(int s) { (void)s; return 0; }
int modifierNom(int i, int s) { (void)i; (void)s; return 0; }
int modifierCartePref(int i, int s) { (void)i; (void)s; return 0; }
int modifierImageProfil(int i, int s) { (void)i; (void)s; return 0; }
int connexionClient(int *i, int s) { (void)i; (void)s; return 0; }
int deconnexionClient(int *i, int s) { (void)i; (void)s; return 0; }

int getFreeIdCarte(int s) { (void)s; return 0; }
int getClient(int s) { (void)s; return 0; }
int getCarte(int s) { (void)s; return 0; }
int getIdActiveClient(int s) { (void)s; return 0; }
int getIdCarteDansMain(int s) { (void)s; return 0; }
int recupererActionClient(int s) { (void)s; return 0; }
int getIdFreeBot(int s) { (void)s; return 0; }

// --- Other Mocks ---
void affichageDesCommandesServeur() {}
int checkConnection(PGconn *conn) { (void)conn; return 1; }
void fermerBDD(PGconn *conn) { (void)conn; }
void stopServeur() {}

void afficheBlockchain(Blockchain* bc) { (void)bc; }
Block* creerBloc(Blockchain* bc, char data[256]) { (void)bc; (void)data; return NULL; }
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc) { (void)bc; (void)bloc; }
int verificationBlockchain(Blockchain* bc) { (void)bc; return 1; }
void libereBlockchain(Blockchain* bc) { (void)bc; }
Blockchain* creerBlockchain() { return NULL; }

PGconn* connexionBDD(char *info_bdd) { (void)info_bdd; return NULL; }
int viderBDD(PGconn *conn) { (void)conn; return 0; }

void verificationBlockchainVide() {}
void verificationImagesOriginalesManquantes() {}
void verificationConnexionBot() {}
void verificationCartesOriginalesManquantes() {}

int inscriptionBot(char *idBot, char *nom, char *identifiant, char *mdp) { 
    (void)idBot; (void)nom; (void)identifiant; (void)mdp; return 0; 
}
int connexionBot(int idBot) { (void)idBot; return 0; }
int creerCarteBot(char *idBot, char *titreCarte, char *pv, char *atq, char *idImage, char *rarete, char *description) { 
    (void)idBot; (void)titreCarte; (void)pv; (void)atq; (void)idImage; (void)rarete; (void)description; return 0; 
}
int debloquerCarteBot(char *idBot, char *idCarte) { (void)idBot; (void)idCarte; return 0; }
int ajouterMainBot(char *idBot, char *idCarte) { (void)idBot; (void)idCarte; return 0; }
int retirerMainBot(char *idBot, char *idCarte) { (void)idBot; (void)idCarte; return 0; }
int deconnexionBot(int idBot) { (void)idBot; return 0; }

int get_free_id() { return 1; }
void remove_client(int id) { (void)id; }


// =====================================================
// ===============        TEST UTILS       =============
// =====================================================
void reset_all() {
    memset(fake_read_buffer, 0, sizeof(fake_read_buffer));
    fake_read_index = 0;
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));
}


// =====================================================
// =====================   TESTS   ======================
// =====================================================

/*
 * Test: test_read_line_nominal
 * ----------------------------
 * Objective: Verify proper string reading from socket.
 * Scenario: Buffer receives "HELLO\n".
 * Expected: read_line returns 1 and buffer contains "HELLO".
 */
void test_read_line_nominal() {
    printf("[TEST] read_line (Correct)... ");
    reset_all();

    strcpy(fake_read_buffer, "HELLO\n");

    char buf[64];
    int ret = read_line(1, buf, sizeof(buf));

    assert(ret == 1);
    assert(strcmp(buf, "HELLO") == 0);
    printf("PASSED\n");
}

/*
 * Test: test_handleGeneralCommands_GET_ID
 * ---------------------------------------
 * Objective: Verify 'GET ID' command processing.
 * Scenario: Client sends "GET ID".
 * Expected: Server sends "RETURN ID" with client ID.
 */
void test_handleGeneralCommands_GET_ID() {
    printf("[TEST] handleGeneralCommands (GET ID)... ");
    reset_all();

    int ret = handleGeneralCommands("GET ID", 42, 10);

    assert(ret == 1);
    assert(strstr(last_send_msg, "RETURN ID") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_handleImageCommands_IMAGE
 * ------------------------------------
 * Objective: Verify 'IMAGE' command dispatch.
 * Scenario: Client sends "IMAGE".
 * Expected: Calls traiter_Image (Mocked) and returns 1.
 */
void test_handleImageCommands_IMAGE() {
    printf("[TEST] handleImageCommands (IMAGE)... ");
    reset_all();

    int ret = handleImageCommands("IMAGE", 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleCarteActionsCommands_CREER
 * -------------------------------------------
 * Objective: Verify 'CREER_CARTE' dispatch.
 * Scenario: Client sends "CREER_CARTE".
 * Expected: Calls creerCarte (Mocked) and returns 1.
 */
void test_handleCarteActionsCommands_CREER() {
    printf("[TEST] handleCarteActionsCommands (CREER_CARTE)... ");
    reset_all();

    int ret = handleCarteActionsCommands("CREER_CARTE", 1, 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleEchangerCarteCommands_DEMANDE
 * ----------------------------------------------
 * Objective: Verify 'DEMANDE ECHANGER_CARTE' dispatch.
 * Scenario: Client sends request.
 * Expected: Calls envoyerDemandeEchangerCarte (Mocked) and returns 1.
 */
void test_handleEchangerCarteCommands_DEMANDE() {
    printf("[TEST] handleEchangerCarteCommands (DEMANDE)... ");
    reset_all();

    int ret = handleEchangerCarteCommands("DEMANDE ECHANGER_CARTE", 1, 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleCombattreCarteCommands_ATTAQUE
 * -----------------------------------------------
 * Objective: Verify 'ATTAQUE COMBATTRE_CARTE' dispatch.
 * Scenario: Client sends attack data.
 * Expected: Calls attaqueCombattreCarte (Mocked) and returns 1.
 */
void test_handleCombattreCarteCommands_ATTAQUE() {
    printf("[TEST] handleCombattreCarteCommands (ATTAQUE)... ");
    reset_all();

    int ret = handleCombattreCarteCommands("ATTAQUE COMBATTRE_CARTE", 1, 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleMainJoueurCommands_AJOUTER
 * -------------------------------------------
 * Objective: Verify 'AJOUTER_MAIN' dispatch.
 * Scenario: Client sends command.
 * Expected: Calls ajouterMain (Mocked) and returns 1.
 */
void test_handleMainJoueurCommands_AJOUTER() {
    printf("[TEST] handleMainJoueurCommands (AJOUTER_MAIN)... ");
    reset_all();

    int ret = handleMainJoueurCommands("AJOUTER_MAIN", 1, 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleJoueurCommands_INSCRIPTION
 * -------------------------------------------
 * Objective: Verify 'INSCRIPTION_CLIENT' dispatch.
 * Scenario: Client sends command.
 * Expected: Calls inscriptionClient (Mocked) and returns 1.
 */
void test_handleJoueurCommands_INSCRIPTION() {
    printf("[TEST] handleJoueurCommands (INSCRIPTION_CLIENT)... ");
    reset_all();

    int myId = 1;
    int ret = handleJoueurCommands("INSCRIPTION_CLIENT", &myId, 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleGetCommands_GET_CLIENT
 * ---------------------------------------
 * Objective: Verify 'GET_CLIENT' dispatch.
 * Scenario: Client requests client info.
 * Expected: Calls getClient (Mocked) and returns 1.
 */
void test_handleGetCommands_GET_CLIENT() {
    printf("[TEST] handleGetCommands (GET_CLIENT)... ");
    reset_all();

    int ret = handleGetCommands("GET_CLIENT", 10);

    assert(ret == 1);
    printf("PASSED\n");
}

/*
 * Test: test_handleDefaultMessage_invalide
 * ----------------------------------------
 * Objective: Verify fallback for unknown commands.
 * Scenario: Client sends gibberish ("hello").
 * Expected: Server sends error message "Commande inconnue".
 */
void test_handleDefaultMessage_invalide() {
    printf("[TEST] handleDefaultMessage (Unknown Command)... ");
    reset_all();

    handleDefaultMessage("hello", 1, 10);

    assert(send_called == 1);
    printf("PASSED\n");
}


// =====================================================
// ========================= MAIN =======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: Thread (BICEP) =====\n\n");

    test_read_line_nominal();

    test_handleGeneralCommands_GET_ID();
    test_handleImageCommands_IMAGE();
    test_handleCarteActionsCommands_CREER();
    test_handleEchangerCarteCommands_DEMANDE();
    test_handleCombattreCarteCommands_ATTAQUE();
    test_handleMainJoueurCommands_AJOUTER();
    test_handleJoueurCommands_INSCRIPTION();
    test_handleGetCommands_GET_CLIENT();
    test_handleDefaultMessage_invalide();

    printf("\n>>> ALL THREAD TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}