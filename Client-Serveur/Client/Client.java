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
                    System.out.println("Envoie de l'image");
                }
                finalOut.println(message);
            }
        } catch (IOException e) {
            System.out.println("Erreur lors de la lecture console.");
        }
    }
}

