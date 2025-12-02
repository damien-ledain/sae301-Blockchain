import java.io.*;
import java.util.ArrayList;
//import java.net.*;
// Compilation :
// javac App.java Serveur.java Commande.java Rarete.java Block.java BlockCombat.java BlockCreationCarte.java BlockDebloquageCarte.java BlockEchange.java BlockSuppressionCarte.java RetourServeur.java DemandeEchange.java Client.java Carte.java

public class App {
    public void salut(){
        System.out.println("Salut de App !");
    }
    public static void main(String[] args) {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String message = "";

        RetourServeur retourServeur = new RetourServeur();
        ArrayList<DemandeEchange> listDemandeEchange = new ArrayList<DemandeEchange>();

        Serveur client = new Serveur(retourServeur, listDemandeEchange);

        int rentrerInfoServeur = 0;
        while(client.connectedToServeur == false){
            if(rentrerInfoServeur == 1){
                try {
                    System.out.print("Adresse IP du serveur : ");
                    client.host = console.readLine();
                    System.out.print("Port du serveur : ");
                    client.port = Integer.parseInt(console.readLine());
                } catch (IOException e) {
                    System.out.println("Erreur lecture console : " + e.getMessage());
                }
            }
            
            client.seConnecter(client.host, client.port, false);
        }

        while(message != null && !message.equalsIgnoreCase("quit")) {
            try {
                message = console.readLine();

            if (message.equalsIgnoreCase("connect serveur")) {
                try {
                    System.out.print("Adresse IP du serveur : ");
                    client.host = console.readLine();
                    System.out.print("Port du serveur : ");
                    client.port = Integer.parseInt(console.readLine());
                } catch (IOException e) {
                    System.out.println("Erreur lecture console : " + e.getMessage());
                }
                client.seConnecter(client.host, client.port, false);
                continue;
            }
            if (message.equalsIgnoreCase("deconnect serveur")) {
                client.seDeconnecter();
                continue;
            }

            if (message.equalsIgnoreCase("image")) {
                System.out.print("Id de l'image à envoyée : ");
                String idImage = console.readLine();
                System.out.print("Nom de l'image à envoyée (avec extension) : ");
                String nomImage = console.readLine();

                client.envoyerImage(idImage, "./images_a_envoyer/" + nomImage);
                continue;
            }

            if (message.equalsIgnoreCase("recup image")) {
                String cheminImageOriginale = "images_recues/Originale";
                String cheminImagePersonnalisee = "images_recues/Personnalisee";
                client.recupererImages(cheminImageOriginale, cheminImagePersonnalisee);
                continue;
            }

            if (message.equalsIgnoreCase("get info")) {
                System.out.println("Vos infos : ");
                System.out.println("ID : " + client.Id);
                System.out.println("Nom : " + client.nom);
                System.out.println("Identifiant : " + client.identifiant);
                System.out.println("Mot De Passe : " + client.mdp);
                System.out.println("Bot : " + client.estBot);
                System.out.println("Carte préférée : " + client.cartePref);
                System.out.println("Image profil : " + client.imageProfil);
                System.out.println("Est connecté : " + client.connectedToAccount);
                System.out.print("> ");
                continue;
            }

            if (message.equalsIgnoreCase("message serveur")) {
                System.out.println("Dernier Message du Serveur : ");
                System.out.println("TypeMessage : " + retourServeur.typeMessage);
                System.out.println("Message : " + retourServeur.message);
                System.out.print("> ");
                continue;
            }

            if (message.equalsIgnoreCase("creer carte")) {
                System.out.print("Id de la carte : ");
                String idCarte = console.readLine();
                String titre = "Titre";
                String pv = "69";
                String atq = "120";
                System.out.print("Id de l'image : ");
                String idImage = console.readLine();
                System.out.print("Nom de l'image de la carte (avec extension) : ");
                String nomImage = console.readLine();
                String cheminImage = "./images_a_envoyer/" + nomImage;
                String rarete = Rarete.CREATEUR.toString();
                String description = "Description";

                client.creerCarte(idCarte, titre, pv, atq, idImage, cheminImage, rarete, description);
                continue;
            }
            if (message.equalsIgnoreCase("combattre")) {
                System.out.print("Id client a attaquer : ");
                String idClient2 = console.readLine();

                client.combattreCarte(idClient2);
                continue;
            }
            if (message.equalsIgnoreCase("debloquer")) {
                System.out.print("Id Carte : ");
                String idCarte = console.readLine();

                client.debloquerCarte(idCarte);
                continue;
            }
            if (message.equalsIgnoreCase("echanger")) {
                System.out.print("Id Carte donné : ");
                String idCarte1 = console.readLine();
                System.out.print("Id client distant : ");
                String idClient2 = console.readLine();
                System.out.print("Id Carte à recevoir : ");
                String idCarte2 = console.readLine();

                client.echangerCarte(idCarte1, idClient2, idCarte2);
                continue;
            }
            if (message.equalsIgnoreCase("supprimer")) {
                System.out.print("Id Carte supprimée : ");
                String idCarte = console.readLine();

                client.supprimerCarte(idCarte);
                continue;
            }

            if (message.equalsIgnoreCase("ajouter main")) {
                System.out.print("Id carte : ");
                String idCarte = console.readLine();

                client.ajouterMain(idCarte);
                continue;
            }
            if (message.equalsIgnoreCase("retirer main")) {
                System.out.print("Id carte : ");
                String idCarte = console.readLine();

                client.retirerMain(idCarte);
                continue;
            }

            if (message.equalsIgnoreCase("inscription")) {
                System.out.print("Nom : ");
                String nomClient = console.readLine();
                System.out.print("Identifiant unique : ");
                String idClient = console.readLine();
                System.out.print("Mot de passe : ");
                String mdpClient = console.readLine();
                System.out.print("Est Bot : ");
                String estBot = console.readLine();
                
                client.inscriptionClient(nomClient, idClient, mdpClient, estBot);
                continue;
            }

            if (message.equalsIgnoreCase("nom")) {
                System.out.print("Nouveau Nom : ");
                String nom = console.readLine();
                
                client.modifierNom(nom);
                continue;
            }
            if (message.equalsIgnoreCase("carte pref")) {
                System.out.print("ID Carte : ");
                String idCarte = console.readLine();
                
                client.modifierCartePref(idCarte);
                continue;
            }
            if (message.equalsIgnoreCase("image profil")) {
                System.out.print("ID Image : ");
                String idImage = console.readLine();
                
                client.modifierImageProfil(idImage);
                continue;
            }
            if (message.equalsIgnoreCase("connexion")) {
                System.out.print("Identifiant unique : ");
                String idClient = console.readLine();
                System.out.print("Mot de passe : ");
                String mdpClient = console.readLine();
                
                client.connexionClient(idClient, mdpClient);
                continue;
            }
            if (message.equalsIgnoreCase("deconnexion")) {
                client.deconnexionClient();
                continue;
            }

            if (message.equalsIgnoreCase("freeid carte")) {
                int freeIdCarte = client.getFreeIdCarte();
                System.out.println(freeIdCarte);
                continue;
            }
            if (message.equalsIgnoreCase("get client")) {
                System.out.print("Id Client : ");
                String idClient = console.readLine();
                Client clientRet = client.getClient(idClient);
                System.out.println("idJoueur = " + clientRet.idJoueur);
                System.out.println("nom = " + clientRet.nom);
                System.out.println("estBot = " + clientRet.estBot);
                System.out.println("idCartePref = " + clientRet.idCartePref);
                System.out.println("idImageProfil = " + clientRet.idImageProfil); 
                continue;
            }
            if (message.equalsIgnoreCase("get carte")) {
                System.out.print("Id Carte : ");
                String idCarte = console.readLine();
                Carte carteRet = client.getCarte(idCarte);
                System.out.println("idCarte = " + carteRet.idCarte);
                System.out.println("titre = " + carteRet.titre);
                System.out.println("atq = " + carteRet.atq);
                System.out.println("description = " + carteRet.description);
                System.out.println("pv = " + carteRet.pv);
                System.out.println("rarete = " + carteRet.rarete);
                System.out.println("idImage = " + carteRet.idImage);
                System.out.print("> ");
                continue;
            }
            if (message.equalsIgnoreCase("get active client")) {
                ArrayList<Client> listActiveClient = client.getActiveClient();
                for(int i = 0; i<listActiveClient.size(); i++){
                    System.out.println("ID " + i + " : " + listActiveClient.get(i).idJoueur);
                }
                System.out.print("> ");
                continue;
            }
            if (message.equalsIgnoreCase("recup main")) {
                System.out.print("Id Client : ");
                String idClient = console.readLine();
                ArrayList<Carte> mainClient = client.recupererMain(idClient);
                for(int i = 0; i<mainClient.size(); i++){
                    System.out.println("ID " + i + " : " + mainClient.get(i).idCarte);
                }
                continue;
            }
            if (message.equalsIgnoreCase("recup action")) {
                System.out.print("Id Client : ");
                String idClient = console.readLine();
                ArrayList<Block> historiqueActionClient = client.recupererActionClient(idClient);
                for(int i = 0; i<historiqueActionClient.size(); i++){
                    System.out.println("Action " + i + " : " + historiqueActionClient.get(i).getClass());
                }
                System.out.print("> ");
                continue;
            }
            if (message.equalsIgnoreCase("recup collection")) {
                System.out.print("Id Client : ");
                String idClient = console.readLine();
                ArrayList<Integer> collectionClient = client.recupererCollectionClient(idClient);
                System.out.print("{");
                for (Integer x : collectionClient) {
                    System.out.print(x + " ");
                }
                System.out.println("}");
                System.out.print("> ");
                continue;
            }

            if (message.equalsIgnoreCase("check demande echange")) {
                for(int i = 0; i < listDemandeEchange.size(); i++){
                    System.out.println("Demande : " + listDemandeEchange.get(i).idClientDistant);
                }
                System.out.print("> ");
                continue;
            }
            if (message.equalsIgnoreCase("reponse demande echange")) {
                System.out.print("Répondre à la demande du Client : ");
                String idClientDistant = console.readLine();
                System.out.print("Réponse (ACCEPTE / REFUSE) : ");
                String reponseDemande = console.readLine();
                client.reponseDemandeEchange(idClientDistant, reponseDemande);
                continue;
            }

            // Autre commande et message
            client.autreCommande(message);
            
            } catch (IOException e) {
                System.out.println("Erreur lecture console : " + e.getMessage());
                break;
            }
        }

        if(client.connectedToServeur){
            System.out.println("Déconnexion par le programme principal");
            client.seDeconnecter();
        }
    }
}

