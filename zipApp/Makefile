# Makefile pour SAE301 avec JavaFX 21 (Linux)

# Chemin vers le SDK JavaFX
JAVA_FX = javafx21/lib

# Modules JavaFX à charger
JAVA_FX_MODULES = javafx.controls,javafx.fxml,javafx.graphics,javafx.base,javafx.media

# Dossiers sources et output
SRC_DIR = src
BIN_DIR = bin

# Dossier musique (situé à la racine du projet)
MUSIC_DIR = music

# Fichier temporaire contenant la liste des sources
SOURCES = sources.txt

# Commandes Java
JAVAC = javac
JAVA = java

# Classe principale
MAIN_CLASS = classesPrincipales.App

# ================================================================ #
# Compilation
# ================================================================ #
compile:
	@echo "🔍 Recherche des fichiers .java..."
	mkdir -p $(BIN_DIR)
	find $(SRC_DIR) -name "*.java" > $(SOURCES)

	@echo "⚙️  Compilation en cours..."
	$(JAVAC) \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-d $(BIN_DIR) @$(SOURCES)

	rm $(SOURCES)
	@echo "✔ Compilation terminée !"

	# Copier tous les dossiers logos vers bin
	@echo "📁 Copie des ressources (logos)..."
	find $(SRC_DIR) -type d -name logos | while read dir; do \
		relpath=$${dir#$(SRC_DIR)/}; \
		mkdir -p $(BIN_DIR)/$${relpath}; \
		cp -r $${dir}/* $(BIN_DIR)/$${relpath}/; \
	done

	# Copier le dossier music vers bin
	@echo "🎵 Copie des musiques..."
	mkdir -p $(BIN_DIR)/$(MUSIC_DIR)
	cp -r $(MUSIC_DIR)/* $(BIN_DIR)/$(MUSIC_DIR)/

	@echo "✔ Ressources copiées !"

# ================================================================ #
# Exécution
# ================================================================ #
run: compile
	@echo "🚀 Lancement de l'application..."
	$(JAVA) \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-cp $(BIN_DIR) $(MAIN_CLASS)

# ================================================================ #
# Exécution hors-écran (VM sans interface graphique)
# ================================================================ #
run-headless:
	@echo "🖥️  Lancement en mode headless (xvfb)..."
	xvfb-run $(JAVA) \
		-Dprism.order=sw \
		--module-path $(JAVA_FX) --add-modules $(JAVA_FX_MODULES) \
		-cp $(BIN_DIR) $(MAIN_CLASS)

# ================================================================ #
# Nettoyage
# ================================================================ #
clean:
	@echo "🧽 Nettoyage du dossier bin..."
	rm -rf $(BIN_DIR)
	@echo "✔ Clean terminé !"
