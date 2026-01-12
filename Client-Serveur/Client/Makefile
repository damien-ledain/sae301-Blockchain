# Makefile pour SAE301 avec JavaFX 21 (Linux) et JUnit 5

# ==================== CONFIGURATION ==================== #

# Chemins JavaFX
JAVA_FX = javafx21/lib
JAVA_FX_MODULES = javafx.controls,javafx.fxml,javafx.graphics,javafx.base,javafx.media

# Dossiers du projet
SRC_DIR = src
TEST_DIR = tests
BIN_DIR = bin
TEST_BIN_DIR = bin-tests
LIB_DIR = lib
MUSIC_DIR = music

# Dépendances (JUnit)
# On inclut tous les jars du dossier lib dans le classpath
JUNIT_JARS = $(LIB_DIR)/*

# Commandes
JAVAC = javac
JAVA = java

# Classe principale de l'application
MAIN_CLASS = classesPrincipales.App

# Fichiers temporaires
SOURCES = sources.txt
TEST_SOURCES = sources_test.txt

# ==================== COMPILATION APP ==================== #

compile:
	@echo "🔍 Recherche des fichiers sources .java..."
	mkdir -p $(BIN_DIR)
	find $(SRC_DIR) -name "*.java" > $(SOURCES)

	@echo "⚙️  Compilation de l'application..."
	$(JAVAC) \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-d $(BIN_DIR) @$(SOURCES)
	
	rm $(SOURCES)
	@echo "✔ Compilation App terminée !"

	# Copie des ressources (logos)
	@echo "📁 Copie des ressources..."
	find $(SRC_DIR) -type d -name logos | while read dir; do \
		relpath=$${dir#$(SRC_DIR)/}; \
		mkdir -p $(BIN_DIR)/$${relpath}; \
		cp -r $${dir}/* $(BIN_DIR)/$${relpath}/; \
	done
	
	# Copie de la musique
	mkdir -p $(BIN_DIR)/$(MUSIC_DIR)
	cp -r $(MUSIC_DIR)/* $(BIN_DIR)/$(MUSIC_DIR)/

# ==================== COMPILATION TESTS ==================== #

compile-tests: compile
	@echo "🔍 Recherche des fichiers de tests..."
	mkdir -p $(TEST_BIN_DIR)
	find $(TEST_DIR) -name "*.java" > $(TEST_SOURCES)

	@echo "⚙️  Compilation des tests..."
	# On compile les tests en ajoutant le BIN_DIR (code app) et LIB_DIR (Junit) au classpath
	$(JAVAC) \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-cp "$(BIN_DIR):$(JUNIT_JARS)" \
		-d $(TEST_BIN_DIR) @$(TEST_SOURCES)

	rm $(TEST_SOURCES)
	@echo "✔ Compilation Tests terminée !"

# ==================== EXECUTION APP ==================== #

run: compile
	@echo "🚀 Lancement de l'application..."
	$(JAVA) \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-cp $(BIN_DIR) $(MAIN_CLASS)

run-headless:
	@echo "🖥️  Lancement en mode headless..."
	xvfb-run $(JAVA) \
		-Dprism.order=sw \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-cp $(BIN_DIR) $(MAIN_CLASS)

# ==================== EXECUTION TESTS ==================== #

# Utilisation : 
#   make test           -> Lance tous les tests
#   make test class=XXX -> Lance uniquement le test XXX (ex: make test class=ParametreTest)

test: compile-tests
	@echo "🧪 Lancement des tests JUnit..."
	@if [ -z "$(class)" ]; then \
		$(JAVA) \
			--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
			-jar $(LIB_DIR)/junit-platform-console-standalone-1.10.0.jar \
			-cp "$(BIN_DIR):$(TEST_BIN_DIR)" \
			--scan-classpath; \
	else \
		echo "Focus sur le test : $(class)"; \
		$(JAVA) \
			--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
			-jar $(LIB_DIR)/junit-platform-console-standalone-1.10.0.jar \
			-cp "$(BIN_DIR):$(TEST_BIN_DIR)" \
			-c $(class); \
	fi

# ==================== NETTOYAGE ==================== #

clean:
	@echo "🧽 Nettoyage..."
	rm -rf $(BIN_DIR) $(TEST_BIN_DIR)
	@echo "✔ Clean terminé !"
