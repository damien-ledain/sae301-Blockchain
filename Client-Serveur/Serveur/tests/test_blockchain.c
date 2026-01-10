/*
 * test_blockchain.c
 * Unit tests for Blockchain.c using the BICEP method.
 *
 * Tested Functions:
 * - estHashValide()
 * - calculerHash()
 * - minerBloc()
 * - creerBlockchain()
 * - creerBloc()
 * - insererBlocDansBlockchain()
 * - verificationBlockchain()
 * - libereBlockchain()
 *
 * BICEP Method:
 * B -> Boundary : Valid/Invalid hash boundaries, Genesis block
 * I -> Invalid  : Corrupted data, broken chains
 * C -> Correct  : Valid blockchain creation and mining
 * E -> Error    : Detection of tampering
 * P -> Path     : Create -> Mine -> Insert -> Verify
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <assert.h>
#include "../include/Blockchain.h"

// Helper to create a fixed-size buffer from a string
// Avoids -Wstringop-overflow warnings
void make_data(char buffer[256], const char* str) {
    memset(buffer, 0, 256);
    strncpy(buffer, str, 255);
}

// =====================================================
// ====================    TESTS    ====================
// =====================================================

/* * Test: estHashValide
 * Scenario: Check if hash meets difficulty requirements
 */
void test_estHashValide() {
    printf("[TEST] estHashValide... ");
    
    // Assuming DIFFICULTY is defined (e.g., 2)
    // Valid hash (starts with enough zeros)
    // Note: Adjust the string based on your DIFFICULTY constant
    char validHash[65] = {0};
    memset(validHash, '0', DIFFICULTY);
    strcat(validHash, "abc..."); 
    
    assert(estHashValide(validHash) == 1);

    // Invalid hash
    char invalidHash[65] = "fabc...";
    assert(estHashValide(invalidHash) == 0);

    printf("PASSED\n");
}

/* * Test: calculerHash
 * Scenario: Compute SHA256 and ensure determinism
 */
void test_calculerHash() {
    printf("[TEST] calculerHash... ");

    Block b;
    b.index = 1;
    b.timestamp = 123456789;
    strcpy(b.data, "Test Data");
    strcpy(b.prevHash, "0000abc");
    b.nonce = 0;

    char hash1[65];
    char hash2[65];

    calculerHash(&b, hash1);
    calculerHash(&b, hash2);

    // Determinism check
    assert(strcmp(hash1, hash2) == 0);
    // Length check
    assert(strlen(hash1) == 64);

    printf("PASSED\n");
}

/* * Test: minerBloc
 * Scenario: Mine a block until hash is valid
 */
void test_minerBloc() {
    printf("[TEST] minerBloc... ");

    Block b;
    b.index = 1;
    b.timestamp = 123456789;
    strcpy(b.data, "Mining Test");
    strcpy(b.prevHash, "0000abc");
    b.nonce = 0;

    // This might take a split second
    minerBloc(&b);

    // Check if the result is valid
    assert(estHashValide(b.hash) == 1);
    
    printf("PASSED\n");
}

/* * Test: creerBlockchain
 * Scenario: Initialize blockchain with Genesis block
 */
void test_creerBlockchain_genesis() {
    printf("[TEST] creerBlockchain (Genesis)... ");

    Blockchain* bc = creerBlockchain();

    assert(bc != NULL);
    assert(bc->length == 1);
    assert(bc->head != NULL);
    assert(bc->tail == bc->head);

    // Check Genesis content
    Block* genesis = bc->head;
    assert(genesis->index == 0);
    assert(strcmp(genesis->data, "Bloc Genesis") == 0);
    assert(strcmp(genesis->prevHash, "0") == 0);
    assert(estHashValide(genesis->hash) == 1);

    libereBlockchain(bc);
    printf("PASSED\n");
}

/* * Test: creerBloc & insererBlocDansBlockchain
 * Scenario: Create a new block and add it to the chain
 */
void test_creer_et_inserer() {
    printf("[TEST] creerBloc & inserer... ");

    Blockchain* bc = creerBlockchain();
    
    char data[256];
    make_data(data, "Transaction 1");
    
    Block* newB = creerBloc(bc, data);

    assert(newB != NULL);
    assert(strcmp(newB->data, "Transaction 1") == 0);
    assert(newB->index == 1);
    // Check chaining
    assert(strcmp(newB->prevHash, bc->tail->hash) == 0);

    // Insert
    insererBlocDansBlockchain(bc, newB);

    assert(bc->length == 2);
    assert(bc->tail == newB);
    assert(bc->head->next == newB);

    libereBlockchain(bc);
    printf("PASSED\n");
}

/* * Test: verificationBlockchain (Valid)
 * Scenario: Verify a clean blockchain
 */
void test_verificationBlockchain_ok() {
    printf("[TEST] verificationBlockchain (Valid)... ");

    Blockchain* bc = creerBlockchain();
    
    char d1[256], d2[256];
    make_data(d1, "Data 1");
    make_data(d2, "Data 2");

    Block* b1 = creerBloc(bc, d1);
    insererBlocDansBlockchain(bc, b1);
    Block* b2 = creerBloc(bc, d2);
    insererBlocDansBlockchain(bc, b2);

    assert(verificationBlockchain(bc) == 1);

    libereBlockchain(bc);
    printf("PASSED\n");
}

/* * Test: verificationBlockchain (Tampered Data)
 * Scenario: Modify data in a block and expect validation failure
 */
void test_verificationBlockchain_tamper_data() {
    printf("[TEST] verificationBlockchain (Tampered Data)... ");

    Blockchain* bc = creerBlockchain();
    
    char d1[256];
    make_data(d1, "Original Data");

    Block* b1 = creerBloc(bc, d1);
    insererBlocDansBlockchain(bc, b1);

    // Attack! Modify data without re-mining
    strcpy(b1->data, "Hacked Data");

    // Should detect invalid hash vs data
    assert(verificationBlockchain(bc) == 0);

    libereBlockchain(bc);
    printf("PASSED\n");
}

/* * Test: verificationBlockchain (Broken Chain)
 * Scenario: Modify prevHash link and expect failure
 */
void test_verificationBlockchain_broken_chain() {
    printf("[TEST] verificationBlockchain (Broken Chain)... ");

    Blockchain* bc = creerBlockchain();
    
    char d1[256], d2[256];
    make_data(d1, "Data 1");
    make_data(d2, "Data 2");

    Block* b1 = creerBloc(bc, d1);
    insererBlocDansBlockchain(bc, b1);
    Block* b2 = creerBloc(bc, d2);
    insererBlocDansBlockchain(bc, b2);

    // Attack! Break the link
    strcpy(b2->prevHash, "fake_hash");

    assert(verificationBlockchain(bc) == 0);

    libereBlockchain(bc);
    printf("PASSED\n");
}

// =====================================================
// ===================    MAIN    ======================
// =====================================================

int main() {
    printf("\n===== UNIT TESTS: Blockchain.c (BICEP) =====\n\n");

    test_estHashValide();
    test_calculerHash();
    test_minerBloc();
    test_creerBlockchain_genesis();
    test_creer_et_inserer();
    test_verificationBlockchain_ok();
    test_verificationBlockchain_tamper_data();
    test_verificationBlockchain_broken_chain();

    printf("\n>>> ALL BLOCKCHAIN TESTS PASSED SUCCESSFULLY <<<\n");
    return 0;
}