import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 65432;

        Socket socket = null;
        PrintWriter out = null;
        BufferedReader in = null;

        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        } catch (IOException e) {
            System.out.println("Impossible de se connecter au serveur.");
            return; // quitte le programme si le serveur n'est pas lancé
        }

        final Socket finalSocket = socket;
        final BufferedReader finalIn = in;
        final PrintWriter finalOut = out;

        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Connecté au serveur " + host + ":" + port);

        // Thread qui écoute le serveur
        Thread readerThread = new Thread(new Runnable() {
            public void run() {
                try {
                    String response;
                    while ((response = finalIn.readLine()) != null) {
                        System.out.println("\n[Serveur] " + response);
                        System.out.print("> ");

                        if (response.contains("Connexion refusée")) {
                            try { finalSocket.close(); } catch (IOException ignored) {}
                            System.exit(0);
                        }
                    }
                    System.out.println("\nConnexion au serveur perdue.");
                    System.exit(0);
                } catch (IOException e) {
                    System.out.println("\nConnexion au serveur perdue.");
                    System.exit(0);
                }
            }
        });
        readerThread.setDaemon(true);
        readerThread.start();

        // Boucle principale pour taper et envoyer
        String message;
        try {
            while (true) {
                System.out.print("> ");
                message = console.readLine();
                if (message == null || message.equalsIgnoreCase("quit")) {
                    System.out.println("Fermeture du client...");
                    try { finalSocket.close(); } catch (IOException ignored) {}
                    break;
                }

                if (message.equalsIgnoreCase("image")) {
                    // Demander l'id de l'image
                    System.out.print("Entrez l'id de l'image : ");
                    String idLine = console.readLine();
                    int idImage = Integer.parseInt(idLine.trim());
                    // Demander le chemin du fichier
                    System.out.print("Chemin de l’image (.png) : ./images_a_envoyer/MarioPied.png\n");
                    String path = "./images_a_envoyer/MarioPied.png";

                    try {
                        File file = new File(path);
                        FileInputStream fis = new FileInputStream(file);
                        OutputStream socketOut = finalSocket.getOutputStream();
                        
                        finalOut.println("IMAGE");
                        System.out.println("IMAGE");
                        finalOut.flush(); // obligatoire !
                        finalOut.println(idImage);
                        System.out.println(idImage);
                        finalOut.flush(); // obligatoire !
                        finalOut.println(file.getName());
                        System.out.println(file.getName());
                        finalOut.flush(); // obligatoire !
                        long fileSize = file.length();
                        finalOut.println(fileSize);
                        System.out.println(fileSize);
                        finalOut.flush(); // obligatoire !
                        
                        // Envoi du contenu en binaire
                        byte[] buffer = new byte[4096];
                        int read;
                        while ((read = fis.read(buffer)) != -1) {
                            socketOut.write(buffer, 0, read);
                        }
                        socketOut.flush();
                        fis.close();

                        System.out.println("Image envoyée (" + fileSize + " bytes).");
                    } catch (IOException e) {
                        System.out.println("Erreur lors de l'envoi de l'image : " + e.getMessage());
                    }
                    continue; // ne pas envoyer le mot "image" en tant que texte
                }
                
                if (message.equalsIgnoreCase("recup image")) {
                    // Demander l'id de l'image
                    System.out.print("Entrez l'id de l'image : ");
                    
                    
                    String idLine = console.readLine();
                    int idImage = Integer.parseInt(idLine.trim());
                    
                    // Envoie 
                    finalOut.println("RECUP IMAGE");
                    finalOut.println(idImage);
                    finalOut.flush(); // obligatoire !
                    
                    System.out.println("Demande recevoir image envoyé avec l'id : " + idImage);
                    
                    continue;
                }

                finalOut.println(message);
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la lecture console.");
        }
    }
}

