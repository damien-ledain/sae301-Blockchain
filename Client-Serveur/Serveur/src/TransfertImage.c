#include "../include/TransfertImage.h"

// Détecter Image + envoie
int traiter_Image(int client_socket) {
    char line[1024];
    
    // Lire l'identifiant de l'image
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    int idImage = atoi(line);

    // Lire le nom du fichier
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    char fileName[256];
    strncpy(fileName, line, sizeof(fileName));

    // Lire la taille du fichier
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    long fileSize = atol(line);
    
    ////printf("ID de l'image : %d\n", idImage);
    ////printf("Nom fichier : %s\n", fileName);
    ////printf("Taille fichier : %ld\n", fileSize);

    // Allouer mémoire pour le binaire
    unsigned char *fileData = malloc(fileSize);
    if (!fileData) {
        ////printf("Erreur allocation mémoire\n");
        return -1;
    }

    // Lire tous les octets du fichier
    long totalRead = 0;
    while (totalRead < fileSize) {
        int r = read(client_socket, fileData + totalRead, fileSize - totalRead);
        if (r <= 0) {
            //printf("Erreur lecture fichier\n");
            free(fileData);
            return -1;
        }
        totalRead += r;
    }

    //printf("ID : %d Image reçue: %s (%ld octets)\n", idImage, fileName, fileSize);

    // Ici tu peux faire l'INSERT BYTEA avec fileName et fileData
    if(insererImageBDD(conn, idImage, fileName, fileSize, fileData) < 0){
        char err[] = "Erreur insertion image\n";
        send(client_socket, err, strlen(err), 0);
    }
    else{
        char message[] = "Image insérée avec succès !\n";
        send(client_socket, message, strlen(message), 0);
    }

    free(fileData);
    return 0;
}

// Récupérer image de BDD + envoyer au client
int recuperer_envoie_Image(int client_socket, int imageId) {
    char *nom = NULL;
    long taille = 0;
    unsigned char *data = NULL;

    if (recuperer_image(conn, imageId, &nom, &taille, &data) == 0) {
        //printf("ID : %d \nImage récupérée : %s (%ld octets)\n", imageId, nom, taille);

        // Créer un buffer pour envoyer entêtes + saut de ligne
        char header[512];
        int header_len;
        // Si image est Originale ou Personnalisee
        if(imageId <= 50){ // Image Originale
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE ORIGINALE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        else{ // Image Personnalisee
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE PERSONNALISEE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        

        // Envoi du header en une seule fois
        if (send(client_socket, header, header_len, 0) != header_len) {
            //printf("Erreur en envoyant le header\n");
            free(data);
            return -1;
        }

        // Envoi du binaire
        long total_sent = 0;
        while (total_sent < taille) {
            int chunk = (taille - total_sent) > 4096 ? 4096 : (taille - total_sent);
            int sent = send(client_socket, data + total_sent, chunk, 0);
            if (sent <= 0) {
                //printf("Erreur lors de l'envoi du binaire\n");
                free(data);
                return -1;
            }
            total_sent += sent;
        }

        //printf("Image envoyée avec succès (%ld octets)\n", total_sent);
        free(data);
        return 0;
    } else {
        const char *msg = "Image non récupérée...\n";
        send(client_socket, msg, strlen(msg), 0);
        return -1;
    }
}