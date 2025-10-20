import java.io.*;
import java.net.*;

public class Client {

    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 65432;

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connecté au serveur " + host + ":" + port);

            InputStream socketIn = socket.getInputStream();
            OutputStream socketOut = socket.getOutputStream();
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            // Thread d'écoute du serveur
            Thread listenerThread = new Thread(() -> serveurListener(socket, socketIn));
            listenerThread.setDaemon(true);
            listenerThread.start();

            // Thread d'envoi de messages
            Thread senderThread = new Thread(() -> envoyerMessages(socket, socketOut, console));
            senderThread.start();

            senderThread.join(); // Attend que l'utilisateur quitte

        } catch (IOException | InterruptedException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // -------------------------
    // Thread d'écoute
    // -------------------------
    private static void serveurListener(Socket socket, InputStream socketIn) {
        try {
            while (true) {
                // On lit une ligne simple du serveur
                String response = readLine(socketIn);
                if (response == null) break;

                if (response.equalsIgnoreCase("RECUP IMAGE")) {
                    recevoirImage(socketIn);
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
    private static void envoyerMessages(Socket socket, OutputStream out, BufferedReader console) {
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
                    envoyerImage(socket, console);
                    continue;
                }

                if (message.equalsIgnoreCase("recup image")) {
                    envoyerDemandeRecupererImage(out, console);
                    continue;
                }

                // Ici tu peux envoyer d'autres commandes texte
                out.write((message + "\n").getBytes("UTF-8"));
                out.flush();
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la communication : " + e.getMessage());
        }
    }
    
    // -------------------------
    // Envoie une image au serveur
    // -------------------------
    private static void envoyerImage(Socket socket, BufferedReader console) {
        try {
            OutputStream socketOut = socket.getOutputStream();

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
    private static void envoyerDemandeRecupererImage(OutputStream out, BufferedReader console) throws IOException {
        System.out.print("Entrez l'id de l'image : ");
        int idImage = Integer.parseInt(console.readLine().trim());

        String request = "RECUP IMAGE\n" + idImage + "\n";
        out.write(request.getBytes("UTF-8"));
        out.flush();
        System.out.println("Demande de récupération envoyée (id = " + idImage + ")");
    }

    // Lecture d'une ligne depuis InputStream
    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            baos.write(b);
        }
        if (baos.size() == 0 && b == -1) return null;
        return baos.toString("UTF-8");
    }

    // -------------------------
    // Réception de l'image
    // -------------------------
    private static void recevoirImage(InputStream socketIn) {
        try {
            int idRecu = Integer.parseInt(readLine(socketIn));
            String fileName = readLine(socketIn);
            long fileSize = Long.parseLong(readLine(socketIn));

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

