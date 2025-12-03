#!/bin/bash

echo "🚀 Réorganisation du projet..."

# Créer la nouvelle structure
mkdir -p build/bin build/obj
mkdir -p include
mkdir -p src
mkdir -p tests
mkdir -p scripts
mkdir -p data/images_cartes

# Déplacer les headers
echo "📁 Déplacement des headers..."
mv -f *.h include/ 2>/dev/null

# Déplacer les sources (sauf tests)
echo "📁 Déplacement des sources..."
mv -f Serveur.c Thread.c Blockchain.c BDD.c src/ 2>/dev/null

# Déplacer les tests
echo "📁 Déplacement des tests..."
mv -f testBDD.c testBlockchain.c tests/ 2>/dev/null

# Déplacer les scripts SQL
echo "📁 Déplacement des scripts SQL..."
mv -f *.sql scripts/ 2>/dev/null

# Déplacer les images (seulement images_cartes)
echo "📁 Déplacement des images..."
cp -r images_cartes/* data/images_cartes/ 2>/dev/null

# Nettoyer les anciens dossiers et fichiers
echo "🧹 Nettoyage..."
rm -rf images_cartes/ 2>/dev/null
rm -f serveur testBDD testBlockchain BDD *.o 2>/dev/null

echo "✅ Réorganisation terminée !"
