// Thread.c
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <pthread.h>
#include <sys/socket.h>

#include "../include/Serveur.h"
#include "../include/Thread.h"
#include "../include/Blockchain.h"
#include "../include/BDD.h"

#include "../include/ActionsCarte.h"
#include "../include/CombattreCarte.h"
#include "../include/EchangerCarte.h"
#include "../include/GestionJoueur.h"
#include "../include/MainJoueur.h"
#include "../include/RecuperationDonnees.h"
#include "../include/TransfertImage.h"
#include "../include/GestionBot.h"

// Déclaration fonctions
void affichageDesThreads();

// Fonction générique de création de threads
pthread_t creerThread(void* (*fonction)(void*), void* arg) {
    pthread_t tid;
    pthread_create(&tid, NULL, fonction, arg);
    pthread_detach(tid);
    return tid;
}

// Lit une ligne depuis le socket, jusqu'à '\n', supprime '\r' si présent
int read_line(int sock, char* buf, int maxlen) {
    int i = 0;
    char c;
    while (i < maxlen - 1) {
        int r = read(sock, &c, 1);
        if (r <= 0) return 0; // déconnexion ou erreur
        if (c == '\n') break;
        buf[i++] = c;
    }
    buf[i] = 0;
    int len = strlen(buf);
    if (len > 0 && buf[len-1] == '\r') buf[len-1] = 0;
    return 1; // succès
}

// ========== THREAD CLIENT ==========

void* handle_client(void* arg) {
    int client_socket = *(int*)arg;
    free(arg);
    int myId;

    pthread_mutex_lock(&lock);
    myId = get_free_id();
    clients[nbClients].idClient = myId;
    clients[nbClients].socketClient = client_socket;
    clients[nbClients].threadId = pthread_self();
    clients[nbClients].isConnected = 0;
    nbClients++;
    pthread_mutex_unlock(&lock);

    // Affiche l'ID du client
    char msg[64];
    snprintf(msg, sizeof(msg), "Ton ID est %d\n", myId);
    send(client_socket, msg, strlen(msg), 0);

    char line[1024];
    while (1) {
        if (!read_line(client_socket, line, sizeof(line))) {
            printf("Client %d déconnecté.\n", myId);
            remove_client(myId);
            break;
        }

        // Quitter si demandé
        if (strcmp(line, "quit") == 0) {
            printf("Client %d a demandé à quitter.\n", myId);
            remove_client(myId);
            break;
        }

        // Dispatcher vers les handlers spécialisés
        if (handleGeneralCommands(line, myId, client_socket)) continue;
        if (handleImageCommands(line, client_socket)) continue;
        if (handleCarteActionsCommands(line, myId, client_socket)) continue;
        if (handleEchangerCarteCommands(line, myId, client_socket)) continue;
        if (handleCombattreCarteCommands(line, myId, client_socket)) continue;
        if (handleMainJoueurCommands(line, myId, client_socket)) continue;
        if (handleJoueurCommands(line, &myId, client_socket)) continue;
        if (handleGetCommands(line, client_socket)) continue;
        
        // Messages texte classiques (si aucune commande n'a matché)
        handleDefaultMessage(line, myId, client_socket);
    }

    close(client_socket);
    return NULL;
}

// -------------------------
// Handler pour les commandes générales
// -------------------------
int handleGeneralCommands(char *line, int myId, int client_socket) {
    if (strcmp(line, "GET ID") == 0) {
        char message[64];
        snprintf(message, sizeof(message), "RETURN ID\n%d\n", myId);
        send(client_socket, message, strlen(message), 0);
        return 1;
    }
    return 0;
}

// -------------------------
// Handler pour les commandes d'images
// -------------------------
int handleImageCommands(char *line, int client_socket) {
    if (strcmp(line, "IMAGE") == 0) {
        printf("Commande IMAGE détectée\n");
        if (traiter_Image(client_socket) < 0) {
            printf("Erreur lors de la réception de l'image\n");
            return -1; // Déclenche la sortie du while
        }
        return 1;
    }
    if (strcmp(line, "GET ID IMAGE") == 0) {
        printf("Commande GET ID IMAGE détectée\n");
        
        PGresult *result = getIdImageBDD(conn);
        int n = PQntuples(result);

        char message[4096];
        snprintf(message, sizeof(message), "RETURN ID IMAGE\n%d\n", n);

        for (int i = 0; i < n; i++) {
            const char *id = PQgetvalue(result, i, 0);
            strcat(message, id);
            strcat(message, "\n");
        }

        send(client_socket, message, strlen(message), 0);
        PQclear(result);
        return 1;
    }
    if (strcmp(line, "RECUP IMAGE") == 0) {
        printf("Commande RECUP IMAGE détectée\n");
        
        char idLine[64];
        if (!read_line(client_socket, idLine, sizeof(idLine))) {
            printf("Erreur lecture ID image\n");
            return 1;
        }

        int idImage = atoi(idLine);
        printf("ID image demandé : %d\n", idImage);
        
        if (recuperer_envoie_Image(client_socket, idImage) < 0) {
            printf("Erreur lors de la récupération de l'image\n");
        }
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les actions sur les cartes (créer, débloquer, supprimer)
// -------------------------
int handleCarteActionsCommands(char *line, int myId, int client_socket) {
    if (strcmp(line, "CREER_CARTE") == 0) {
        printf("Commande CREER_CARTE détectée\n");
        
        if (creerCarte(myId, client_socket) < 0) {
            printf("Erreur lors de la création de la carte\n");
            char message[] = "ERREUR CREER_CARTE\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "DEBLOQUER_CARTE") == 0) {
        printf("Commande DEBLOQUER_CARTE détectée\n");
        
        if (debloquerCarte(myId, client_socket) < 0) {
            printf("Erreur lors du débloquage de la carte\n");
            char message[] = "ERREUR DEBLOQUER_CARTE\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "SUPPRIMER_CARTE") == 0) {
        printf("Commande SUPPRIMER_CARTE détectée\n");
        
        if (supprimerCarte(myId, client_socket) < 0) {
            printf("Erreur lors de la suppression de la carte\n");
            char message[] = "ERREUR SUPPRIMER_CARTE\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les commandes d'échange de cartes
// -------------------------
int handleEchangerCarteCommands(char *line, int myId, int client_socket) {
    if (strcmp(line, "DEMANDE ECHANGER_CARTE") == 0) {
        printf("Commande DEMANDE ECHANGER_CARTE détectée\n");
        envoyerDemandeEchangerCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "ANNULER DEMANDE ECHANGER_CARTE") == 0) {
        printf("Commande ANNULER DEMANDE ECHANGER_CARTE détectée\n");
        annulerDemandeEchangerCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE") == 0) {
        printf("Commande DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE détectée\n");
        demanderSiClientEnAttenteEchangerCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE") == 0) {
        printf("Commande REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE détectée\n");
        reponseSiClientEnAttenteEchangerCarte(client_socket);
        return 1;
    }
    if (strcmp(line, "CONSULTE ECHANGER_CARTE") == 0) {
        printf("Commande CONSULTE ECHANGER_CARTE détectée\n");
        envoyerConsulteEchangerCarte(client_socket);
        return 1;
    }
    if (strcmp(line, "REPONSE ECHANGER_CARTE") == 0) {
        printf("Commande REPONSE ECHANGER_CARTE détectée\n");
        reponseEchangerCarte(myId, client_socket);
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les commandes de combat de cartes
// -------------------------
int handleCombattreCarteCommands(char *line, int myId, int client_socket) {
    if (strcmp(line, "DEMANDE COMBATTRE_CARTE") == 0) {
        printf("Commande DEMANDE COMBATTRE_CARTE détectée\n");
        envoyerDemandeCombattreCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "ANNULER DEMANDE COMBATTRE_CARTE") == 0) {
        printf("Commande ANNULER DEMANDE COMBATTRE_CARTE détectée\n");
        annulerDemandeCombattreCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "REFUSER COMBATTRE_CARTE") == 0) {
        printf("Commande REFUSER COMBATTRE_CARTE détectée\n");
        refuserCombattreCarte(client_socket);
        return 1;
    }
    if (strcmp(line, "DEMANDE CLIENT_EN_ATTENTE COMBATTRE_CARTE") == 0) {
        printf("Commande DEMANDE CLIENT_EN_ATTENTE COMBATTRE_CARTE détectée\n");
        demanderSiClientEnAttenteCombattreCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "REPONSE CLIENT_EN_ATTENTE COMBATTRE_CARTE") == 0) {
        printf("Commande REPONSE CLIENT_EN_ATTENTE COMBATTRE_CARTE détectée\n");
        reponseSiClientEnAttenteCombattreCarte(client_socket);
        return 1;
    }
    if (strcmp(line, "LANCER COMBATTRE_CARTE") == 0) {
        printf("Commande LANCER COMBATTRE_CARTE détectée\n");
        lancerCombattreCarte(myId, client_socket);
        return 1;
    }
    if (strcmp(line, "ATTAQUE COMBATTRE_CARTE") == 0) {
        printf("Commande ATTAQUE COMBATTRE_CARTE détectée\n");
        attaqueCombattreCarte(client_socket);
        return 1;
    }
    if (strcmp(line, "RESULTAT COMBATTRE_CARTE") == 0) {
        printf("Commande RESULTAT COMBATTRE_CARTE détectée\n");
        resultatCombattreCarte(client_socket);
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les commandes de gestion de la main du joueur
// -------------------------
int handleMainJoueurCommands(char *line, int myId, int client_socket) {
    if (strcmp(line, "AJOUTER_MAIN") == 0) {
        printf("Commande AJOUTER_MAIN détectée\n");
        
        if (ajouterMain(myId, client_socket) < 0) {
            printf("Erreur lors de l'ajout de la main\n");
            char message[] = "ERREUR AJOUTER_MAIN\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "RETIRER_MAIN") == 0) {
        printf("Commande RETIRER_MAIN détectée\n");
        
        if (retirerMain(myId, client_socket) < 0) {
            printf("Erreur lors retirer de la main\n");
            char message[] = "ERREUR RETIRER_MAIN\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les commandes de gestion du joueur
// -------------------------
int handleJoueurCommands(char *line, int *myId, int client_socket) {
    if (strcmp(line, "INSCRIPTION_CLIENT") == 0) {
        printf("Commande INSCRIPTION_CLIENT détectée\n");
        
        int result = inscriptionClient(client_socket);
        if (result < 0) {
            printf("Erreur lors de l'inscription du client\n");
            char message[256];
            if (result == -1) {
                snprintf(message, sizeof(message),
                        "ERREUR INSCRIPTION_CLIENT\n-1\n");
            }
            if (result == -2) {
                snprintf(message, sizeof(message),
                        "ERREUR INSCRIPTION_CLIENT\n-2\n");
            }
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "NOM_CLIENT") == 0) {
        printf("Commande NOM_CLIENT détectée\n");
        
        if (modifierNom(*myId, client_socket) < 0) {
            printf("Erreur lors de la modification du Nom\n");
            char message[] = "ERREUR NOM_CLIENT\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "CARTE_PREF") == 0) {
        printf("Commande CARTE_PREF détectée\n");
        
        if (modifierCartePref(*myId, client_socket) < 0) {
            printf("Erreur lors modification Carte Pref\n");
            char message[] = "ERREUR CARTE_PREF\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "IMAGE_PROFIL") == 0) {
        printf("Commande IMAGE_PROFIL détectée\n");
        
        if (modifierImageProfil(*myId, client_socket) < 0) {
            printf("Erreur lors modification Image Profil\n");
            char message[] = "ERREUR IMAGE_PROFIL\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "CONNEXION_CLIENT") == 0) {
        printf("Commande CONNEXION_CLIENT détectée\n");
        
        if (connexionClient(myId, client_socket) < 0) {
            printf("Erreur lors de la connexion du client\n");
            char message[] = "ERREUR CONNEXION_CLIENT\n0\n0\n0\n0\n0\n0\n0\nf\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "DECONNEXION_CLIENT") == 0) {
        printf("Commande DECONNEXION_CLIENT détectée\n");
        
        if (deconnexionClient(myId, client_socket) < 0) {
            printf("Erreur lors de la deconnexion du client\n");
            char message[] = "ERREUR DECONNEXION_CLIENT\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les commandes GET (récupération de données)
// -------------------------
int handleGetCommands(char *line, int client_socket) {
    if (strcmp(line, "GET_FREE_ID_CARTE") == 0) {
        printf("Commande GET_FREE_ID_CARTE détectée\n");
        
        if (getFreeIdCarte(client_socket) < 0) {
            printf("Erreur lors de récupération d'un Id libre pour Carte\n");
            char message[] = "ERREUR GET_FREE_ID_CARTE\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "GET_CLIENT") == 0) {
        printf("Commande GET_CLIENT détectée\n");
        
        if (getClient(client_socket) < 0) {
            printf("Erreur lors de récupération du client\n");
            char message[] = "ERREUR GET_CLIENT\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "GET_CARTE") == 0) {
        printf("Commande GET_CARTE détectée\n");
        
        if (getCarte(client_socket) < 0) {
            printf("Erreur lors de récupération de la carte\n");
            char message[] = "ERREUR GET_CARTE\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "GET_ID_ACTIVE_CLIENT") == 0) {
        printf("Commande GET_ID_ACTIVE_CLIENT détectée\n");
        
        if (getIdActiveClient(client_socket) < 0) {
            printf("Erreur lors de récupération des id des clients actifs\n");
            char message[] = "ERREUR GET_ID_ACTIVE_CLIENT\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "GET_ID_MAIN_CLIENT") == 0) {
        printf("Commande GET_ID_MAIN_CLIENT détectée\n");
        
        if (getIdCarteDansMain(client_socket) < 0) {
            printf("Erreur lors de la récupération des id de la main d'un client\n");
            char message[] = "ERREUR GET_ID_MAIN_CLIENT\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "RECUP_ACTION_CLIENT") == 0) {
        printf("Commande RECUP_ACTION_CLIENT détectée\n");
        
        if (recupererActionClient(client_socket) < 0) {
            printf("Erreur lors de la récupération des actions du client\n");
            char message[] = "ERREUR RECUP_ACTION_CLIENT\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }
    if (strcmp(line, "GET_ID_FREE_BOT") == 0) {
        printf("Commande GET_ID_FREE_BOT détectée\n");
        
        if (getIdFreeBot(client_socket) < 0) {
            printf("Erreur lors de récupération des id des bots libres\n");
            char message[] = "ERREUR GET_ID_FREE_BOT\n0\n";
            send(client_socket, message, strlen(message), 0);
        }
        return 1;
    }

    return 0;
}

// -------------------------
// Handler pour les messages par défaut (messages texte classiques)
// -------------------------
void handleDefaultMessage(char *line, int myId, int client_socket) {
    printf("Message reçu de %d: %s\n", myId, line);

    int destId;
    char *token = strtok(line, " ");
    if (token != NULL && sscanf(token, "%d", &destId) == 1) {
        char *msgStart = line + strlen(token) + 1;
        if (strlen(msgStart) > 0) {
            int destSocket = get_socket_by_id(destId);
            if (destSocket != -1) {
                char finalMsg[1100];
                snprintf(finalMsg, sizeof(finalMsg), "De %d: %s\n", myId, msgStart);
                send(destSocket, finalMsg, strlen(finalMsg), 0);
            } else {
                char err[] = "Destinataire introuvable.\n";
                send(client_socket, err, strlen(err), 0);
            }
        } else {
            char err[] = "Message vide.\n";
            send(client_socket, err, strlen(err), 0);
        }
    } else {
        char err[] = "Format invalide. Utilise: id message\n";
        send(client_socket, err, strlen(err), 0);
    }
}


// ========== THREAD COMMANDE SERVEUR ==========

void* command_listener() {
    char cmd[64];
    while (fgets(cmd, sizeof(cmd), stdin)) {
        cmd[strcspn(cmd, "\r\n")] = 0; // enlever \n
        
        if (strcmp(cmd, "ls") == 0) {
            affichageDesCommandesServeur();
        }
        else if (strcmp(cmd, "stop") == 0) {
            if (checkConnection(conn) == 1) {fermerBDD(conn);}
            stopServeur();
        }
        else if (strcmp(cmd, "show thread") == 0) {
            affichageDesThreads();
        }
        else if (strcmp(cmd, "show Blockchain") == 0) {
            afficheBlockchain(bc);
        }
        else if (strcmp(cmd, "creer Bloc") == 0) {
            char data[256];
            printf("Entrez les données du bloc : ");
            if (fgets(data, sizeof(data), stdin)) {
                data[strcspn(data, "\r\n")] = 0; // retirer \n
                Block* newBlock = creerBloc(bc, data);
                insererBlocDansBlockchain(bc, newBlock);
            } else {
                printf("Erreur lors de la saisie des données du bloc.\n");
            }
        }
        else if (strcmp(cmd, "verify Blockchain") == 0) {
            verificationBlockchain(bc);
        }
        else if (strcmp(cmd, "connect BDD") == 0) {
            char info_bdd[256];
            printf("Entrez les infos de la BDD : ");
            if (fgets(info_bdd, sizeof(info_bdd), stdin)) {
                info_bdd[strcspn(info_bdd, "\r\n")] = 0; // retirer \n
                conn = connexionBDD(info_bdd);
                libereBlockchain(bc);
                bc = creerBlockchain();
                if(checkConnection(conn) == 1){ // Si bien connecté à la BDD
                    verificationBlockchainVide();
                    verificationBlockchain(bc);
                    verificationImagesOriginalesManquantes();
                }
            }
        }
        else if (strcmp(cmd, "deconnect BDD") == 0) {
            fermerBDD(conn);
        }
        else if (strcmp(cmd, "check connexion BDD") == 0) {
            if (checkConnection(conn) == 1) {
                printf("Connecté à la base : %s\n", PQdb(conn));
            } else {
                printf("Connexion invalide : %s", PQerrorMessage(conn));
            }
        }
        else if (strcmp(cmd, "vide BDD") == 0) {
            viderBDD(conn);
        }
        else if (strcmp(cmd, "ajout image manquante") == 0) {
            verificationImagesOriginalesManquantes();
        }
        else if (strcmp(cmd, "ajout carte manquante") == 0) {
            verificationCartesOriginalesManquantes();
        }
        else if (strcmp(cmd, "inscription bot") == 0) {
            char idBot[256];
            printf("Id du nouveau bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            
            char nom[256];
            printf("Nom du bot : ");
            fgets(nom, sizeof(nom), stdin);
            nom[strcspn(nom, "\r\n")] = 0; // retirer \n

            char identifiant[256];
            printf("Identifiant du bot : ");
            fgets(identifiant, sizeof(identifiant), stdin);
            identifiant[strcspn(identifiant, "\r\n")] = 0; // retirer \n
            
            char mdp[256];
            printf("Mot de passe du bot : ");
            fgets(mdp, sizeof(mdp), stdin);
            mdp[strcspn(mdp, "\r\n")] = 0; // retirer \n

            char requete[1024];
            snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_joueur = %s OR id_user = '%s';", idBot, identifiant);
            PGresult *result = requeteBDDReturnPGresult(conn, requete);

            if(PQntuples(result) == 0){ // C'est id est libre est les identifiants ne sont pas utilisés
                inscriptionBot(idBot, nom, identifiant, mdp);
                printf("Inscription du bot %s\n", idBot);
            }else{
                printf("L'id ou l'identifiants sont déjà utilisés\n");
            }
        }
        else if (strcmp(cmd, "connexion bot") == 0) {
            char identifiant[256];
            printf("Identifiant du bot : ");
            fgets(identifiant, sizeof(identifiant), stdin);
            identifiant[strcspn(identifiant, "\r\n")] = 0; // retirer \n
            
            char mdp[256];
            printf("Mot de passe du bot : ");
            fgets(mdp, sizeof(mdp), stdin);
            mdp[strcspn(mdp, "\r\n")] = 0; // retirer \n

            char requete[1024];
            snprintf(requete, sizeof(requete), "SELECT id_joueur FROM Joueur WHERE id_user = '%s' AND mot_de_passe = '%s' AND est_bot = 't';", identifiant, mdp);
            PGresult *result = requeteBDDReturnPGresult(conn, requete);

            if(PQntuples(result) == 1){ // Si un bot est trouvé dans la BDD
                connexionBot(atoi(PQgetvalue(result, 0, 0)));
            }else{
                printf("Aucun compte bot trouvé dans la BDD avec ces identifiants\n");
            }

            printf("Liste bots connectés : ");
            for(int kk = 0; kk<nbBots; kk++){
                printf("%d, ", bots[kk].idBot);
            }
            printf("\n");
        }
        else if (strcmp(cmd, "creer carte bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char titreCarte[256];
            printf("Titre de la carte : ");
            fgets(titreCarte, sizeof(titreCarte), stdin);
            titreCarte[strcspn(titreCarte, "\r\n")] = 0; // retirer \n
            char pv[256];
            printf("pv de la carte : ");
            fgets(pv, sizeof(pv), stdin);
            pv[strcspn(pv, "\r\n")] = 0; // retirer \n
            char atq[256];
            printf("atq de la carte : ");
            fgets(atq, sizeof(atq), stdin);
            atq[strcspn(atq, "\r\n")] = 0; // retirer \n
            char idImage[256];
            printf("Id de l'image de la carte (1-50) : ");
            fgets(idImage, sizeof(idImage), stdin);
            idImage[strcspn(idImage, "\r\n")] = 0; // retirer \n
            char rarete[256];
            printf("Rarete de la carte (COMMUNE/RARE/EPIQUE/MYTHIQUE/CREATEUR/LEGENDAIRE) : ");
            fgets(rarete, sizeof(rarete), stdin);
            rarete[strcspn(rarete, "\r\n")] = 0; // retirer \n
            char description[256];
            printf("Description de la carte : ");
            fgets(description, sizeof(description), stdin);
            description[strcspn(description, "\r\n")] = 0; // retirer \n

            creerCarteBot(idBot, titreCarte, pv, atq, idImage, rarete, description);
        }
        else if (strcmp(cmd, "debloquer carte bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char idCarte[256];
            printf("Id de la carte (1-50) : ");
            fgets(idCarte, sizeof(idCarte), stdin);
            idCarte[strcspn(idCarte, "\r\n")] = 0; // retirer \n

            debloquerCarteBot(idBot, idCarte);
        }
        else if (strcmp(cmd, "ajouter main bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char idCarte[256];
            printf("Id de la carte : ");
            fgets(idCarte, sizeof(idCarte), stdin);
            idCarte[strcspn(idCarte, "\r\n")] = 0; // retirer \n

            ajouterMainBot(idBot, idCarte);
            printf("Carte %s ajoutée dans la main de %s \n", idCarte, idBot);
        }
        else if (strcmp(cmd, "retirer main bot") == 0) {
            char idBot[256];
            printf("Id du bot : ");
            fgets(idBot, sizeof(idBot), stdin);
            idBot[strcspn(idBot, "\r\n")] = 0; // retirer \n
            char idCarte[256];
            printf("Id de la carte : ");
            fgets(idCarte, sizeof(idCarte), stdin);
            idCarte[strcspn(idCarte, "\r\n")] = 0; // retirer \n

            retirerMainBot(idBot, idCarte);
            printf("Carte %s retirée de la main de %s \n", idCarte, idBot);
        }
        else if (strcmp(cmd, "deconnexion bot") == 0) {
            char id[256];
            printf("Id du bot : ");
            if (fgets(id, sizeof(id), stdin)) {
                id[strcspn(id, "\r\n")] = 0; // retirer \n
            }

            deconnexionBot(atoi(id));

            for(int kk = 0; kk< nbBots; kk++){
                printf("%d, ", bots[kk].idBot);
            }
            printf("\n");
        }
        else {
            printf("Commande inconnue: %s\n", cmd);
        }
    }
    return NULL;
}

// ========== Affichage des Threads ==========
void affichageDesThreads() {
    printf("\n===== THREADS ACTIFS =====\n");
    printf("Thread principal (main) : %lu\n", (unsigned long)pthread_self());
    //printf("Thread commande         : %lu\n", (unsigned long)command_thread);

    pthread_mutex_lock(&lock);
    for (int i = 0; i < nbClients; i++) {
        printf("Thread client %d (socket %d) : %lu\n",
               clients[i].idClient,
               clients[i].socketClient,
               (unsigned long)clients[i].threadId);
    }
    pthread_mutex_unlock(&lock);
    printf("==========================\n\n");
}