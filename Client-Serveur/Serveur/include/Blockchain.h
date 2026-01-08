#ifndef BLOCKCHAIN_H
#define BLOCKCHAIN_H

#include <time.h>

#define DIFFICULTY 2

// Structure representing a single block
typedef struct Block {
    int index;
    time_t timestamp;
    char data[256];
    char prevHash[65];
    char hash[65];
    int nonce;
    struct Block* next;
} Block;

// Structure representing the Blockchain list
typedef struct {
    Block* head;
    Block* tail;
    int length;
} Blockchain;

// Arguments struct for threading block creation
typedef struct {
    Blockchain* bc;
    char data[256];
    Block* result;
} CreerBlocArgs;


// --- Main Blockchain Functions ---

/* Initializes a new blockchain with a Genesis block. */
Blockchain* creerBlockchain();

/* Creates and mines a new block (multithreaded wrapper). */
Block* creerBloc(Blockchain* bc, char data[256]);

/* Thread worker for block creation/mining. */
void* creerBlocDansThread(void* arg);

/* Adds a mined block to the chain. */
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc);

/* Debug: Prints the chain to console. */
void afficheBlockchain(Blockchain* bc);

/* Verifies integrity (hashes and linkage). Returns 1 if valid. */
int verificationBlockchain(Blockchain* bc);

/* Frees memory. */
void libereBlockchain(Blockchain* bc);


// --- Internal Helper Functions ---

/* Computes SHA-256 hash of block contents. */
void calculerHash(Block* block, char* outputBuffer);

/* PoW: Incr nonces until hash meets difficulty. */
void minerBloc(Block* block);

/* Checks if hash starts with DIFFICULTY zeros. */
int estHashValide(const char* hash);

#endif