// TransfertImage.c
#include "../include/TransfertImage.h"

/*
 * Function: traiter_Image
 * -----------------------
 * Receives an image file (metadata + binary data) from the client
 * and inserts it into the database.
 *
 * Protocol:
 * 1. Read Image ID.
 * 2. Read Filename.
 * 3. Read File Size.
 * 4. Read Binary Data (Loop until all bytes are received).
 *
 * client_socket: The socket of the client sending the image.
 *
 * returns: 0 on success, -1 on error (allocation, read, or DB error).
 */
int traiter_Image(int client_socket) {
    char line[1024];
    
    // 1. Read Image ID
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    int idImage = atoi(line);

    // 2. Read Filename
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    char fileName[256];
    strncpy(fileName, line, sizeof(fileName));

    // 3. Read File Size
    if (!read_line(client_socket, line, sizeof(line))) return -1;
    long fileSize = atol(line);
    
    ////printf("ID de l'image : %d\n", idImage);
    ////printf("Nom fichier : %s\n", fileName);
    ////printf("Taille fichier : %ld\n", fileSize);

    // 4. Allocate memory for binary data
    unsigned char *fileData = malloc(fileSize);
    if (!fileData) {
        ////printf("Erreur allocation mémoire\n");
        return -1;
    }

    // 5. Read all bytes from the socket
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

    // 6. Insert into Database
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

/*
 * Function: recuperer_envoie_Image
 * --------------------------------
 * Retrieves an image from the database and sends it to the client.
 *
 * Protocol:
 * 1. Fetch data from DB.
 * 2. Construct Header (Original vs Custom logic).
 * 3. Send Header.
 * 4. Send Binary Data in chunks.
 *
 * client_socket: The socket of the requesting client.
 * imageId: The ID of the image to retrieve.
 *
 * returns: 0 on success, -1 on error.
 */
int recuperer_envoie_Image(int client_socket, int imageId) {
    char *nom = NULL;
    long taille = 0;
    unsigned char *data = NULL;

    // 1. Retrieve from DB
    if (recuperer_image(conn, imageId, &nom, &taille, &data) == 0) {
        //printf("ID : %d \nImage récupérée : %s (%ld octets)\n", imageId, nom, taille);

        // 2. Create Header
        char header[512];
        int header_len;
        
        // Distinguish between Original (<=50) and Custom (>50) images
        if(imageId <= 50){ // Original Image
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE ORIGINALE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        else{ // Custom Image
            header_len = snprintf(header, sizeof(header), 
                                    "RECUP IMAGE PERSONNALISEE\n%d\n%s\n%ld\n", imageId, nom, taille);
        }
        

        // 3. Send Header
        if (send(client_socket, header, header_len, 0) != header_len) {
            //printf("Erreur en envoyant le header\n");
            free(data);
            if(nom) free(nom);
            return -1;
        }

        // 4. Send Binary Data
        long total_sent = 0;
        while (total_sent < taille) {
            int chunk = (taille - total_sent) > 4096 ? 4096 : (taille - total_sent);
            int sent = send(client_socket, data + total_sent, chunk, 0);
            if (sent <= 0) {
                //printf("Erreur lors de l'envoi du binaire\n");
                free(data);
                if(nom) free(nom);
                return -1;
            }
            total_sent += sent;
        }

        //printf("Image envoyée avec succès (%ld octets)\n", total_sent);
        
        // Clean up
        free(data);
        if(nom) free(nom);

        return 0;
    } else {
        const char *msg = "Image non récupérée...\n";
        send(client_socket, msg, strlen(msg), 0);
        return -1;
    }
}