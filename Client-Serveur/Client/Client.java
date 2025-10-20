import java.io.*;
import java.net.*;

public class Client {
    
    public String host = "127.0.0.1";
    public int port = 65432;
    
    // Communication socket
    Socket socket;
    InputStream socketIn;
    OutputStream socketOut;
    BufferedReader console;
    
    // Thread
    Thread listenerThread;
    Thread senderThread;
    
    public void seConnecter(boolean bloquant) {
        try {
            socket = new Socket(host, port);
            System.out.println("Connecté au serveur " + host + ":" + port);
            
            creerThread();
            
            if (bloquant) {
                senderThread.join(); // attend la fin
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
    
    public void creerThread(){
        try{
          socketIn = socket.getInputStream();
          socketOut = socket.getOutputStream();
          console = new BufferedReader(new InputStreamReader(System.in));

          listenerThread = new Thread(() -> serveurListener());
          listenerThread.setDaemon(true);
          listenerThread.start();

          senderThread = new Thread(() -> envoyerMessages());
          senderThread.start();
        } catch (IOException  e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // -------------------------
    // Thread d'écoute
    // -------------------------
    private void serveurListener() {
        try {
            while (true) {
                // On lit une ligne simple du serveur
                String response = readLine();
                if (response == null) break;

                if (response.equalsIgnoreCase("RECUP IMAGE")) {
                    recevoirImage();
                    System.out.print("> ");
                    continue;
                }

                System.out.println("\n[Serveur] " + response);
                System.out.print("> ");

                if (response.contains("Connexion refusée")) {
                    socket.close();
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

    // -------------------------
    // Thread d'envoi
    // -------------------------
    private void envoyerMessages() {
        try {
            while (true) {
                System.out.print("> ");
                String message = console.readLine();

                if (message == null || message.equalsIgnoreCase("quit")) {
                    System.out.println("Fermeture du client...");
                    socket.close();
                    break;
                }
                
                if (message.equalsIgnoreCase("image")) {
                    // on passe socket et console, on récupère OutputStream à l'intérieur
                    envoyerImage();
                    continue;
                }

                if (message.equalsIgnoreCase("recup image")) {
                    envoyerDemandeRecupererImage();
                    continue;
                }

                // Ici tu peux envoyer d'autres commandes texte
                socketOut.write((message + "\n").getBytes("UTF-8"));
                socketOut.flush();
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la communication : " + e.getMessage());
        }
    }
    
    // -------------------------
    // Envoie une image au serveur
    // -------------------------
    private void envoyerImage() {
        try {
            System.out.print("Entrez l'id de l'image : ");
            int idImage = Integer.parseInt(console.readLine().trim());

            System.out.print("Chemin de l’image (.png) : ");
            String path = console.readLine().trim();  // tu peux demander à l'utilisateur

            File file = new File(path);
            if (!file.exists()) {
                System.out.println("Fichier non trouvé : " + path);
                return;
            }

            FileInputStream fis = new FileInputStream(file);

            // Envoi des entêtes
            String header = "IMAGE\n" + idImage + "\n" + file.getName() + "\n" + file.length() + "\n";
            socketOut.write(header.getBytes("UTF-8"));
            socketOut.flush();

            // Envoi du contenu binaire
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                socketOut.write(buffer, 0, read);
            }
            socketOut.flush();
            fis.close();

            System.out.println("Image envoyée (" + file.length() + " octets).");

        } catch (IOException e) {
            System.out.println("Erreur lors de l'envoi de l'image : " + e.getMessage());
        }
    }

    // -------------------------
    // Envoie la commande de récupération
    // -------------------------
    private void envoyerDemandeRecupererImage() throws IOException {
        System.out.print("Entrez l'id de l'image : ");
        int idImage = Integer.parseInt(console.readLine().trim());

        String request = "RECUP IMAGE\n" + idImage + "\n";
        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande de récupération envoyée (id = " + idImage + ")");
    }

    // Lecture d'une ligne depuis InputStream
    private String readLine() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;
        while ((b = socketIn.read()) != -1) {
            if (b == '\n') break;
            baos.write(b);
        }
        if (baos.size() == 0 && b == -1) return null;
        return baos.toString("UTF-8");
    }

    // -------------------------
    // Réception de l'image
    // -------------------------
    private void recevoirImage() {
        try {
            int idRecu = Integer.parseInt(readLine());
            String fileName = readLine();
            long fileSize = Long.parseLong(readLine());

            System.out.println("Réception de l'image " + fileName + " (" + fileSize + " octets)");

            File dir = new File("./images_recues");
            if (!dir.exists()) dir.mkdirs();
            File outFile = new File(dir, fileName);
            FileOutputStream fos = new FileOutputStream(outFile);

            byte[] buffer = new byte[8192];
            long totalRead = 0;

            while (totalRead < fileSize) {
                int bytesToRead = (int)Math.min(buffer.length, fileSize - totalRead);
                int bytesRead = socketIn.read(buffer, 0, bytesToRead);
                if (bytesRead == -1) break;
                fos.write(buffer, 0, bytesRead);
                totalRead += bytesRead;
            }

            fos.close();

            if (totalRead == fileSize)
                System.out.println("Image sauvegardée avec succès (" + totalRead + " octets)");
            else
                System.out.println("Image incomplète (" + totalRead + " / " + fileSize + " octets)");

        } catch (IOException e) {
            System.out.println("Erreur lors de la réception de l'image : " + e.getMessage());
        }
    }
}

