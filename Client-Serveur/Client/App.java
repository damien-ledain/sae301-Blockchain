import java.io.*;
//import java.net.*;

public class App {
    public static void main(String[] args) {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String message = "";
        String arg_temp = "?";

        Commande cmd = new Commande();

        Client client = new Client();

        client.seConnecter(false);

        while(message != null && !message.equalsIgnoreCase("quit")) {
            try {
                message = console.readLine();

            if (message.equalsIgnoreCase("image")) {
                System.out.print("Id de l'image à envoyée : ");
                arg_temp = console.readLine();
                cmd.commande = "IMAGE";
                cmd.arguments[0] = arg_temp;
                System.out.print("Nom de l'image à envoyée (avec extension) : ");
                arg_temp = console.readLine();
                cmd.arguments[1] = "./images_a_envoyer/" + arg_temp;
                client.traiterCommande(cmd);
                continue;
            }

            if (message.equalsIgnoreCase("recup image")) {
                System.out.print("Id de l'image à récupérée : ");
                arg_temp = console.readLine();
                cmd.commande = "RECUP IMAGE";
                cmd.arguments[0] = arg_temp;
                cmd.arguments[1] = "images_recues";
                client.traiterCommande(cmd);
                continue;
            }

            if (message.equalsIgnoreCase("get id")) {
                System.out.println("Votre ID : " + client.Id);
                System.out.print("> ");
                continue;
            }

            if (message.equalsIgnoreCase("creer carte")) {
                cmd.commande = "CREER_CARTE";
                System.out.print("Id de la carte : ");
                arg_temp = console.readLine();
                cmd.arguments[0] = arg_temp;
                cmd.arguments[1] = "Titre";
                cmd.arguments[2] = "69";
                cmd.arguments[3] = "120";
                System.out.print("Id de l'image : ");
                arg_temp = console.readLine();
                cmd.arguments[4] = arg_temp;
                System.out.print("Nom de l'image de la carte (avec extension) : ");
                arg_temp = console.readLine();
                cmd.arguments[5] = "./images_a_envoyer/" + arg_temp;
                cmd.arguments[6] = Rarete.CREATEUR.toString();
                cmd.arguments[7] = "Description";
                client.traiterCommande(cmd);
                continue;
            }

            // Autre commande et message
            cmd.commande = message;
            client.traiterCommande(cmd);
            
            } catch (IOException e) {
                System.out.println("Erreur lecture console : " + e.getMessage());
                break;
            }
        }

        if(client.connected){
            System.out.println("Déconnexion par le programme principal");
            client.seDeconnecter();
        }
    }
}

