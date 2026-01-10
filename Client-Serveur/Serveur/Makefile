# --- COMMANDES ---
# make                  : Compile le serveur
# make tests            : Compile tous les tests présents dans le dossier tests/
# make run              : Lance le serveur (par défaut se connecte à la BDD : host=linserv-info-01.campus.unice.fr dbname=ld401629)
# Lance le serveur qui se connecte la BDD en argument
# make run DB_INFO="host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629"
# make run-test T=xxx   : Lance un test spécifique (ex: make run-test T=test_bdd)
# make clean            : Nettoie tout

# --- CONFIGURATION ---
NAME      = serveur
CC        = gcc
BUILD_DIR = build
BIN_DIR   = $(BUILD_DIR)/bin
OBJ_DIR   = $(BUILD_DIR)/obj
TEST_OBJ_DIR = $(OBJ_DIR)/tests

# Chemins
SRC_DIR   = src
INC_DIR   = include
TEST_DIR  = tests

# --- FICHIERS ---
# Sources du serveur
SRCS = $(wildcard $(SRC_DIR)/*.c)
OBJS = $(SRCS:$(SRC_DIR)/%.c=$(OBJ_DIR)/%.o)

# Tests
TEST_SRCS = $(wildcard $(TEST_DIR)/*.c)
TEST_BINS = $(TEST_SRCS:$(TEST_DIR)/%.c=$(BIN_DIR)/%)

# --- FLAGS ---
PG_CFLAGS = $(shell pg_config --includedir)
CFLAGS    = -I$(INC_DIR) -I$(PG_CFLAGS) -pthread -Wall -Wextra -g
LIBS      = -lcrypto -lpq -pthread

# Info BDD par défaut (surchargeable via ligne de commande)
DB_INFO ?= host=linserv-info-01.campus.unice.fr dbname=ld401629 user=ld401629 password=ld401629

# --- RÈGLES PRINCIPALES ---

all: $(BIN_DIR)/$(NAME)

# Compilation du serveur
$(BIN_DIR)/$(NAME): $(OBJS) | $(BIN_DIR)
	$(CC) $(OBJS) -o $@ $(LIBS)
	@echo "✓ Serveur compilé : $@"

# Compilation générique des objets (.c -> .o)
$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c | $(OBJ_DIR)
	$(CC) $(CFLAGS) -c $< -o $@

$(TEST_OBJ_DIR)/%.o: $(TEST_DIR)/%.c | $(TEST_OBJ_DIR)
	$(CC) $(CFLAGS) -c $< -o $@

# --- GESTION INTELLIGENTE DES TESTS ---

# 1. Tests Spéciaux (qui ont besoin de lier des objets réels)
# test_blockchain a besoin de la vraie logique Blockchain.o
$(BIN_DIR)/test_blockchain: $(TEST_OBJ_DIR)/test_blockchain.o $(OBJ_DIR)/Blockchain.o | $(BIN_DIR)
	$(CC) $^ -o $@ $(LIBS)
	@echo "✓ Test Blockchain compilé (Intégration)"

# test_bdd a besoin de libpq mais est autonome sur ses mocks
$(BIN_DIR)/test_bdd: $(TEST_OBJ_DIR)/test_bdd.o | $(BIN_DIR)
	$(CC) $< -o $@ -lcrypto -pthread
	@echo "✓ Test BDD compilé (Mocks)"

# 2. Tests Unitaires avec Mocks (La règle Magique !)
# On prend tous les tests, on retire ceux déjà traités ci-dessus (blockchain, bdd).
# Tout le reste utilise cette règle unique.
TESTS_SPECIAUX = $(BIN_DIR)/test_blockchain $(BIN_DIR)/test_bdd
TESTS_MOCKS    = $(filter-out $(TESTS_SPECIAUX), $(TEST_BINS))

$(TESTS_MOCKS): $(BIN_DIR)/%: $(TEST_OBJ_DIR)/%.o | $(BIN_DIR)
	$(CC) $< -o $@ $(LIBS)
	@echo "✓ Test Unitaire compilé (avec Mocks) : $@"

# Règle globale pour tout compiler
tests: $(TEST_BINS)
	@echo "✓ Tous les tests ont été compilés."

# --- OUTILS ---

run: all
	./$(BIN_DIR)/$(NAME) "$(DB_INFO)"

# Utilisation : make run-test T=test_nom_du_fichier
run-test:
	@if [ -z "$(T)" ]; then \
		echo "Liste des tests disponibles :"; \
		ls $(TEST_DIR) | sed 's/\.c//g'; \
		echo "---------------------------------"; \
		echo "Usage : make run-test T=test_nom"; \
	else \
		echo "--- Lancement de $(T) ---"; \
		$(MAKE) $(BIN_DIR)/$(T); \
		./$(BIN_DIR)/$(T) "$(DB_INFO)"; \
	fi

# Création des dossiers
$(BIN_DIR) $(OBJ_DIR) $(TEST_OBJ_DIR):
	@mkdir -p $@

clean:
	rm -rf $(BUILD_DIR)
	@echo "✓ Nettoyage effectué"

re: clean all

.PHONY: all tests run run-test clean re
