/*
 * test_transfert_image.c
 * Unit tests for TransfertImage.c using Mocks.
 *
 * Tested Functions:
 * - traiter_Image()
 * - recuperer_envoie_Image()
 *
 * BICEP Method:
 * B -> Boundary : Zero size image
 * I -> Invalid  : Non-existent image ID
 * C -> Correct  : Valid upload and download scenarios
 * E -> Error    : DB errors, Allocation errors
 * P -> Path     : Socket Read -> DB Insert -> Socket Write
 */

// --- PREVENT REAL HEADER INCLUSION ---
// Defines guards to prevent conflicting types with real libpq-fe.h
#define LIBPQ_FE_H 1
#define POSTGRES_FE_H 1

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include <unistd.h> // Required for ssize_t

// --- MOCK TYPES (MUST BE BEFORE INCLUDES) ---
// We define these types HERE so BDD.h (included by TransfertImage.h) sees them.
typedef struct pg_conn PGconn;
typedef struct pg_result PGresult; // <--- AJOUT CRUCIAL ICI
typedef unsigned int Oid;

// --- FORWARD DECLARATIONS OF MOCKS ---
// Essential prototypes needed before including source file
int insererImageBDD(PGconn* conn, int idImage, const char* fileName, long fileSize, unsigned char* fileData);
int recuperer_image(PGconn* conn, int imageId, char** fileName, long* fileSize, unsigned char** fileData);
int read_line(int sock, char *buf, int max);

// Mocking system calls overrides
ssize_t read(int fd, void *buf, size_t count);
ssize_t send(int sock, const void *msg, size_t len, int flags);

// --- INCLUDES ---
// We include the header to get function prototypes
#include "../include/TransfertImage.h"

// We include the source directly to test internal logic
#include "../src/TransfertImage.c"

// =====================================================
// ===============        MOCKS        =================
// =====================================================

// --- Globals ---
PGconn *conn = NULL;

// --- Mock Socket / IO ---
static int read_index = 0;
static char* read_script[16];

static unsigned char fake_binary[4096];
static int fake_binary_size = 0;
static int fake_binary_read_cursor = 0;

static char last_send_msg[4096];
static int send_called = 0;

/*
 * Mock: read_line
 * Simulates reading a text line from the socket (Protocol Metadata).
 */
int read_line(int sock, char *buf, int max) {
    (void)sock; (void)max;
    if (read_script[read_index] == NULL) return 0;
    strcpy(buf, read_script[read_index++]);
    return 1;
}

/*
 * Mock: read
 * Simulates reading binary data from the socket.
 */
ssize_t read(int fd, void *buf, size_t count) {
    (void)fd;
    if (fake_binary_read_cursor >= fake_binary_size) return 0;

    int remaining = fake_binary_size - fake_binary_read_cursor;
    int to_copy = (remaining > (int)count) ? (int)count : remaining;

    memcpy(buf, fake_binary + fake_binary_read_cursor, to_copy);
    fake_binary_read_cursor += to_copy;
    return (ssize_t)to_copy;
}

/*
 * Mock: send
 * Captures data sent to the client (Header + Binary).
 */
ssize_t send(int sock, const void *msg, size_t len, int flags) {
    (void)sock; (void)flags;
    // We concatenate sends to verify the full transmission
    if (strlen(last_send_msg) + len < sizeof(last_send_msg) - 1) {
        strncat(last_send_msg, (char*)msg, len);
    }
    send_called++;
    return (ssize_t)len;
}

// --- Mock BDD ---
static int mock_insererImage_ret = 0;
static int mock_recupererImage_ret = 0;

/*
 * Mock: insererImageBDD
 * Simulates database insertion of an image blob.
 */
int insererImageBDD(PGconn* c, int id, const char* nom, long taille, unsigned char* data) {
    (void)c; (void)id; (void)nom; (void)taille; (void)data;
    return mock_insererImage_ret;
}

/*
 * Mock: recuperer_image
 * Simulates database retrieval of an image blob.
 * Allocates memory that the SUT (System Under Test) is expected to free.
 */
int recuperer_image(PGconn* c, int id, char** nom, long* taille, unsigned char** data) {
    (void)c; (void)id;

    if (mock_recupererImage_ret != 0) return -1;

    // Simulate finding the image
    *nom = malloc(64);
    strcpy(*nom, "image_test.png");
    
    *taille = 4;
    *data = malloc(4);
    memcpy(*data, "DATA", 4);
    
    return 0;
}

// =====================================================
// ===============      TEST UTILS       ===============
// =====================================================
void reset_all() {
    // Reset Read Line Script
    read_index = 0;
    for(int i=0; i<16; i++) read_script[i] = NULL;

    // Reset Binary Read Simulation
    fake_binary_size = 0;
    fake_binary_read_cursor = 0;
    memset(fake_binary, 0, sizeof(fake_binary));

    // Reset Send Capture
    send_called = 0;
    memset(last_send_msg, 0, sizeof(last_send_msg));

    // Reset BDD Flags
    mock_insererImage_ret = 0;
    mock_recupererImage_ret = 0;
}

// =====================================================
// ===================== TESTS =========================
// =====================================================

/*
 * Test: test_traiter_Image_nominal
 * --------------------------------
 * Objective: Verify successful image upload handling.
 * Scenario: Client sends ID, Name, Size(4), and 4 bytes of data.
 * Expected: Data read correctly, inserted into DB, success message sent.
 */
void test_traiter_Image_nominal() {
    printf("[TEST] traiter_Image (Nominal)... ");
    reset_all();

    // Protocol: ID -> Name -> Size
    read_script[0] = "10";          
    read_script[1] = "img.png";     
    read_script[2] = "4";           

    // Binary Data
    memcpy(fake_binary, "ABCD", 4);
    fake_binary_size = 4;

    int ret = traiter_Image(100);

    assert(ret == 0);
    assert(strstr(last_send_msg, "Image insérée") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_traiter_Image_erreur_BDD
 * -----------------------------------
 * Objective: Verify handling of DB insertion failure.
 * Scenario: DB insertion function returns -1.
 * Expected: Function detects error, sends error message to client.
 */
void test_traiter_Image_erreur_BDD() {
    printf("[TEST] traiter_Image (DB Error)... ");
    reset_all();

    read_script[0] = "10";
    read_script[1] = "img.png";
    read_script[2] = "4";

    memcpy(fake_binary, "ABCD", 4);
    fake_binary_size = 4;

    mock_insererImage_ret = -1; // Simulate failure

    int ret = traiter_Image(100);

    assert(ret == 0); 
    assert(strstr(last_send_msg, "Erreur insertion image") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_traiter_Image_taille_zero
 * ------------------------------------
 * Objective: Check behavior with empty file.
 * Scenario: File size 0.
 * Expected: Reads nothing loop doesn't run, inserts empty blob.
 */
void test_traiter_Image_taille_zero() {
    printf("[TEST] traiter_Image (Boundary: Size 0)... ");
    reset_all();

    read_script[0] = "10";
    read_script[1] = "empty.png";
    read_script[2] = "0";

    int ret = traiter_Image(100);

    assert(ret == 0);
    assert(strstr(last_send_msg, "Image insérée") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_recuperer_image_originale
 * ------------------------------------
 * Objective: Verify retrieval of an 'Original' image (ID <= 50).
 * Scenario: Request image ID 10.
 * Expected: Header contains "RECUP IMAGE ORIGINALE".
 */
void test_recuperer_image_originale() {
    printf("[TEST] recuperer_envoie_Image (Original)... ");
    reset_all();

    int ret = recuperer_envoie_Image(100, 10); // ID 10 <= 50

    assert(ret == 0);
    assert(strstr(last_send_msg, "RECUP IMAGE ORIGINALE") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_recuperer_image_personnalisee
 * ----------------------------------------
 * Objective: Verify retrieval of a 'Custom' image (ID > 50).
 * Scenario: Request image ID 100.
 * Expected: Header contains "RECUP IMAGE PERSONNALISEE".
 */
void test_recuperer_image_personnalisee() {
    printf("[TEST] recuperer_envoie_Image (Custom)... ");
    reset_all();

    int ret = recuperer_envoie_Image(100, 100); // ID 100 > 50

    assert(ret == 0);
    assert(strstr(last_send_msg, "RECUP IMAGE PERSONNALISEE") != NULL);
    printf("PASSED\n");
}

/*
 * Test: test_recuperer_image_inexistante
 * --------------------------------------
 * Objective: Verify handling of non-existent image.
 * Scenario: DB retrieval fails.
 * Expected: Returns -1, sends error message.
 */
void test_recuperer_image_inexistante() {
    printf("[TEST] recuperer_envoie_Image (Not Found)... ");
    reset_all();

    mock_recupererImage_ret = -1; // Simulate Not Found

    int ret = recuperer_envoie_Image(100, 10);

    assert(ret == -1);
    assert(strstr(last_send_msg, "Image non récupérée") != NULL);
    printf("PASSED\n");
}

// =====================================================
// ===================    MAIN    ======================
// =====================================================
int main() {
    printf("\n===== UNIT TESTS: TransfertImage (BICEP) =====\n\n");

    test_traiter_Image_nominal();
    test_traiter_Image_erreur_BDD();
    test_traiter_Image_taille_zero();

    test_recuperer_image_originale();
    test_recuperer_image_personnalisee();
    test_recuperer_image_inexistante();

    printf("\n>>> ALL IMAGE TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}