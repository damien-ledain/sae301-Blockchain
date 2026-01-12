package logic;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import block.Block;
import block.BlockCombat;
import block.BlockCreationCarte;
import block.BlockDebloquageCarte;
import block.BlockEchange;
import block.BlockSuppressionCarte;
import javafx.stage.Stage;
import javafx.application.Platform;
import view.Carte;
import classesPrincipales.Rarete;



public class Serveur {
    
    public String host = "127.0.0.1"; // LOCALHOST
    public int port = 65432;
    public boolean connectedToServeur = false;
    public boolean connectedToAccount = false;
    public boolean lostConnexionToServeur = false;

    // User Info
    public int Id = 0;
    public String nom = "none";
    public String identifiant = "none";
    public String mdp = "none";
    public String estBot = "none";
    public int cartePref = 0;
    public int imageProfil = 0;

    // Image Info
    private String cheminImagesOriginales;
    private String cheminImagesPersonnalisees;
    
    private RetourServeur retourServeur; // Server return messages for the main program

    // Socket communication
    private Socket socket;
    private InputStream socketIn;
    private OutputStream socketOut;
    
    // Thread
    private Thread listenerThread;
    private Thread afficherRetourServeurThread;
    private volatile String argumentServeur = "";
    private Thread deconnexionServeurThread;
    private Thread appelleFonctionProgrammePrincipalThread;

    // Instance of the main program
    private Client client;

    // Instance of javafx (main window)
    private Stage primaryStage;
    
    /**
     * Constructor for the Serveur class.
     * Initializes the server handler with the necessary view and logic components.
     * * @param retourServeur Object handling server return messages.
     * @param pm The primary stage of the JavaFX application.
     * @param cp The client logic instance.
     */
    public Serveur(RetourServeur retourServeur,Stage pm,Client cp) {
        this.retourServeur = retourServeur;
        this.primaryStage = pm;
        this.client = cp;
    }

    // --- Public methods used by the main program ---
    
    /**
     * Connects to the server using the specified host and port.
     * Establishes the socket connection and starts the listener threads.
     * * @param host The IP address or hostname of the server.
     * @param port The port number to connect to.
     * @param bloquant If true, the method waits for the server return thread to join.
     * @return True if the connection is successful, false otherwise.
     */
    public boolean seConnecter(String host, int port, boolean bloquant) {
        // Prevent double connection
        if (connectedToServeur) {
            ////System.out.println("Déjà connecté !");
            return true;
        }

        this.host = host;
        this.port = port;
        
        try {
            if (port < 0 || port > 65535) {
                return false;
            }

            socket = new Socket();
            // Connection timeout: 1000 ms (1 second)
            socket.connect(new InetSocketAddress(host, port), 500);

            //System.out.println("Connecté au serveur " + host + ":" + port);
            connectedToServeur = true;
            
            creerThreads();

            if(Id == 0){
                getId(); // Retrieve an initial Id
            }
            
            if (bloquant) {
                afficherRetourServeurThread.join(); // waits for the end
            }
            return true;
        
        } catch (SocketTimeoutException e) {
            return false;
        } catch (IOException | InterruptedException e) {
            return false;
        }
        
    }
    
    /**
     * Disconnects the client from the server.
     * Closes the socket and interrupts all running communication threads.
     */
    public void seDeconnecter() {
        // If already disconnected, do nothing
        if (!connectedToServeur && (socket == null || socket.isClosed())) {
            return;
        }

        System.out.println("\n--- Déconnexion en cours ---");
        
        connectedToServeur = false;
        lostConnexionToServeur = true;

        // Close socket
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close(); // Also closes socketIn and socketOut
                System.out.println("[OK] Socket fermé.");
            }
        } catch (IOException e) {
            //System.out.println("[Erreur] Fermeture socket : " + e.getMessage());
        }

        // Interrupt threads
        if (listenerThread != null && listenerThread.isAlive()) {
            listenerThread.interrupt();
        }
        if (afficherRetourServeurThread != null && afficherRetourServeurThread.isAlive()) {
            afficherRetourServeurThread.interrupt();
        }

        // Wait for threads to close
        try {
            if (listenerThread != null) {
                listenerThread.join(1000); // Wait max 1 second
                if (!listenerThread.isAlive()) System.out.println("[OK] Thread Listener arrêté.");
            }
            if (afficherRetourServeurThread != null) {
                afficherRetourServeurThread.join(1000); // Wait max 1 second
                if (!afficherRetourServeurThread.isAlive()) System.out.println("[OK] Thread Affichage arrêté.");
            }
        } catch (InterruptedException e) {
            System.out.println("Interruption lors de l'attente des threads.");
        }
        
        resetInfosLocales();
        System.out.println("--- Déconnexion terminée ---\n");

        Platform.exit();
        System.exit(0);
    }

    /**
     * Resets local connection and user information.
     * Used after disconnection to clear state.
     */
    private void resetInfosLocales() {
        this.host = "127.0.0.1"; // LOCALHOST
        this.port = 65432;
        this.connectedToServeur = false;
        this.connectedToAccount = false;

        // User Info
        this.Id = 0;
        this.nom = "none";
        this.identifiant = "none";
        this.mdp = "none";
        this.estBot = "none";
        this.cartePref = 0;
        this.imageProfil = 0;
    }

    /**
     * Creates and starts the necessary threads for server communication.
     * Starts the listener, display, and disconnection monitoring threads.
     */
    private void creerThreads(){
        try{
          socketIn = socket.getInputStream();
          socketOut = socket.getOutputStream();

          listenerThread = new Thread(() -> serveurListener());
          listenerThread.setDaemon(true);
          listenerThread.start();

          afficherRetourServeurThread = new Thread(() -> afficherRetourServeur());
          afficherRetourServeurThread.start();

          deconnexionServeurThread = new Thread(() -> deconnexionServeur());
          deconnexionServeurThread.start();

        } catch (IOException  e) {
            //System.out.println("Erreur : " + e.getMessage());
        }

    }

    /**
     * Sends a command with arguments to the server.
     * Formats the command and arguments into a string and writes it to the socket output stream.
     * * @param commande The command keyword.
     * @param args Array of arguments to accompany the command.
     */
    private void envoyerCommandeArguments(String commande, String[] args){
        String request = commande + "\n";

        ////System.out.print("Requête : ");
        for(int k = 0; k<args.length; k++){
            request += args[k] + "\n";
            ////System.out.print(" " + args[k]);
        }
        ////System.out.print("\n");

        try{
            socketOut.write(request.getBytes("UTF-8"));
            socketOut.flush();
        }catch(IOException e){
            //System.out.println("Erreur lors de l'envoie du message vers le serveur : " + e.getMessage());
        }
    }

    /**
     * Requests an ID from the server and updates the local ID.
     */
    private void getId(){
        String cmd = "GET ID";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        this.Id = Integer.parseInt(getArgServ());
    }

    /**
     * Initiates the process to retrieve image IDs and paths from the server.
     * * @param cheminImagesOriginales Path to the directory for original images.
     * @param cheminImagesPersonnalisees Path to the directory for custom images.
     */
    public void recupererImages(String cheminImagesOriginales, String cheminImagesPersonnalisees){
        String cmd = "GET ID IMAGE";
        this.cheminImagesOriginales = cheminImagesOriginales;
        this.cheminImagesPersonnalisees = cheminImagesPersonnalisees;
        String[] args = {};
        envoyerCommandeArguments(cmd, args);
    }

    /**
     * Sends a request to create a new card.
     * Optionally sends the image file if it's a new custom image.
     * * @param idCarte The ID of the card.
     * @param titreCarte The title of the card.
     * @param pvCarte The HP of the card.
     * @param atqCarte The attack power of the card.
     * @param idImage The ID of the image associated with the card.
     * @param cheminImage The file path to the image.
     * @param rareteCarte The rarity of the card.
     * @param descriptionCarte The description of the card.
     */
    public void creerCarte(String idCarte, String titreCarte, String pvCarte, String atqCarte, String idImage, String cheminImage, String rareteCarte, String descriptionCarte){
        // If it is a new image used only by the game (id > 50)
        // And if the image name is not None (for Tests)
        if(Integer.parseInt(idImage) > 50 && !cheminImage.equalsIgnoreCase("none")){
            envoyerImageVersServeur(Integer.parseInt(idImage), cheminImage); // Send the image to the DB
        }

        String cmd = "CREER_CARTE";
        String[] args = {idCarte, titreCarte, pvCarte, atqCarte, idImage, rareteCarte, descriptionCarte};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Sends a request to unlock a specific card.
     * * @param idCarte The ID of the card to unlock.
     */
    public void debloquerCarte(String idCarte){
        String cmd = "DEBLOQUER_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }
    
    /// Exchange Card ///
    
    /**
     * Sends a request to propose a card exchange with another client.
     * * @param idCarte1 The ID of the local client's card.
     * @param idClient2 The ID of the distant client.
     * @param idCarte2 The ID of the distant client's card.
     */
    public void envoyerDemandeEchangerCarte(String idCarte1, String idClient2, String idCarte2){  // Done 
        String cmd = "DEMANDE ECHANGER_CARTE";
        String[] args = {idCarte1, idClient2, idCarte2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives a card exchange request from the server.
     * Updates the client's exchange list.
     */
    private void recevoirDemandeEchangerCarte(){  // Done 
        int idClientDistant = Integer.parseInt(getArgServ());
        int idCarteDonnee = Integer.parseInt(getArgServ());
        int idCarteDemandee = Integer.parseInt(getArgServ());

        client.ajouterDansListeEchange(idClientDistant, idCarteDemandee, idCarteDonnee);
    }
    
    /**
     * Sends a request to cancel a card exchange proposal.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerAnnulerDemandeEchangerCarte(String idClient2){ // Done
        String cmd = "ANNULER DEMANDE ECHANGER_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives a cancellation of a card exchange request.
     * Removes the request from the client's exchange list.
     */
    private void recevoirAnnulerDemandeEchangerCarte(){ // Done
        int idClientDistant = Integer.parseInt(getArgServ());

        client.supprimerDansListeEchange(idClientDistant);
    }

    /**
     * Sends a notification that the client is consulting an exchange.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerConsulteEchangerCarte(String idClient2){
        String cmd = "CONSULTE ECHANGER_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives notification that the distant client is consulting the exchange.
     */
    private void recevoirConsulteEchangerCarte(){
        client.client2ConsulteEchange();
    }
    
    /**
     * Sends the response to a card exchange proposal (accept or refuse).
     * * @param idCarte1 The ID of the first card.
     * @param idClient2 The ID of the second client.
     * @param idCarte2 The ID of the second card.
     * @param isEchangeAccepted "true" if accepted, "false" otherwise.
     * @param isSurCarteInexistante "true" if based on non-existent card logic.
     */
    public void reponseEchangerCarte(String idCarte1, String idClient2, String idCarte2, String isEchangeAccepted, String isSurCarteInexistante){
        String cmd = "REPONSE ECHANGER_CARTE";
        String[] args = {idCarte1, idClient2, idCarte2, isEchangeAccepted, isSurCarteInexistante};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives the final result of a card exchange transaction.
     * Updates the client with the outcome.
     */
    private void recevoirResultatEchangerCarte(){
        boolean echangeAccepte = Boolean.parseBoolean(getArgServ());
        boolean erreurCarteInexistante = Boolean.parseBoolean(getArgServ());
        boolean clientDeconnecte = Boolean.parseBoolean(getArgServ());

        //System.out.println("Test numéro 1");

        client.resultatEchange(echangeAccepte, erreurCarteInexistante, clientDeconnecte);
    }
    /// End Exchange Card ///

    /// Card Battle ///
    
    /**
     * Sends a request to challenge another client to a card battle.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerDemandeCombattreCarte(String idClient2){ // Done
        String cmd = "DEMANDE COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives a battle request from the server.
     * Adds the request to the client's combat list.
     */
    private void recevoirDemandeCombattreCarte(){  // Done

        //System.out.println("avant");
        String tmp = getArgServ();
        //System.out.println("pendant");

        int ttmp = Integer.parseInt(tmp);
        client.ajouterDansListeCombat(ttmp);
    }


    /**
     * Sends a request to cancel a battle proposal.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerAnnulerDemandeCombattreCarte(String idClient2){ // Done
        String cmd = "ANNULER DEMANDE COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives a cancellation of a battle request.
     * Removes the request from the client's combat list.
     */
    private void recevoirAnnulerDemandeCombattreCarte(){ // Done
        int idClientDistant = Integer.parseInt(getArgServ());

        client.supprimerDansListeCombat(idClientDistant);
    }


    /**
     * Sends a refusal for a battle request.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerRefuserCombattreCarte(String idClient2){ // Done
        //System.out.println("1");
        String cmd = "REFUSER COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives notification that the distant client refused the battle.
     */
    private void recevoirRefuserCombattreCarte(){ // Done
        //System.out.println("2");
        client.client2RefusePropositionCombat();
    }

    /**
     * Sends a request to launch a battle with another client.
     * * @param idClient2 The ID of the distant client.
     */
    public void envoyerLancerCombattreCarte(String idClient2){ //Fait
        String cmd = "LANCER COMBATTRE_CARTE";
        String[] args = {idClient2};
        //System.out.println("Test numéro 3");
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives a signal to launch the battle interface.
     */
    private void recevoirLancerCombattreCarte(){   //Fait
        int idClientDistant = Integer.parseInt(getArgServ());

        client.lancerCombat(idClientDistant, 2);
    }

    /**
     * Sends an attack action during a battle.
     * * @param idClient2 The ID of the opponent client.
     * @param idCarte1 The ID of the attacker's card.
     * @param idCarte2 The ID of the defender's card.
     * @param degats The amount of damage dealt.
     */
    public void envoyerAttaqueCombattreCarte(String idClient2, String idCarte1, String idCarte2, String degats){ // Done
        String cmd = "ATTAQUE COMBATTRE_CARTE";
        String[] args = {idClient2, idCarte1, idCarte2, degats};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Receives an attack action from the opponent.
     * Updates the client's game state with the attack details.
     */
    private void recevoirAttaqueCombattreCarte() { //Fait

        // Raw retrieval (WITHOUT parse)
        String idCarteDistantStr = getArgServ();
        String idCarteLocalStr   = getArgServ();
        String degatsStr         = getArgServ();


        // Parsing AFTER visual verification
        int idCarteDistant = Integer.parseInt(idCarteDistantStr);
        int idCarteLocal   = Integer.parseInt(idCarteLocalStr);
        int degats         = Integer.parseInt(degatsStr);

        client.client2LanceAttaque(idCarteDistant, idCarteLocal, degats);
    }


    /**
     * Sends the final result of a battle to the server.
     * * @param idClientDemandeur The ID of the challenger.
     * @param idClientAccepteur The ID of the acceptor.
     * @param isClientDemandeurAGagnee "true" if the challenger won.
     * @param idCartePassee The ID of the card transferred (if any).
     */
    public void envoyerResultatCombattreCarte(String idClientDemandeur, String idClientAccepteur, String isClientDemandeurAGagnee, String idCartePassee){ // Done
         String cmd = "RESULTAT COMBATTRE_CARTE";

        String[] args = {
                idClientDemandeur,
                idClientAccepteur,
                isClientDemandeurAGagnee,
                idCartePassee
        };
        
        envoyerCommandeArguments(cmd, args);
    }

    /**
     * Receives the result of a battle and handles the card reward.
     */
    private void recevoirResultatCombattreCarte(){   // Done
        
        int idCarteGagnee = Integer.parseInt(getArgServ());

        client.resultatCombatGagne(idCarteGagnee,false);
    }


    /// End Card Battle ///
    
    /**
     * Sends a request to delete a card.
     * * @param idCarte The ID of the card to delete.
     */
    public void supprimerCarte(String idCarte){
        String cmd = "SUPPRIMER_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }

    /**
     * Sends a request to add a card to the player's hand (deck).
     * * @param idCarte The ID of the card to add.
     */
    public void ajouterMain(String idCarte){
        String cmd = "AJOUTER_MAIN";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }
    
    /**
     * Sends a request to remove a card from the player's hand (deck).
     * * @param idCarte The ID of the card to remove.
     */
    public void retirerMain(String idCarte){
        String cmd = "RETIRER_MAIN";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }

    /**
     * Sends a request to register a new client account.
     * * @param nomClient The user's name.
     * @param idClient The desired identifier.
     * @param mdpClient The password.
     * @return The result code of the registration.
     */
    public int inscriptionClient(String nomClient, String idClient, String mdpClient){
        String cmd = "INSCRIPTION_CLIENT";
        String[] args = {nomClient, idClient, mdpClient};
        envoyerCommandeArguments(cmd, args);

        int resultInscription = Integer.parseInt(getArgServ());
        return resultInscription;
    }

    /**
     * Sends a request to update the user's name.
     * * @param nom The new name.
     */
    public void modifierNom(String nom){
        String cmd = "NOM_CLIENT";
        String[] args = {nom};
        envoyerCommandeArguments(cmd, args);

        this.nom = getArgServ();
    }
    
    /**
     * Sends a request to update the user's preferred card.
     * * @param idCarte The ID of the new preferred card.
     */
    public void modifierCartePref(String idCarte){
        String cmd = "CARTE_PREF";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);

        this.cartePref = Integer.parseInt(getArgServ());
    }
    
    /**
     * Sends a request to update the user's profile image.
     * * @param idImage The ID of the new profile image.
     */
    public void modifierImageProfil(String idImage){
        String cmd = "IMAGE_PROFIL";
        String[] args = {idImage};
        envoyerCommandeArguments(cmd, args);

        this.imageProfil = Integer.parseInt(getArgServ());
    }
    
    /**
     * Authenticates the client with the server using an ID and password.
     * Updates local user information upon success.
     * * @param idClient The client identifier.
     * @param mdpClient The client password.
     * @param client1 Boolean flag for the client instance type.
     * @return A new Client object populated with the authenticated user's data.
     */
    public Client connexionClient(String idClient, String mdpClient,boolean client1){
        String cmd = "CONNEXION_CLIENT";
        String[] args = {idClient, mdpClient};
        envoyerCommandeArguments(cmd, args);

        this.Id = Integer.parseInt(getArgServ());
        this.nom = getArgServ();
        this.identifiant = getArgServ();
        this.mdp = getArgServ();
        this.estBot = getArgServ();
        this.cartePref = Integer.parseInt(getArgServ());
        this.imageProfil = Integer.parseInt(getArgServ());
        this.connectedToAccount = Boolean.parseBoolean(getArgServ());

        Client cp = new Client(this.Id,this.identifiant,this.mdp,this.nom,false,this.imageProfil,this.cartePref,client1,this);

        return cp;
    }

    /**
     * Logs the client out of the account.
     * Resets local account information.
     */
    public void deconnexionClient(){
        String cmd = "DECONNEXION_CLIENT";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        this.Id = Integer.parseInt(getArgServ());
        this.nom = "none";
        this.identifiant = "none";
        this.mdp = "none";
        this.estBot = "none";
        this.cartePref = 0;
        this.imageProfil = 0;
        this.connectedToAccount = false;
    }

    /**
     * Requests a free card ID from the server.
     * * @return An integer representing a free card ID.
     * @throws IOException If an I/O error occurs.
     */
    public int getFreeIdCarte() throws IOException{
        String cmd = "GET_FREE_ID_CARTE";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        int idFreeCarte = Integer.parseInt(getArgServ());

        return idFreeCarte;
    }
    
    /**
     * Retrieves client details from the server by ID.
     * * @param idClient The ID of the client to retrieve.
     * @return A Client object containing the retrieved details.
     */
    public Client getClient(String idClient) {
        String cmd = "GET_CLIENT";
        String[] args = { idClient };
        envoyerCommandeArguments(cmd, args);

        // Storage in variables
        String idStr = getArgServ();
        ////System.out.println(idStr);
        String nomUtilisateur = getArgServ();
        ////System.out.println(nomUtilisateur);
        String estBotStr = getArgServ();
        ////System.out.println(estBotStr);
        String cartePrefStr = getArgServ();
        ////System.out.println(cartePrefStr);
        String imagePdpStr = getArgServ();
        ////System.out.println(imagePdpStr);
        

        // Creation of the client
        Client clientRec = new Client();
        clientRec.setId(Integer.parseInt(idStr));
        clientRec.setNomUtilisateur(nomUtilisateur);
        clientRec.setEstBot("t".equalsIgnoreCase(estBotStr));
        clientRec.setCartePrefere(Integer.parseInt(cartePrefStr));
        clientRec.setImagePdp(Integer.parseInt(imagePdpStr));

        return clientRec;
    }
    
    /**
     * Retrieves card details from the server and creates a Carte object.
     * * @param idCarte The ID of the card.
     * @param taille The size of the card.
     * @param estRetournee True if the card is face down.
     * @param estDansMain True if the card is in the player's hand.
     * @param cp The associated Client object.
     * @return A Carte object populated with data from the server.
     */
    public Carte getCarte(String idCarte, int taille, boolean estRetournee, boolean estDansMain, Client cp) {
        String cmd = "GET_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);

        ////System.out.println("J'essaye d'appeler getCarte avec idCarte = " + idCarte);

        String idCStr = getArgServ();
       // //System.out.println("idC reçu du serveur : " + idCStr);
        int idC = Integer.parseInt(idCStr);

        String titre = getArgServ();
        ////System.out.println("titre reçu : " + titre);

        String atkStr = getArgServ();
        ////System.out.println("atk reçu : " + atkStr);
        int atk = Integer.parseInt(atkStr);

        String desc = getArgServ();
        ////System.out.println("desc reçu : " + desc);

        String pvStr = getArgServ();
        ////System.out.println("pv reçu : " + pvStr);
        int pv = Integer.parseInt(pvStr);

        String rareteStr = getArgServ();
        ////System.out.println("rarete reçu : " + rareteStr);
        Rarete rarete = Rarete.valueOf(rareteStr);

        String idImageStr = getArgServ();
        ////System.out.println("idImage reçu : " + idImageStr);
        int idImage = Integer.parseInt(idImageStr);

        Carte carte = new Carte(titre, pv, atk, idImage + ".png", rarete, desc,
                taille, estRetournee, estDansMain, idC, cp);

        ////System.out.println("Carte créée : " + carte);

        return carte;
    }
    
    /**
     * Retrieves a list of active clients, excluding the self.
     * * @param selfId The ID of the current client to exclude.
     * @return An ArrayList of active Client objects.
     */
    public ArrayList<Client> getActiveClient(int selfId) {
        String cmd = "GET_ID_ACTIVE_CLIENT";
        envoyerCommandeArguments(cmd, new String[]{});

        int nbrActiveClient = Integer.parseInt(getArgServ());

        // First, retrieve all IDs into an array
        int[] ids = new int[nbrActiveClient];
        for (int i = 0; i < nbrActiveClient; i++) {
            ids[i] = Integer.parseInt(getArgServ());
        }

        ArrayList<Client> listActiveClient = new ArrayList<>();

        // Then create the clients
        for (int id : ids) {
            if (id != selfId) { // Ignore self
                Client newClient = getClient(String.valueOf(id));
                if (newClient != null) {
                    listActiveClient.add(newClient);
                }
            }
        }

        return listActiveClient;
    }
    
    /**
     * Retrieves the list of card IDs in a client's hand (deck).
     * * @param idClient The ID of the client.
     * @return An ArrayList of Integers representing card IDs.
     */
    public ArrayList<Integer> recupererMain(String idClient){
        String cmd = "GET_ID_MAIN_CLIENT";
        String[] args = {idClient};
        envoyerCommandeArguments(cmd, args);

        // Retrieval of the number and IDs of clients connected to the server
        int nbrCarteDansMain = Integer.parseInt(getArgServ());
        String[] listIdCarteDansMain = new String[nbrCarteDansMain];
        for(int i = 0; i < nbrCarteDansMain; i++){
            listIdCarteDansMain[i] = getArgServ();
        }

        // Retrieval of their info
        ArrayList<Integer> mainClient = new ArrayList<Integer>();
        for(int i = 0; i<nbrCarteDansMain; i++){
            mainClient.add(Integer.parseInt(listIdCarteDansMain[i]));
            if(mainClient.size()>=5)
            {
                break;
            }
        }

        return mainClient;
    }
    
    /**
     * Retrieves the history of actions performed by a client.
     * Parses different action types (Create, Combat, Unlock, Exchange, Delete) into Block objects.
     * * @param idClient The ID of the client.
     * @return An ArrayList of Block objects representing the client's actions.
     */
    public ArrayList<Block> recupererActionClient(String idClient){
        String cmd = "RECUP_ACTION_CLIENT";
        String[] args = {idClient};
        envoyerCommandeArguments(cmd, args);

        // Retrieval of the number of actions linked to the client
        int nbrActionClient = Integer.parseInt(getArgServ());
        ArrayList<Block> historiqueActionClient = new ArrayList<Block>();

        for(int i = 0; i < nbrActionClient; i++){
            String typeAction = getArgServ();
            if(typeAction.equals("CREER_CARTE")){
                BlockCreationCarte newCreationCarte = new BlockCreationCarte(getArgServ(), 
                                                                            getArgServ(), 
                                                                            Integer.parseInt(getArgServ()));
                historiqueActionClient.add(newCreationCarte);
            }
            else if(typeAction.equals("COMBATTRE_CARTE")){
                BlockCombat newCombattreCartee = new BlockCombat(getArgServ(), 
                                                                Boolean.parseBoolean(getArgServ()), 
                                                                Integer.parseInt(getArgServ()), 
                                                                getArgServ(), 
                                                                Integer.parseInt(getArgServ()), 
                                                                getArgServ());
                historiqueActionClient.add(newCombattreCartee);
            }
            else if(typeAction.equals("DEBLOQUER_CARTE")){
                BlockDebloquageCarte newDebloquageCarte = new BlockDebloquageCarte(getArgServ(),
                                                                                    getArgServ(),
                                                                                    Integer.parseInt(getArgServ()));
                historiqueActionClient.add(newDebloquageCarte);
            }
            else if(typeAction.equals("ECHANGER_CARTE")){
                BlockEchange newEchangeCarte = new BlockEchange(getArgServ(),
                                                                Integer.parseInt(getArgServ()),
                                                                getArgServ(),
                                                                Integer.parseInt(getArgServ()),
                                                                getArgServ(),
                                                                Integer.parseInt(getArgServ()),
                                                                getArgServ());
                historiqueActionClient.add(newEchangeCarte);
            }
            else if(typeAction.equals("SUPPRIMER_CARTE")){
                BlockSuppressionCarte newSuppressionCarte = new BlockSuppressionCarte(getArgServ(), 
                                                                            getArgServ(), 
                                                                            Integer.parseInt(getArgServ()));
                historiqueActionClient.add(newSuppressionCarte);
            }
            else{
                //System.out.println("Type Action non reconnue : " + typeAction);
            }
        }

        return historiqueActionClient;
    }
    
    /**
     * Reconstructs a client's card collection based on their action history.
     * Processes actions to add or remove cards from the collection.
     * * @param idClient The ID of the client.
     * @return An ArrayList of Integers representing the current collection.
     */
    public ArrayList<Integer> recupererCollectionClient(String idClient){
        ArrayList<Integer> collection = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            collection.add(0);
        }

        ArrayList<Block> actionsClient = recupererActionClient(idClient);
        //System.out.println("Historique du client récupéré");

        for (Block blockAction : actionsClient) {
            if (blockAction instanceof BlockCreationCarte creer) {
                ajouterCarteDansCollection(collection, creer.getIdCarte());
            }
            else if (blockAction instanceof BlockCombat combattre) {
                if (combattre.getGagnant()) {
                    ajouterCarteDansCollection(collection, combattre.getIdCarte());
                } else {
                    retirerCarteDansCollection(collection, combattre.getIdCarte());
                }
            }
            else if (blockAction instanceof BlockDebloquageCarte debloquer) {
                ajouterCarteDansCollection(collection, debloquer.getIdCarte());
            }
            else if (blockAction instanceof BlockEchange echanger) {
                retirerCarteDansCollection(collection, echanger.getIdCarteEchangee());
                ajouterCarteDansCollection(collection, echanger.getIdCarteRecu());
            }
            else if (blockAction instanceof BlockSuppressionCarte supprimer) {
                retirerCarteDansCollection(collection, supprimer.getIdCarte());
            }
        }

        return collection;
    }
    
    /**
     * Helper method to add a card to the collection list.
     * * @param collection The collection list to modify.
     * @param idCarte The ID of the card to add.
     */
    private void ajouterCarteDansCollection(ArrayList<Integer> collection, int idCarte) {
        if (idCarte <= 50) {
            collection.set(idCarte - 1, idCarte);
        } else {
            collection.add(idCarte);
        }
    }
    
    /**
     * Helper method to remove a card from the collection list.
     * * @param collection The collection list to modify.
     * @param idCarte The ID of the card to remove.
     */
    private void retirerCarteDansCollection(ArrayList<Integer> collection, int idCarte) {
        if (idCarte <= 50) {
            collection.set(idCarte - 1, 0);
        } else {
            collection.remove(Integer.valueOf(idCarte));
        }
    }

    /**
     * Retrieves a list of available (free) bots from the server.
     * * @return An ArrayList of Client objects representing available bots.
     */
    public ArrayList<Client> getFreeBot(){
        String cmd = "GET_ID_FREE_BOT";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        int nbrFreeBot = Integer.parseInt(getArgServ());
        String[] listIdFreeBot = new String[nbrFreeBot];
        for(int i = 0; i < nbrFreeBot; i++){
            listIdFreeBot[i] = getArgServ();
        }

        // Retrieval of their info
        ArrayList<Client> listFreeBot = new ArrayList<Client>();
        for(int i = 0; i<nbrFreeBot; i++){
            Client newClient = getClient(listIdFreeBot[i]);
            listFreeBot.add(newClient);
            //System.out.println(newClient.getEstBot());
        }

        return listFreeBot;
    }
    


    /**
     * Sends a raw custom command to the server.
     * * @param message The command string to send.
     */
    public void autreCommande(String message){
        String cmd = message;
        String[] args = {};
        envoyerCommandeArguments(cmd, args);
    }
    

    /**
     * Reads a line from the socket input stream.
     * * @return The line read as a String, or null if the stream is closed.
     * @throws IOException If an I/O error occurs.
     */
    private String readLine() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        int b;
        while ((b = socketIn.read()) != -1) {
            if (b == '\n') break;
            baos.write(b);
        }
        if (baos.size() == 0 && b == -1) return null;
        String line = baos.toString("UTF-8");
        return line.replace("\r", ""); // <- removes \r if it exists
    }

    // -------------------------
    // Listener Thread
    // -------------------------
    
    /**
     * Main loop for listening to incoming server messages.
     * Dispatches messages to appropriate handlers based on the response type.
     */
    private void serveurListener() {
        try {
            String response = "";
            while (connectedToServeur) {
                response = readLine();
                
                if (response == null) {
                    throw new IOException("Flux fermé");
                }
                
                // Dispatch to specialized handlers
                if (handleImageCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                if (handleEchangerCarteCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                if (handleCombattreCarteCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                if (handleClientCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                if (handleGetCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                if (handleActionsCommands(response)){
                    retourServeur.typeMessage = response;
                    continue;
                }
                
                // Final display
                retourServeur.typeMessage = response;
                
                if (response.contains("Connexion refusée")) {
                    seDeconnecter();
                    return;
                }
            }
            
            lostConnexionToServeur = true;
            
        } catch (IOException e) {
            if (connectedToServeur) lostConnexionToServeur = true;
        }
    }

    // -------------------------
    // Handler for image commands
    // -------------------------
    
    /**
     * Handles server responses related to image processing.
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleImageCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("RETURN ID")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("RETURN ID IMAGE")) {
            recupererImagesManquantes();
            //System.out.print("> ");
            return true;
        }
        if (response.equalsIgnoreCase("RECUP IMAGE ORIGINALE")) {
            recevoirImage(true);
            //System.out.print("> ");
            return true;
        }
        if (response.equalsIgnoreCase("RECUP IMAGE PERSONNALISEE")) {
            recevoirImage(false);
            //System.out.print("> ");
            return true;
        }
        return false;
    }
    
    // -------------------------
    // Handler for card exchange commands
    // -------------------------
    
    /**
     * Handles server responses related to card exchange operations.
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleEchangerCarteCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("DEMANDE ECHANGER_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirDemandeEchangerCarte());
            appelleFonctionProgrammePrincipalThread.start();
            for(int i = 0; i < 3; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("ANNULER DEMANDE ECHANGER_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirAnnulerDemandeEchangerCarte());
            appelleFonctionProgrammePrincipalThread.start();
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("CONSULTE ECHANGER_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirConsulteEchangerCarte());
            appelleFonctionProgrammePrincipalThread.start();
            return true;
        }
        if (response.equalsIgnoreCase("RESULTAT ECHANGER_CARTE")) {
            //System.out.println("Test numéro 0");
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirResultatEchangerCarte());
            appelleFonctionProgrammePrincipalThread.start();
            for(int i = 0; i < 3; i++){
                setArgServ(readLine());
            }
            return true;
        }
        return false;
    }

    // -------------------------
    // Handler for card battle commands
    // -------------------------
    
    /**
     * Handles server responses related to card battle operations.
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleCombattreCarteCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("DEMANDE COMBATTRE_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirDemandeCombattreCarte());
            appelleFonctionProgrammePrincipalThread.start();
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("ANNULER DEMANDE COMBATTRE_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirAnnulerDemandeCombattreCarte());
            appelleFonctionProgrammePrincipalThread.start();
            
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("REFUSER COMBATTRE_CARTE")) {
            recevoirRefuserCombattreCarte();
            return true;
        }
        if (response.equalsIgnoreCase("LANCER COMBATTRE_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirLancerCombattreCarte());
            appelleFonctionProgrammePrincipalThread.start();
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("ATTAQUE COMBATTRE_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirAttaqueCombattreCarte());
            appelleFonctionProgrammePrincipalThread.start();
            for(int i = 0; i < 3; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("RESULTAT COMBATTRE_CARTE")) {
            appelleFonctionProgrammePrincipalThread = new Thread(() -> recevoirResultatCombattreCarte());
            appelleFonctionProgrammePrincipalThread.start();
            setArgServ(readLine());
            return true;
        }
        return false;
    }

    // -------------------------
    // Handler for player commands
    // -------------------------
    
    /**
     * Handles server responses related to client account and status updates.
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleClientCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("OK NOM_CLIENT")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("OK CARTE_PREF")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("OK IMAGE_PROFIL")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("OK CONNEXION_CLIENT")) {
            for(int i = 0; i < 8; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("OK INSCRIPTION_CLIENT") || response.equalsIgnoreCase("ERREUR INSCRIPTION_CLIENT")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("ERREUR CONNEXION_CLIENT")) {
            for(int i = 0; i < 8; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("OK DECONNEXION_CLIENT")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("CONNEXION_CLIENT_DISTANT")) {

            appelleFonctionProgrammePrincipalThread = new Thread(() -> client.nouvelleConnexionClientDistant());
            appelleFonctionProgrammePrincipalThread.start();

            return true;
        }
        if (response.equalsIgnoreCase("DECONNEXION_CLIENT_DISTANT")) {
            int idClientDistantDeconnectee = Integer.parseInt(readLine());

            appelleFonctionProgrammePrincipalThread = new Thread(() -> client.enAttenteEchangeJoueurQuiSeDeconnecte(idClientDistantDeconnectee));
            appelleFonctionProgrammePrincipalThread.start();


            appelleFonctionProgrammePrincipalThread = new Thread(() -> client.enAttenteCombatJoueurQuiSeDeconnecte(idClientDistantDeconnectee));
            appelleFonctionProgrammePrincipalThread.start();

            return true;
        }
        return false;
    }

    // -------------------------
    // Handler for GET commands (data retrieval)
    // -------------------------
    
    /**
     * Handles server responses related to data retrieval (GET requests).
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleGetCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("RETURN GET_FREE_ID_CARTE")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("ERREUR GET_FREE_ID_CARTE")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("RETURN GET_CLIENT")) {
            for(int i = 0; i < 5; i++){
                String tmp = readLine();
                setArgServ(tmp);
            }
            return true;
        }
        if (response.equalsIgnoreCase("ERREUR GET_CLIENT")) {
            for(int i = 0; i < 5; i++){
                setArgServ("0");
            }
            return true;
        }
        if (response.equalsIgnoreCase("RETURN GET_CARTE")) {
            for(int i = 0; i < 7; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("ERREUR GET_CARTE")) {
            for(int i = 0; i < 7; i++){
                if(i == 5){ // The rarity
                    setArgServ("AUCUNE");
                }else{
                    setArgServ("0");
                }
            }
            return true;
        }
        if (response.equalsIgnoreCase("RETURN GET_ID_ACTIVE_CLIENT")) {
            String nbrIdActiveClient = readLine();
            setArgServ(nbrIdActiveClient);
            for(int i = 0; i < Integer.parseInt(nbrIdActiveClient); i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("RETURN GET_ID_MAIN_CLIENT")) {
            String nbrIdCarteDansMain = readLine();
            setArgServ(nbrIdCarteDansMain);
            for(int i = 0; i < Integer.parseInt(nbrIdCarteDansMain); i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("RETURN GET_ID_FREE_BOT")) {
            String nbrIdFreeBot = readLine();
            setArgServ(nbrIdFreeBot);
            for(int i = 0; i < Integer.parseInt(nbrIdFreeBot); i++){
                setArgServ(readLine());
            }
            return true;
        }
        return false;
    }

    // -------------------------
    // Handler for general commands (actions)
    // -------------------------
    
    /**
     * Handles server responses related to general actions and statistics.
     * * @param response The server response string.
     * @return True if the response was handled, false otherwise.
     * @throws IOException If an I/O error occurs.
     */
    private boolean handleActionsCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("RETURN NBR_ACTION_CLIENT")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("RETURN ACTION")) {
            String typeAction = readLine();
            setArgServ(typeAction);
            setArgServ(readLine()); // timestamp
            
            if(typeAction.equals("CREER_CARTE") || typeAction.equals("DEBLOQUER_CARTE") || typeAction.equals("SUPPRIMER_CARTE")){
                for(int i = 0; i < 2; i++){
                    setArgServ(readLine());
                }
            }
            if(typeAction.equals("COMBATTRE_CARTE")){
                for(int i = 0; i < 5; i++){
                    setArgServ(readLine());
                }
            }
            if(typeAction.equals("ECHANGER_CARTE")){
                for(int i = 0; i < 6; i++){
                    setArgServ(readLine());
                }
            }
            return true;
        }
        return false;
    }

    // Function to set and retrieve server arguments
    // in return functions to the main program
    
    /**
     * Sets the server argument string safely.
     * Waits until the previous argument is cleared before setting the new one.
     * * @param argument The string argument to store.
     */
    void setArgServ(String argument){
        while(!argumentServeur.equals("")){ // Wait until argumentServeur is empty
            try { Thread.sleep(1); } catch (InterruptedException e) { break; }
        }

        argumentServeur = argument;
    }
    
    /**
     * Retrieves and clears the server argument string.
     * Waits until an argument is available.
     * * @return The retrieved argument string.
     */
    String getArgServ(){
        while(argumentServeur.equals("")){ // Wait as long as argumentServeur is empty
            try { Thread.sleep(1); } catch (InterruptedException e) { break; }
        }
        
        String argumentServeurTemp = argumentServeur;
        argumentServeur = "";

        return argumentServeurTemp;
    }

    // -------------------------
    // Thread Display Server Return
    // -------------------------
    
    /**
     * Runs the thread loop to display server messages.
     * Monitors the `retourServeur` object for new messages.
     */
    private void afficherRetourServeur() {
        while (connectedToServeur) {
            // Pause to avoid the process looping too fast
            // Test display of server return
            // If the server made a return
            if(!retourServeur.typeMessage.equals("") || !retourServeur.message.equals("")){
                //System.out.println("[Serveur] " + retourServeur.typeMessage + " : " + retourServeur.message);
                retourServeur.typeMessage = "";
                retourServeur.message = "";
                //System.out.print("> ");
            }

            try { Thread.sleep(10); } catch (InterruptedException e) { break; }
        }
    }

    // -------------------------
    // Thread For Server Disconnection When It Closes
    // -------------------------
    
    /**
     * Runs the thread loop that monitors the server connection status.
     * Triggers disconnection cleanup if the connection is lost.
     */
    private void deconnexionServeur() {
        while (lostConnexionToServeur == false) {
            // Wait 1 second (approx)
            try { Thread.sleep(100); } catch (InterruptedException e) { break; }
        }
        seDeconnecter();
    }
    
    // -------------------------
    // Sends an image to the server
    // -------------------------
    
    /**
     * Sends an image file to the server.
     * Transmits metadata (headers) followed by binary content.
     * * @param idImage The ID associated with the image.
     * @param pathImage The file path of the image.
     */
    private void envoyerImageVersServeur(int idImage, String pathImage) {
        try {
            //System.out.println("Image à envoyée : ID: " + idImage + " path : " + pathImage);

            File file = new File(pathImage);
            if (!file.exists()) {
                //System.out.println("Fichier non trouvé : " + pathImage);
                return;
            }

            FileInputStream fis = new FileInputStream(file);

            // Send headers
            String header = "IMAGE\n" + idImage + "\n" + file.getName() + "\n" + file.length() + "\n";
            socketOut.write(header.getBytes("UTF-8"));
            socketOut.flush();

            // Send binary content
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                socketOut.write(buffer, 0, read);
            }
            socketOut.flush();
            fis.close();

            //System.out.println("Image envoyée (" + file.length() + " octets).");

        } catch (IOException e) {
            //System.out.println("Erreur lors de l'envoi de l'image : " + e.getMessage());
        }
    }

    /**
     * Identifies and retrieves images missing on the client side.
     * Compares local files with the server's database and requests missing ones.
     * * @throws IOException If an I/O error occurs.
     */
    private void recupererImagesManquantes() throws IOException{
        // -- Retrieve all client image IDs --
        File dossier = new File(this.cheminImagesOriginales); // Original Folder
        String[] fichiers;

        String[] idImageClient = new String[101]; // All client image IDs
        int indIdImageClient = 0;

        for(int temp = 0; temp < 2; temp++){ // Loop to open both Original and Custom folders
            fichiers = dossier.list();

            if (fichiers != null) {
                for (String nom : fichiers) {
                    // Retrieval of id
                    idImageClient[indIdImageClient] = nom.substring(0, nom.indexOf('.')); // Keeps the id (removes extension ex: .png)
                    indIdImageClient++;
                }
            } else {
                //System.out.println("Le dossier " + dossier.getName() + " n'existe pas ou une erreur est survenue.");
            }

            dossier = new File(this.cheminImagesPersonnalisees); // Custom Folder
        }
        indIdImageClient = 0;

        // -- Retrieve all DB image IDs --
        int nbrIdImageBDD = Integer.parseInt(readLine());
        String[] idImageBDD = new String[nbrIdImageBDD]; // Number of ids in the table

        for(int i = 0; i<nbrIdImageBDD; i++){
            idImageBDD[i] = readLine();
        }

        // -- Comparison of IDs and retrieval of missing ones --
        String[] idImageManquant = new String[nbrIdImageBDD]; // Number of possible missing Image IDs
        int indIdImageManquant = 0;

        // Algorithm to only retrieve missing IDs
        boolean clientHaveImage = false;

        for(String idBDD : idImageBDD){
            for(String idClient : idImageClient){
                if(idClient == null) break;

                if(idBDD.equals(idClient)){ 
                    clientHaveImage = true;
                    break;
                }
            }
            if(clientHaveImage == false){ // The client has a missing image
                idImageManquant[indIdImageManquant] = idBDD;
                indIdImageManquant++;
            }

            clientHaveImage = false;
        }

        // -- Request recovery of each missing image --
        //System.out.print("Image récupérée : ");
        for(String idManquant : idImageManquant){
            if(idManquant != null){
                envoyerDemandeRecupererImage(Integer.parseInt(idManquant));
                //System.out.print(idManquant + " ");
            }
        }
        //System.out.print("\n");
    }

    // -------------------------
    // Sends the recovery command
    // -------------------------
    
    /**
     * Sends a request to the server to recover a specific image.
     * * @param idImage The ID of the image to recover.
     * @throws IOException If an I/O error occurs.
     */
    private void envoyerDemandeRecupererImage(int idImage) throws IOException {
        String request = "RECUP IMAGE\n" + idImage + "\n";
        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        //System.out.println("Demande de récupération envoyée (id = " + idImage + ")");
    }

    // -------------------------
    // Image Reception
    // -------------------------
    
    /**
     * Receives an image file from the server and saves it locally.
     * * @param isImageOriginale True to save in the original folder, False for the custom folder.
     */
    private void recevoirImage(boolean isImageOriginale) {
        try {
            int idRecu = Integer.parseInt(readLine());
            String fileName = readLine();
            //System.out.println("ID " + idRecu + "filename : " + fileName);
            long fileSize = Long.parseLong(readLine());

            //System.out.println("Réception de l'image " + fileName + " (" + fileSize + " octets)");
            
            String folder;
            if(isImageOriginale == true){
                folder = this.cheminImagesOriginales; // To Original Folder
            }
            else{folder = this.cheminImagesPersonnalisees;} // To Custom Folder
            
            
            if (folder == null || folder.isEmpty()) {
                //System.out.println("Erreur Nom du dossier null ou vide : " + folder);
                //System.out.println("Ecriture dans le dossier : ./images_recues_erreur");
                folder = "./images_recues_erreur"; // default folder
            }
            File dir = new File(folder);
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

            /*
            if (totalRead == fileSize)
                System.out.println("Image sauvegardée avec succès dans : " + folder + " (" + totalRead + " octets)");
            else
                System.out.println("Image incomplète (" + totalRead + " / " + fileSize + " octets)");
            */

        } catch (IOException e) {
            System.out.println("Erreur lors de la réception de l'image : " + e.getMessage());
        }
    }

    /**
     * Sets the main client instance.
     * * @param cp The Client object to set.
     */
    public void setClientPrincipal(Client cp)
    {
        client = cp;
    }
}