# 1. Le Compilateur Java et la Machine Virtuelle
JC = javac
JVM = java

# 2. La classe principale (celle qui contient le main)
MAIN = App

# 3. Les flags (options) : -g permet d'avoir les infos de debug (numéros de lignes en cas d'erreur)
JFLAGS = -g

# 4. Liste explicite de tes fichiers sources
SRCS = App.java \
       Serveur.java \
       Commande.java \
       Rarete.java \
       Block.java \
       BlockCombat.java \
       BlockCreationCarte.java \
       BlockDebloquageCarte.java \
       BlockEchange.java \
       BlockSuppressionCarte.java \
       RetourServeur.java \
       DemandeEchange.java \
       Client.java \
       Carte.java

# 5. Définition des fichiers compilés (.class)
CLASSES = $(SRCS:.java=.class)

# --- RÈGLES ---

# Règle par défaut : Compile tout
all: $(CLASSES)

# Règle de compilation : On compile TOUS les fichiers d'un coup
# C'est plus sûr en Java pour gérer les dépendances entre fichiers (A a besoin de B qui a besoin de A)
$(CLASSES): $(SRCS)
	$(JC) $(JFLAGS) $(SRCS)

# Règle pour lancer le programme
run: all
	$(JVM) $(MAIN)

# Nettoyage des fichiers .class générés
clean:
	rm -f *.class

# Règle pour tout refaire à zéro
re: clean all
