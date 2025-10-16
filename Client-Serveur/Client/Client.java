import java.io.*;
import java.net.*;

public class Client {

    public static void main(String[] args) {
        String host = "127.0.0.1";
        int port = 65432;

        try (Socket socket = new Socket(host, port)) {
            System.out.println("Connecté au serveur " + host + ":" + port);

            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            // Thread d'écoute du serveur
            Thread listenerThread = new Thread(() -> serveurListener(socket, in));
            listenerThread.setDaemon(true);
            listenerThread.start();

            // Thread d'envoi de messages
            Thread senderThread = new Thread(() -> envoyerMessages(socket, out, console));
            senderThread.start();

            // Le thread principal reste libre ici
            senderThread.join(); // Attend que l'utilisateur quitte

        } catch (IOException | InterruptedException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    // -------------------------
    // Écoute le serveur (affiche seulement les messages texte)
    // -------------------------
    private static void serveurListener(Socket socket, BufferedReader in) {
        try {
            String response;
            while ((response = in.readLine()) != null) {
                if (response.startsWith("RECUP IMAGE")) {
                    // Si jamais le serveur envoie l’image sans que le client ait demandé directement
                    System.out.println("[Serveur] Image en cours d’envoi automatique (non gérée ici)");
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
    // Envoie les messages au serveur
    // -------------------------
    private static void envoyerMessages(Socket socket, PrintWriter out, BufferedReader console) {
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
                    envoyerImage(socket, out, console);
                    continue;
                }

                if (message.equalsIgnoreCase("recup image")) {
                    recupererImage(socket, out, console);
                    continue;
                }

                out.println(message);
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la communication : " + e.getMessage());
        }
    }

    // -------------------------
    // Envoie une image au serveur
    // -------------------------
    private static void envoyerImage(Socket socket, PrintWriter out, BufferedReader console) {
        try {
            System.out.print("Entrez l'id de l'image : ");
            int idImage = Integer.parseInt(console.readLine().trim());

            System.out.print("Chemin de l’image (.png) : ");
            String path = "./images_a_envoyer/MarioPied.png";

            File file = new File(path);
            FileInputStream fis = new FileInputStream(file);
            OutputStream socketOut = socket.getOutputStream();

            out.println("IMAGE");
            out.println(idImage);
            out.println(file.getName());
            long fileSize = file.length();
            out.println(fileSize);
            out.flush();

            byte[] buffer = new byte[4096];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                socketOut.write(buffer, 0, read);
            }
            socketOut.flush();
            fis.close();

            System.out.println("Image envoyée (" + fileSize + " octets).");
        } catch (IOException e) {
            System.out.println("Erreur lors de l'envoi de l'image : " + e.getMessage());
        }
    }

    // -------------------------
    // Récupère une image du serveur (bloquant)
    // -------------------------
    private static void recupererImage(Socket socket, PrintWriter out, BufferedReader console) throws IOException {
        System.out.print("Entrez l'id de l'image : ");
        int idImage = Integer.parseInt(console.readLine().trim());

        // 1️⃣ Envoi commande au serveur
        out.println("RECUP IMAGE");
        out.println(idImage);
        out.flush();
        System.out.println("Demande de récupération envoyée (id = " + idImage + ")");

        DataInputStream dataIn = new DataInputStream(socket.getInputStream());

        // 2️⃣ Lire le message texte "RECUP IMAGE\n" octet par octet
        StringBuilder header = new StringBuilder();
        char c;
        while ((c = (char) dataIn.readByte()) != '\n') {
            header.append(c);
        }

        if (!header.toString().equals("RECUP IMAGE")) {
            throw new IOException("Réponse inattendue du serveur : " + header);
        }
        System.out.println("Le serveur est prêt à envoyer l'image !");

        // 3️⃣ Lire longueur du nom (4 octets big endian)
        int nameLen = dataIn.readInt();

        // 4️⃣ Lire nom du fichier
        byte[] nameBytes = new byte[nameLen];
        dataIn.readFully(nameBytes);
        String fileName = new String(nameBytes, "UTF-8");

        // 5️⃣ Lire taille du fichier (8 octets big endian)
        long fileSize = 0;
        for (int i = 0; i < 8; i++) {
            fileSize = (fileSize << 8) | (dataIn.readUnsignedByte());
        }

        // 6️⃣ Lire et écrire le fichier
        File outputFile = new File("./images_recues/" + fileName);
        outputFile.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            byte[] buffer = new byte[4096];
            long totalRead = 0;
            while (totalRead < fileSize) {
                int toRead = (int) Math.min(buffer.length, fileSize - totalRead);
                int read = dataIn.read(buffer, 0, toRead);
                if (read == -1) throw new IOException("Connexion perdue pendant le téléchargement !");
                fos.write(buffer, 0, read);
                totalRead += read;
            }
            System.out.println("✅ Image reçue et enregistrée : " + fileName + " (" + totalRead + " octets)");
        }
    }

}

