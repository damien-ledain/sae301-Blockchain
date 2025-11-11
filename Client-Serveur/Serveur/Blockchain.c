// Blockchain.c
#include "Blockchain.h"
#include "Serveur.h"
#include "Thread.h"
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <openssl/sha.h>
#include <time.h>

// Vérifie si un hash commence par DIFFICULTY zéros
int estHashValide(const char* hash) {
    for (int i = 0; i < DIFFICULTY; i++) {
        if (hash[i] != '0') return 0;
    }
    return 1;
}

// Calcul du hash SHA-256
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

// Mining du bloc
void minerBloc(Block* block) {
    while (1) {
        calculerHash(block, block->hash);
        if (estHashValide(block->hash)) break;
        block->nonce++;
    }
}

// Création de la blockchain avec le bloc Genesis
Blockchain* creerBlockchain() {
    Blockchain* bc = malloc(sizeof(Blockchain));
    if (!bc) return NULL;
    bc->head = bc->tail = NULL;
    bc->length = 0;

    // Bloc Genesis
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

// Crée un Bloc et le renvoie
Block* creerBloc(Blockchain* bc, char data[256]) {
    pthread_t thread;
    CreerBlocArgs* args = malloc(sizeof(CreerBlocArgs));

    args->bc = bc;
    strncpy(args->data, data, 256);
    args->data[255] = '\0';
    args->result = NULL;

    // Lancement du thread
    pthread_create(&thread, NULL, creerBlocDansThread, args);
    pthread_join(thread, NULL);

    Block* createdBlock = args->result;
    free(args);

    return createdBlock;
}

// Fonction thread pour créer le bloc
void* creerBlocDansThread(void* arg) {
    CreerBlocArgs* args = (CreerBlocArgs*)arg;

    Block* newBlock = malloc(sizeof(Block));
    if (!newBlock) return NULL;

    // Remplissage du bloc
    newBlock->index = args->bc->length;
    newBlock->timestamp = time(NULL);
    strncpy(newBlock->data, args->data, 256);
    newBlock->data[255] = '\0';

    strcpy(newBlock->prevHash, args->bc->tail->hash);
    newBlock->nonce = 0;

    minerBloc(newBlock); // Génère le hash

    newBlock->next = NULL;

    // Mettre le bloc en résultat
    args->result = newBlock;

    return NULL;
}

// Insérer le bloc dans la Blockchain
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc) {
    pthread_mutex_lock(&lock);

    // Si la blockchain est vide
    if (bc->head == NULL) {
        bc->head = bloc;
        bc->tail = bloc;
        bloc->index = 0;
        strcpy(bloc->prevHash, "0");
    } else {
        bloc->index = bc->length;
        strncpy(bloc->prevHash, bc->tail->hash, 65);
        bc->tail->next = bloc;
        bc->tail = bloc;
    }

    bc->length++;

    pthread_mutex_unlock(&lock);
}

// Vérifie la validité de la blockchain
int verificationBlockchain(Blockchain* bc) {
    if (!bc || !bc->head) return 0;

    Block* current = bc->head;
    Block* previous = NULL;
    int valide = 1;

    while (current) {
        // Vérifie la difficulté
        if (!estHashValide(current->hash)) {
            printf("Bloc %d invalide : difficulté non respectée.\n", current->index);
            valide = 0;
        }

        // Vérifie le chaînage
        if (previous && strcmp(current->prevHash, previous->hash) != 0) {
            printf("Bloc %d invalide : prevHash incorrect.\n", current->index);
            valide = 0;
        }

        // Vérifie que le hash correspond bien aux données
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

// Affiche la blockchain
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

// Libère la mémoire
void libereBlockchain(Blockchain* bc) {
    Block* current = bc->head;
    while (current) {
        Block* tmp = current;
        current = current->next;
        free(tmp);
    }
    free(bc);
}

