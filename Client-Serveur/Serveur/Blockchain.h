#ifndef BLOCKCHAIN_H
#define BLOCKCHAIN_H

#include <time.h>

#define DIFFICULTY 2

typedef struct Block {
    int index;
    time_t timestamp;
    char data[256];
    char prevHash[65];
    char hash[65];
    int nonce;
    struct Block* next;
} Block;

typedef struct {
    Block* head;
    Block* tail;
    int length;
} Blockchain;

typedef struct {
    Blockchain* bc;
    char data[256];
    Block* result;
} CreerBlocArgs;


// Fonctions principales
Blockchain* creerBlockchain();
Block* creerBloc(Blockchain* bc, char data[256]);
void* creerBlocDansThread(void* arg);
void insererBlocDansBlockchain(Blockchain* bc, Block* bloc);
void afficheBlockchain(Blockchain* bc);
int verificationBlockchain(Blockchain* bc);
void libereBlockchain(Blockchain* bc);

// Fonctions internes
void calculerHash(Block* block, char* outputBuffer);
void minerBloc(Block* block);
int estHashValide(const char* hash);

#endif

