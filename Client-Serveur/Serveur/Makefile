#make           # Compile le serveur
#make tests     # Compile tous les tests
#make run       # Lance le serveur (par défaut se connecte à la BDD : host=linserv-info-01.campus.unice.fr dbname=ld401629)
#Lance le serveur qui se connecte la BDD en argument
#make run DB_INFO="host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"
#make run-test-bdd          # Lance le test BDD
#make run-test-blockchain   # Lance le test Blockchain
#make clean     # Nettoie tout
#make re        # Recompile depuis zéro

# --- CONFIGURATION ---
NAME = serveur
CC = gcc
BUILD_DIR = build
BIN_DIR = $(BUILD_DIR)/bin
OBJ_DIR = $(BUILD_DIR)/obj

# Chemins sources
SRC_DIR = src
INC_DIR = include
TEST_DIR = tests

# Fichiers
SRCS = $(SRC_DIR)/Serveur.c \
       $(SRC_DIR)/Thread.c \
       $(SRC_DIR)/Blockchain.c \
       $(SRC_DIR)/BDD.c \
       $(SRC_DIR)/ActionsCarte.c \
       $(SRC_DIR)/CombattreCarte.c \
       $(SRC_DIR)/EchangerCarte.c \
       $(SRC_DIR)/GestionJoueur.c \
       $(SRC_DIR)/MainJoueur.c \
       $(SRC_DIR)/RecuperationDonnees.c \
       $(SRC_DIR)/TransfertImage.c \
       $(SRC_DIR)/GestionBot.c

OBJS = $(SRCS:$(SRC_DIR)/%.c=$(OBJ_DIR)/%.o)

# Tests
TEST_BDD_SRC = $(TEST_DIR)/testBDD.c
TEST_BDD_OBJ = $(OBJ_DIR)/testBDD.o
TEST_BDD_BIN = $(BIN_DIR)/testBDD

TEST_BLOCKCHAIN_SRC = $(TEST_DIR)/testBlockchain.c
TEST_BLOCKCHAIN_OBJ = $(OBJ_DIR)/testBlockchain.o
TEST_BLOCKCHAIN_BIN = $(BIN_DIR)/testBlockchain

# Flags de compilation
PG_CFLAGS = $(shell pg_config --includedir)
CFLAGS = -I$(INC_DIR) -I$(PG_CFLAGS) -pthread -Wall -Wextra
LIBS = -lcrypto -lpq -pthread

# Base de données
DB_INFO ?= host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629

# --- RÈGLES PRINCIPALES ---
all: $(BIN_DIR)/$(NAME)

# Compilation du serveur principal
$(BIN_DIR)/$(NAME): $(OBJS) | $(BIN_DIR)
	$(CC) $(OBJS) -o $@ $(LIBS)
	@echo "✓ Serveur compilé : $@"

# Compilation des fichiers objets
$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c | $(OBJ_DIR)
	$(CC) $(CFLAGS) -c $< -o $@
	@echo "✓ Compilé : $<"

# Compilation des tests
$(TEST_BDD_OBJ): $(TEST_BDD_SRC) | $(OBJ_DIR)
	$(CC) $(CFLAGS) -c $< -o $@

$(TEST_BDD_BIN): $(TEST_BDD_OBJ) $(OBJ_DIR)/BDD.o | $(BIN_DIR)
	$(CC) $^ -o $@ $(LIBS)
	@echo "✓ Test BDD compilé : $@"

$(TEST_BLOCKCHAIN_OBJ): $(TEST_BLOCKCHAIN_SRC) | $(OBJ_DIR)
	$(CC) $(CFLAGS) -c $< -o $@

$(TEST_BLOCKCHAIN_BIN): $(TEST_BLOCKCHAIN_OBJ) $(OBJ_DIR)/Blockchain.o | $(BIN_DIR)
	$(CC) $^ -o $@ $(LIBS)
	@echo "✓ Test Blockchain compilé : $@"

# Compilation de tous les tests
tests: $(TEST_BDD_BIN) $(TEST_BLOCKCHAIN_BIN)

# --- CRÉATION DES DOSSIERS ---
$(BIN_DIR):
	@mkdir -p $(BIN_DIR)

$(OBJ_DIR):
	@mkdir -p $(OBJ_DIR)

# --- EXÉCUTION ---
run: all
	./$(BIN_DIR)/$(NAME) "$(DB_INFO)"

run-test-bdd: $(TEST_BDD_BIN)
	./$(TEST_BDD_BIN) "$(DB_INFO)"

run-test-blockchain: $(TEST_BLOCKCHAIN_BIN)
	./$(TEST_BLOCKCHAIN_BIN)

# --- NETTOYAGE ---
clean:
	rm -rf $(BUILD_DIR)
	@echo "✓ Nettoyage effectué"

re: clean all

.PHONY: all tests run run-test-bdd run-test-blockchain clean re
