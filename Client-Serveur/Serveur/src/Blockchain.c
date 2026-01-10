// Blockchain.c
#include "../include/Blockchain.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <pthread.h>
#include <openssl/sha.h>
#include <time.h>

/*
 * Function: estHashValide
 * -----------------------
 * Checks if the provided hash meets the difficulty criteria (Proof of Work).
 * It verifies if the hash starts with 'DIFFICULTY' number of zeros.
 *
 * hash: The string representation of the hash to check.
 *
 * returns: 1 if the hash is valid, 0 otherwise.
 */
int estHashValide(const char* hash) {
    for (int i = 0; i < DIFFICULTY; i++) {
        if (hash[i] != '0') return 0;
    }
    return 1;
}

/*
 * Function: calculerHash
 * ----------------------
 * Computes the SHA-256 hash of a block based on its content.
 * It concatenates index, timestamp, data, prevHash, and nonce before hashing.
 *
 * block: Pointer to the block to hash.
 * outputBuffer: Character buffer where the resulting hex string will be stored.
 */
void calculerHash(Block* block, char* outputBuffer) {
    char input[1024];
    snprintf(input, sizeof(input), "%d%ld%s%s%d",
             block->index,
             block->timestamp,
             block->data,
             block->prevHash,
             block->nonce);

    unsigned char hash[SHA256_DIGEST_LENGTH];
    SHA256((unsigned char*)input, strlen(input), hash);

    for (int i = 0; i < SHA256_DIGEST_LENGTH; i++) {
        sprintf(outputBuffer + (i * 2), "%02x", hash[i]);
    }
    outputBuffer[64] = '\0';
}

/*
 * Function: minerBloc
 * -------------------
 * Performs the mining process (Proof of Work).
 * It continuously increments the block's nonce and recalculates the hash
 * until a valid hash (meeting the difficulty) is found.
 *
 * block: Pointer to the block to be mined.
 */
void minerBloc(Block* block) {
    while (1) {
        calculerHash(block, block->hash);
        if (estHashValide(block->hash)) break;
        block->nonce++;
    }
}

/*
 * Function: creerBlockchain
 * -------------------------
 * Initializes a new blockchain structure and creates the Genesis block.
 *
 * returns: A pointer to the newly created Blockchain structure.
 */
Blockchain* creerBlockchain() {
    Blockchain* bc = malloc(sizeof(Blockchain));
    if (!bc) return NULL;
    bc->head = bc->tail = NULL;
    bc->length = 0;

    // Genesis Block creation
    Block* genesis = malloc(sizeof(Block));
    genesis->index = 0;
    genesis->timestamp = time(NULL);
    strcpy(genesis->data, "Bloc Genesis");
    strcpy(genesis->prevHash, "0");
    genesis->nonce = 0;
    minerBloc(genesis);
    genesis->next = NULL;

    bc->head = bc->tail = genesis;
    bc->length = 1;

    return bc;
}

/*
 * Function: creerBloc
 * -------------------
 * Wrapper function that launches a thread to create and mine a new block.
 * It waits for the thread to finish before returning the new block.
 *
 * bc: Pointer to the blockchain.
 * data: The data string to store in the block.
 *
 * returns: Pointer to the newly created and mined Block.
 */
Block* creerBloc(Blockchain* bc, char data[256]) {
    pthread_t thread;
    CreerBlocArgs* args = malloc(sizeof(CreerBlocArgs));

    args->bc = bc;
    strncpy(args->data, data, 256);
    args->data[255] = '\0';
    args->result = NULL;

    // Launch the thread
    pthread_create(&thread, NULL, creerBlocDansThread, args);
    pthread_join(thread, NULL);

    Block* createdBlock = args->result;
    free(args);

    return createdBlock;
}

/*
 * Function: creerBlocDansThread
 * -----------------------------
 * Thread entry point function to create and mine a block.
 * This function is executed asynchronously (though joined immediately in creerBloc).
 *
 * arg: Pointer to CreerBlocArgs structure containing context.
 *
 * returns: NULL
 */
void* creerBlocDansThread(void* arg) {
    CreerBlocArgs* args = (CreerBlocArgs*)arg;

    Block* newBlock = malloc(sizeof(Block));
    if (!newBlock) return NULL;

    // Populate block data
    newBlock->index = args->bc->length;
    newBlock->timestamp = time(NULL);
    strncpy(newBlock->data, args->data, 256);
    newBlock->data[255] = '\0';

    strcpy(newBlock->prevHash, args->bc->tail->hash);
    newBlock->nonce = 0;

    minerBloc(newBlock); // Generates the valid hash

    newBlock->next = NULL;

    // Store the result in the arguments structure
    args->result = newBlock;

    return NULL;
}

/*
 * Function: insererBlocDansBlockchain
 * -----------------------------------
 * Appends a given block to the end of the blockchain linked list.
 * Updates the tail pointer and the length of the chain.
 *
 * bc: Pointer to the blockchain.
 * bloc: Pointer to the block to insert.
 */
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc) {
    // If the blockchain is empty (edge case, though usually has Genesis)
    if (bc->head == NULL) {
        bc->head = bloc;
        bc->tail = bloc;
        bloc->index = 0;
        strcpy(bloc->prevHash, "0");
    } else {
        bloc->index = bc->length;
        //strncpy(bloc->prevHash, bc->tail->hash, 65);
        bc->tail->next = bloc;
        bc->tail = bloc;
    }

    bc->length++;
}

/*
 * Function: verificationBlockchain
 * --------------------------------
 * Iterates through the entire blockchain to verify its integrity.
 * Checks:
 * 1. Proof of Work (Difficulty)
 * 2. Hash chaining (prevHash matches previous block's hash)
 * 3. Data integrity (Recalculated hash matches stored hash)
 *
 * bc: Pointer to the blockchain to verify.
 *
 * returns: 1 if valid, 0 if invalid.
 */
int verificationBlockchain(Blockchain* bc) {
    if (!bc || !bc->head) return 0;

    Block* current = bc->head;
    Block* previous = NULL;
    int valide = 1;

    while (current) {
        // Verify Difficulty
        if (!estHashValide(current->hash)) {
            printf("Bloc %d invalide : difficulté non respectée.\n", current->index);
            valide = 0;
        }

        // Verify Chaining
        if (previous != NULL && strcmp(current->prevHash, previous->hash) != 0) {
            printf("Bloc %d invalide : prevHash incorrect.\n", current->index);
            valide = 0;
        }

        // Verify Data Integrity
        char recalculated[65];
        calculerHash(current, recalculated);
        if (strcmp(recalculated, current->hash) != 0) {
            printf("Bloc %d invalide : le hash ne correspond pas aux données.\n", current->index);
            valide = 0;
        }

        previous = current;
        current = current->next;
    }

    if (valide)
        printf("Blockchain valide !\n");
    else
        printf("Blockchain invalide.\n");

    return valide;
}

/*
 * Function: afficheBlockchain
 * ---------------------------
 * Prints the details of every block in the blockchain to the console.
 *
 * bc: Pointer to the blockchain to display.
 */
void afficheBlockchain(Blockchain* bc) {
    Block* current = bc->head;
    while (current) {
        printf("==== Bloc %d ====\n", current->index);
        printf("Timestamp : %ld\n", current->timestamp);
        printf("Data      : %s\n", current->data);
        printf("PrevHash  : %s\n", current->prevHash);
        printf("Nonce     : %d\n", current->nonce);
        printf("Hash      : %s\n", current->hash);
        printf("=================\n");
        if(current->next){
            printf("        |        \n");
        }
        current = current->next;
    }
}

/*
 * Function: libereBlockchain
 * --------------------------
 * Frees all memory allocated for the blockchain and its blocks.
 *
 * bc: Pointer to the blockchain to free.
 */
void libereBlockchain(Blockchain* bc) {
    Block* current = bc->head;
    while (current) {
        Block* tmp = current;
        current = current->next;
        free(tmp);
    }
    free(bc);
}

