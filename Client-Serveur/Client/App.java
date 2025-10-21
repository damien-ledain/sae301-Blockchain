import java.io.*;
import java.net.*;

public class App {
    public static void main(String[] args) {
        console = new BufferedReader(new InputStreamReader(System.in));
        String message = "";
    
        Commande cmd = new Commande();
        
        Client client = new Client();
        
        client.seConnecter(false);
        
        while(message != null || !message.equalsIgnoreCase("quit")){
            message = console.readLine();
            
            if (message.equalsIgnoreCase("image")) {
                cmd.commande = "IMAGE";
                cmd.arguments[0] = "1";
                cmd.arguments[1] = "./images_a_envoyer/MarioPied.png";
                client.traiterCommande(cmd);
                continue;
            }
            
            if (message.equalsIgnoreCase("recup image")) {
                cmd.commande = "RECUP IMAGE";
                cmd.arguments[0] = "1";
                cmd.arguments[1] = "./images_recues";
                client.traiterCommande(cmd);
                continue;
            }
            
            // Autre commande et message
            cmd.commande = message;
            client.traiterCommande(cmd);
        }
        
        if(client.connected == true){
            System.out.println("Déconnexion par le programme principal");
            client.seDeconnecter();
        }
    }
}
