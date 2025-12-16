package sae301_Groupe_k;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import logic.Client;
import block.Block;
import block.BlockCombat;
import block.BlockCreationCarte;
import block.BlockDebloquageCarte;
import block.BlockEchange;
import block.BlockSuppressionCarte;
import javafx.stage.Stage;
import javafx.application.Platform;


public class Serveur {
    
    public String host = "127.0.0.1"; // LOCALHOST
    public int port = 65432;
    public boolean connectedToServeur = false;
    public boolean connectedToAccount = false;
    public boolean lostConnexionToServeur = false;

    // Info Utilisateur
    public int Id = 0;
    public String nom = "none";
    public String identifiant = "none";
    public String mdp = "none";
    public String estBot = "none";
    public int cartePref = 0;
    public int imageProfil = 0;

    // Info Image
    private String cheminImagesOriginales;
    private String cheminImagesPersonnalisees;
    
    private RetourServeur retourServeur; // Message des retours du serveur pour le programme principal

    // Communication socket
    private Socket socket;
    private InputStream socketIn;
    private OutputStream socketOut;
    
    // Thread
    private Thread listenerThread;
    private Thread afficherRetourServeurThread;
    private volatile String argumentServeur = "";
    private Thread deconnexionServeurThread;
    private Thread appelleFonctionProgrammePrincipalThread;

    // Instance du programme principal
    private Client client;

    //Instance de javafx (fenetre principale)
    private Stage primaryStage;
    
    // Constructeur
    public Serveur(RetourServeur retourServeur,Stage pm,Client cp) {
        this.retourServeur = retourServeur;
        this.primaryStage = pm;
        this.client = cp;
    }

    // --- Méthode public utilisait par le programme principal ---
    
    public boolean seConnecter(String host, int port, boolean bloquant) {
        // Empêcher double connexion
        if (connectedToServeur) {
            System.out.println("Déjà connecté !");
            return true;
        }

        this.host = host;
        this.port = port;
        
        try {
            if (port < 0 || port > 65535) {
                return false;
            }

            socket = new Socket();
            // Timeout de connexion : 1000 ms (1 seconde)
            socket.connect(new InetSocketAddress(host, port), 500);

            System.out.println("Connecté au serveur " + host + ":" + port);
            connectedToServeur = true;
            
            creerThreads();

            if(Id == 0){
                getId(); // Récupérer un Id initiale
            }
            
            if (bloquant) {
                afficherRetourServeurThread.join(); // attend la fin
            }
            return true;
        
        } catch (SocketTimeoutException e) {
            return false;
        } catch (IOException | InterruptedException e) {
            return false;
        }
        
    }
    
    public void seDeconnecter() {
        // Si déjà déconnecté, on ne fait rien
        if (!connectedToServeur && (socket == null || socket.isClosed())) {
            return;
        }

        System.out.println("\n--- Déconnexion en cours ---");
        
        connectedToServeur = false;
        lostConnexionToServeur = true;

        // Fermeture socket
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close(); // Ferme aussi socketIn et socketOut
                System.out.println("[OK] Socket fermé.");
            }
        } catch (IOException e) {
            System.out.println("[Erreur] Fermeture socket : " + e.getMessage());
        }

        // Interrompt les threads
        if (listenerThread != null && listenerThread.isAlive()) {
            listenerThread.interrupt();
        }
        if (afficherRetourServeurThread != null && afficherRetourServeurThread.isAlive()) {
            afficherRetourServeurThread.interrupt();
        }

        // Attend la fin de la fermeture des threads
        try {
            if (listenerThread != null) {
                listenerThread.join(1000); // Attend max 1 seconde
                if (!listenerThread.isAlive()) System.out.println("[OK] Thread Listener arrêté.");
            }
            if (afficherRetourServeurThread != null) {
                afficherRetourServeurThread.join(1000); // Attend max 1 seconde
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

    private void resetInfosLocales() {
        this.host = "127.0.0.1"; // LOCALHOST
        this.port = 65432;
        this.connectedToServeur = false;
        this.connectedToAccount = false;

        // Info Utilisateur
        this.Id = 0;
        this.nom = "none";
        this.identifiant = "none";
        this.mdp = "none";
        this.estBot = "none";
        this.cartePref = 0;
        this.imageProfil = 0;
    }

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
            System.out.println("Erreur : " + e.getMessage());
        }

    }

    private void envoyerCommandeArguments(String commande, String[] args){
        String request = commande + "\n";

        //System.out.print("Requête : ");
        for(int k = 0; k<args.length; k++){
            request += args[k] + "\n";
            //System.out.print(" " + args[k]);
        }
        //System.out.print("\n");

        try{
            socketOut.write(request.getBytes("UTF-8"));
            socketOut.flush();
        }catch(IOException e){
            System.out.println("Erreur lors de l'envoie du message vers le serveur : " + e.getMessage());
        }
    }

    private void getId(){
        String cmd = "GET ID";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        this.Id = Integer.parseInt(getArgServ());
    }

    public void envoyerImage(String idImage, String cheminImage){
        envoyerImageVersServeur(Integer.parseInt(idImage), cheminImage);
    }

    public void recupererImages(String cheminImagesOriginales, String cheminImagesPersonnalisees){
        String cmd = "GET ID IMAGE";
        this.cheminImagesOriginales = cheminImagesOriginales;
        this.cheminImagesPersonnalisees = cheminImagesPersonnalisees;
        String[] args = {};
        envoyerCommandeArguments(cmd, args);
    }

    public void creerCarte(String idCarte, String titreCarte, String pvCarte, String atqCarte, String idImage, String cheminImage, String rareteCarte, String descriptionCarte){
        // Si c'est une nouvelle image est utilisé que celles du jeu (id > 50)
        // Et que le nom de l'image n'est pas None (pour les Test)
        if(Integer.parseInt(idImage) > 50 && !cheminImage.equalsIgnoreCase("none")){
            envoyerImageVersServeur(Integer.parseInt(idImage), cheminImage); // Envoyer l'image à la BDD
        }

        String cmd = "CREER_CARTE";
        String[] args = {idCarte, titreCarte, pvCarte, atqCarte, idImage, rareteCarte, descriptionCarte};
        envoyerCommandeArguments(cmd, args);
    }
    public void debloquerCarte(String idCarte){
        String cmd = "DEBLOQUER_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }
    /// Echanger Carte ///
    public void envoyerDemandeEchangerCarte(String idCarte1, String idClient2, String idCarte2){
        String cmd = "DEMANDE ECHANGER_CARTE";
        String[] args = {idCarte1, idClient2, idCarte2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirDemandeEchangerCarte(){
        int idClientDistant = Integer.parseInt(getArgServ());
        int idCarteDonnee = Integer.parseInt(getArgServ());
        int idCarteDemandee = Integer.parseInt(getArgServ());

        client.ajouterDansListeEchange(idClientDistant, idCarteDemandee, idCarteDonnee);
    }
    public void envoyerAnnulerDemandeEchangerCarte(String idClient2){
        String cmd = "ANNULER DEMANDE ECHANGER_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirAnnulerDemandeEchangerCarte(){
        int idClientDistant = Integer.parseInt(getArgServ());

        client.supprimerDansListeEchange(idClientDistant);
    }
    public boolean envoyerDemandeSiClientEnAttenteEchangerCarte(String idClient2){
        String cmd = "DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);

        boolean reponse = Boolean.parseBoolean(getArgServ());
        return reponse;
    }
    private void reponseSiClientEnAttenteEchangerCarte(){
        String idClientDistant = getArgServ();

        String reponse = "" + client.toujoursEnAttenteJoueurEchange(Integer.parseInt(idClientDistant));

        String cmd = "REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE";
        String[] args = {idClientDistant, reponse};
        envoyerCommandeArguments(cmd, args);
    }
    public void envoyerConsulteEchangerCarte(String idClient2){
        String cmd = "CONSULTE ECHANGER_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirConsulteEchangerCarte(){
        client.client2ConsulteEchange();
    }
    public void reponseEchangerCarte(String idCarte1, String idClient2, String idCarte2, String isEchangeAccepted, String isSurCarteInexistante){
        String cmd = "REPONSE ECHANGER_CARTE";
        String[] args = {idCarte1, idClient2, idCarte2, isEchangeAccepted, isSurCarteInexistante};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirResultatEchangerCarte(){
        boolean echangeAccepte = Boolean.parseBoolean(getArgServ());
        boolean erreurCarteInexistante = Boolean.parseBoolean(getArgServ());
        boolean clientDeconnecte = Boolean.parseBoolean(getArgServ());

        client.resultatEchange(echangeAccepte, erreurCarteInexistante, clientDeconnecte);
    }
    /// Fin Echanger Carte ///

    /// Combattre Carte ///
    public void envoyerDemandeCombattreCarte(String idClient2){ // Fait
        String cmd = "DEMANDE COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirDemandeCombattreCarte(){  // Fait

        System.out.println("avant");
        String tmp = getArgServ();
        System.out.println("pendant");

        int ttmp = Integer.parseInt(tmp);
        client.ajouterDansListeCombat(ttmp);
    }


    public void envoyerAnnulerDemandeCombattreCarte(String idClient2){ // Fait
        String cmd = "ANNULER DEMANDE COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirAnnulerDemandeCombattreCarte(){ // Fait
        int idClientDistant = Integer.parseInt(getArgServ());

        client.supprimerDansListeCombat(idClientDistant);
    }


    public void envoyerRefuserCombattreCarte(String idClient2){ // Fait
        System.out.println("1");
        String cmd = "REFUSER COMBATTRE_CARTE";
        String[] args = {idClient2};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirRefuserCombattreCarte(){ // Fait
        System.out.println("2");
        client.client2RefusePropositionCombat();
    }

    public void envoyerLancerCombattreCarte(String idClient2){ //Fait
        String cmd = "LANCER COMBATTRE_CARTE";
        String[] args = {idClient2};
        System.out.println("Test numéro 3");
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirLancerCombattreCarte(){   //Fait
        int idClientDistant = Integer.parseInt(getArgServ());

        client.lancerCombat(idClientDistant, 2);
    }

    public void envoyerAttaqueCombattreCarte(String idClient2, String idCarte1, String idCarte2, String degats){ // Fait
        String cmd = "ATTAQUE COMBATTRE_CARTE";
        String[] args = {idClient2, idCarte1, idCarte2, degats};
        envoyerCommandeArguments(cmd, args);
    }
    private void recevoirAttaqueCombattreCarte() { //Fait

        // Récupération brute (SANS parse)
        String idCarteDistantStr = getArgServ();
        String idCarteLocalStr   = getArgServ();
        String degatsStr         = getArgServ();


        // Parsing APRES vérification visuelle
        int idCarteDistant = Integer.parseInt(idCarteDistantStr);
        int idCarteLocal   = Integer.parseInt(idCarteLocalStr);
        int degats         = Integer.parseInt(degatsStr);

        client.client2LanceAttaque(idCarteDistant, idCarteLocal, degats);
    }


    public void envoyerResultatCombattreCarte(String idClientDemandeur, String idClientAccepteur, String isClientDemandeurAGagnee, String idCartePassee){ // Fait
         String cmd = "RESULTAT COMBATTRE_CARTE";

        String[] args = {
                idClientDemandeur,
                idClientAccepteur,
                isClientDemandeurAGagnee,
                idCartePassee
        };
        
        envoyerCommandeArguments(cmd, args);
    }

    private void recevoirResultatCombattreCarte(){   // Fait
        
        int idCarteGagnee = Integer.parseInt(getArgServ());

        client.resultatCombatGagne(idCarteGagnee);
    }


    /// Fin Combattre Carte ///
    
    public void supprimerCarte(String idCarte){
        String cmd = "SUPPRIMER_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }

    public void ajouterMain(String idCarte){
        String cmd = "AJOUTER_MAIN";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }
    public void retirerMain(String idCarte){
        String cmd = "RETIRER_MAIN";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);
    }

    public int inscriptionClient(String nomClient, String idClient, String mdpClient){
        String cmd = "INSCRIPTION_CLIENT";
        String[] args = {nomClient, idClient, mdpClient};
        envoyerCommandeArguments(cmd, args);

        int resultInscription = Integer.parseInt(getArgServ());
        return resultInscription;
    }

    public void modifierNom(String nom){
        String cmd = "NOM_CLIENT";
        String[] args = {nom};
        envoyerCommandeArguments(cmd, args);

        this.nom = getArgServ();
    }
    public void modifierCartePref(String idCarte){
        String cmd = "CARTE_PREF";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);

        this.cartePref = Integer.parseInt(getArgServ());
    }
    public void modifierImageProfil(String idImage){
        String cmd = "IMAGE_PROFIL";
        String[] args = {idImage};
        envoyerCommandeArguments(cmd, args);

        this.imageProfil = Integer.parseInt(getArgServ());
    }
    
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

    public int getFreeIdCarte() throws IOException{
        String cmd = "GET_FREE_ID_CARTE";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        int idFreeCarte = Integer.parseInt(getArgServ());

        return idFreeCarte;
    }
    public Client getClient(String idClient) {
        String cmd = "GET_CLIENT";
        String[] args = { idClient };
        envoyerCommandeArguments(cmd, args);

        // Stockage dans des variables
        String idStr = getArgServ();
        //System.out.println(idStr);
        String nomUtilisateur = getArgServ();
        //System.out.println(nomUtilisateur);
        String estBotStr = getArgServ();
        //System.out.println(estBotStr);
        String cartePrefStr = getArgServ();
        //System.out.println(cartePrefStr);
        String imagePdpStr = getArgServ();
        //System.out.println(imagePdpStr);
        

        // Création du client
        Client clientRec = new Client();
        clientRec.setId(Integer.parseInt(idStr));
        clientRec.setNomUtilisateur(nomUtilisateur);
        clientRec.setEstBot("t".equalsIgnoreCase(estBotStr));
        clientRec.setCartePrefere(Integer.parseInt(cartePrefStr));
        clientRec.setImagePdp(Integer.parseInt(imagePdpStr));

        return clientRec;
    }
    public Carte getCarte(String idCarte, int taille, boolean estRetournee, boolean estDansMain, Client cp) {
        String cmd = "GET_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);

        System.out.println("J'essaye d'appeler getCarte avec idCarte = " + idCarte);

        String idCStr = getArgServ();
        System.out.println("idC reçu du serveur : " + idCStr);
        int idC = Integer.parseInt(idCStr);

        String titre = getArgServ();
        System.out.println("titre reçu : " + titre);

        String atkStr = getArgServ();
        System.out.println("atk reçu : " + atkStr);
        int atk = Integer.parseInt(atkStr);

        String desc = getArgServ();
        System.out.println("desc reçu : " + desc);

        String pvStr = getArgServ();
        System.out.println("pv reçu : " + pvStr);
        int pv = Integer.parseInt(pvStr);

        String rareteStr = getArgServ();
        System.out.println("rarete reçu : " + rareteStr);
        Rarete rarete = Rarete.valueOf(rareteStr);

        String idImageStr = getArgServ();
        System.out.println("idImage reçu : " + idImageStr);
        int idImage = Integer.parseInt(idImageStr);

        Carte carte = new Carte(titre, pv, atk, idImage + ".png", rarete, desc,
                taille, estRetournee, estDansMain, idC, cp);

        System.out.println("Carte créée : " + carte);

        return carte;
    }
    public ArrayList<Client> getActiveClient(int selfId) {
        String cmd = "GET_ID_ACTIVE_CLIENT";
        envoyerCommandeArguments(cmd, new String[]{});

        int nbrActiveClient = Integer.parseInt(getArgServ());

        // On récupère d'abord tous les IDs dans un tableau
        int[] ids = new int[nbrActiveClient];
        for (int i = 0; i < nbrActiveClient; i++) {
            ids[i] = Integer.parseInt(getArgServ());
        }

        ArrayList<Client> listActiveClient = new ArrayList<>();

        // Puis on crée les clients
        for (int id : ids) {
            if (id != selfId) { // On ignore soi-même
                Client newClient = getClient(String.valueOf(id));
                if (newClient != null) {
                    listActiveClient.add(newClient);
                }
            }
        }

        return listActiveClient;
    }
    public ArrayList<Integer> recupererMain(String idClient){
        String cmd = "GET_ID_MAIN_CLIENT";
        String[] args = {idClient};
        envoyerCommandeArguments(cmd, args);

        // Récupération du nombre et des id des client connectés au serveur
        int nbrCarteDansMain = Integer.parseInt(getArgServ());
        String[] listIdCarteDansMain = new String[nbrCarteDansMain];
        for(int i = 0; i < nbrCarteDansMain; i++){
            listIdCarteDansMain[i] = getArgServ();
        }

        // Récupération de leurs infos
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
    public ArrayList<Block> recupererActionClient(String idClient){
        String cmd = "RECUP_ACTION_CLIENT";
        String[] args = {idClient};
        envoyerCommandeArguments(cmd, args);

        // Récupération du nombre d'actions en lien avec le client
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
                System.out.println("Type Action non reconnue : " + typeAction);
            }
        }

        return historiqueActionClient;
    }
    public ArrayList<Integer> recupererCollectionClient(String idClient){
        ArrayList<Integer> collection = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            collection.add(0);
        }

        ArrayList<Block> actionsClient = recupererActionClient(idClient);
        System.out.println("Historique du client récupéré");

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
    private void ajouterCarteDansCollection(ArrayList<Integer> collection, int idCarte) {
        if (idCarte <= 50) {
            collection.set(idCarte - 1, idCarte);
        } else {
            collection.add(idCarte);
        }
    }
    private void retirerCarteDansCollection(ArrayList<Integer> collection, int idCarte) {
        if (idCarte <= 50) {
            collection.set(idCarte - 1, 0);
        } else {
            collection.remove(Integer.valueOf(idCarte));
        }
    }

    public ArrayList<Client> getFreeBot(){
        String cmd = "GET_ID_FREE_BOT";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        int nbrFreeBot = Integer.parseInt(getArgServ());
        String[] listIdFreeBot = new String[nbrFreeBot];
        for(int i = 0; i < nbrFreeBot; i++){
            listIdFreeBot[i] = getArgServ();
        }

        // Récupération de leurs infos
        ArrayList<Client> listFreeBot = new ArrayList<Client>();
        for(int i = 0; i<nbrFreeBot; i++){
            Client newClient = getClient(listIdFreeBot[i]);
            listFreeBot.add(newClient);
            System.out.println(newClient.getEstBot());
        }

        return listFreeBot;
    }
    


    public void autreCommande(String message){
        String cmd = message;
        String[] args = {};
        envoyerCommandeArguments(cmd, args);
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
        String line = baos.toString("UTF-8");
        return line.replace("\r", ""); // <- enlève le \r s’il existe
    }

    // -------------------------
    // Thread d'écoute
    // -------------------------
    private void serveurListener() {
        try {
            String response = "";
            while (connectedToServeur) {
                response = readLine();
                
                if (response == null) {
                    throw new IOException("Flux fermé");
                }
                
                // Dispatcher vers les handlers spécialisés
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
                
                // Affichage final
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
    // Handler pour les commandes d'images
    // -------------------------
    private boolean handleImageCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("RETURN ID")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("RETURN ID IMAGE")) {
            recupererImagesManquantes();
            System.out.print("> ");
            return true;
        }
        if (response.equalsIgnoreCase("RECUP IMAGE ORIGINALE")) {
            recevoirImage(true);
            System.out.print("> ");
            return true;
        }
        if (response.equalsIgnoreCase("RECUP IMAGE PERSONNALISEE")) {
            recevoirImage(false);
            System.out.print("> ");
            return true;
        }
        return false;
    }
    
    // -------------------------
    // Handler pour les commandes d'échange de cartes
    // -------------------------
    private boolean handleEchangerCarteCommands(String response) throws IOException {
        if (response.equalsIgnoreCase("DEMANDE ECHANGER_CARTE")) {
            recevoirDemandeEchangerCarte();
            for(int i = 0; i < 3; i++){
                setArgServ(readLine());
            }
            return true;
        }
        if (response.equalsIgnoreCase("ANNULER DEMANDE ECHANGER_CARTE")) {
            recevoirAnnulerDemandeEchangerCarte();
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("DEMANDE CLIENT_EN_ATTENTE ECHANGER_CARTE")) {
            reponseSiClientEnAttenteEchangerCarte();
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("REPONSE CLIENT_EN_ATTENTE ECHANGER_CARTE")) {
            setArgServ(readLine());
            return true;
        }
        if (response.equalsIgnoreCase("CONSULTE ECHANGER_CARTE")) {
            recevoirConsulteEchangerCarte();
            return true;
        }
        if (response.equalsIgnoreCase("RESULTAT ECHANGER_CARTE")) {
            recevoirResultatEchangerCarte();
            return true;
        }
        return false;
    }

    // -------------------------
    // Handler pour les commandes de combat de cartes
    // -------------------------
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
    // Handler pour les commandes du joueur
    // -------------------------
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
    // Handler pour les commandes GET (récupération de données)
    // -------------------------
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
                if(i == 5){ // La rareté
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
    // Handler pour les commandes générales (actions)
    // -------------------------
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

    // Fonction pour définir et récupérer les arguments du serveur 
    // dans les fonctions de retour vers le programme principal
    void setArgServ(String argument){
        while(!argumentServeur.equals("")){ // Attend que argumentServeur soit vide
            try { Thread.sleep(1); } catch (InterruptedException e) { break; }
        }

        argumentServeur = argument;
    }
    String getArgServ(){
        while(argumentServeur.equals("")){ // Attend tant que argumentServeur est vide
            try { Thread.sleep(1); } catch (InterruptedException e) { break; }
        }
        
        String argumentServeurTemp = argumentServeur;
        argumentServeur = "";

        return argumentServeurTemp;
    }

    // -------------------------
    // Thread Affiche Retour Serveur
    // -------------------------
    private void afficherRetourServeur() {
        while (connectedToServeur) {
            // Pause pour éviter que le processus boucle trop vite
            // Affichage test du retour serveur
            // Si le serveur à fait un retour
            if(!retourServeur.typeMessage.equals("") || !retourServeur.message.equals("")){
                System.out.println("[Serveur] " + retourServeur.typeMessage + " : " + retourServeur.message);
                retourServeur.typeMessage = "";
                retourServeur.message = "";
                System.out.print("> ");
            }

            try { Thread.sleep(10); } catch (InterruptedException e) { break; }
        }
    }

    // -------------------------
    // Thread De Déconnexion Du Serveur Quand Il Se Ferme
    // -------------------------
    private void deconnexionServeur() {
        while (lostConnexionToServeur == false) {
            // Attend 1 seconde
            try { Thread.sleep(100); } catch (InterruptedException e) { break; }
        }
        seDeconnecter();
    }
    
    // -------------------------
    // Envoie une image au serveur
    // -------------------------
    private void envoyerImageVersServeur(int idImage, String pathImage) {
        try {
            System.out.println("Image à envoyée : ID: " + idImage + " path : " + pathImage);

            File file = new File(pathImage);
            if (!file.exists()) {
                System.out.println("Fichier non trouvé : " + pathImage);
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

    private void recupererImagesManquantes() throws IOException{
        // -- Récupérer tous les id image du client --
        File dossier = new File(this.cheminImagesOriginales); // Dossier Originale
        String[] fichiers;

        String[] idImageClient = new String[101]; // Tous les id image du client
        int indIdImageClient = 0;

        for(int temp = 0; temp < 2; temp++){ // Boucle pour ouvrir les deux dossiers Originale et Personnalisee
            fichiers = dossier.list();

            if (fichiers != null) {
                for (String nom : fichiers) {
                    // Récupération id
                    idImageClient[indIdImageClient] = nom.substring(0, nom.indexOf('.')); // Garde l'id (enlève l'extension ex :.png)
                    indIdImageClient++;
                }
            } else {
                System.out.println("Le dossier " + dossier.getName() + " n'existe pas ou une erreur est survenue.");
            }

            dossier = new File(this.cheminImagesPersonnalisees); // Dossier Personnalisee
        }
        indIdImageClient = 0;

        // -- Récupérer tous les id image de la BDD --
        int nbrIdImageBDD = Integer.parseInt(readLine());
        String[] idImageBDD = new String[nbrIdImageBDD]; // Nombre d'id de la table

        for(int i = 0; i<nbrIdImageBDD; i++){
            idImageBDD[i] = readLine();
        }

        // -- Comparaison des id et récupération de ceux manquants --
        String[] idImageManquant = new String[nbrIdImageBDD]; // Nombre d'id Image manquant possible
        int indIdImageManquant = 0;

        // Algorithme pour ne récupérer que les id manquants
        boolean clientHaveImage = false;

        for(String idBDD : idImageBDD){
            for(String idClient : idImageClient){
                if(idClient == null) break;

                if(idBDD.equals(idClient)){ 
                    clientHaveImage = true;
                    break;
                }
            }
            if(clientHaveImage == false){ // Le client a une image manquante
                idImageManquant[indIdImageManquant] = idBDD;
                indIdImageManquant++;
            }

            clientHaveImage = false;
        }

        // -- Demande de recupération de chaque image manquant --
        System.out.print("Image récupérée : ");
        for(String idManquant : idImageManquant){
            if(idManquant != null){
                envoyerDemandeRecupererImage(Integer.parseInt(idManquant));
                System.out.print(idManquant + " ");
            }
        }
        System.out.print("\n");
    }

    // -------------------------
    // Envoie la commande de récupération
    // -------------------------
    private void envoyerDemandeRecupererImage(int idImage) throws IOException {
        String request = "RECUP IMAGE\n" + idImage + "\n";
        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande de récupération envoyée (id = " + idImage + ")");
    }

    // -------------------------
    // Réception de l'image
    // -------------------------
    private void recevoirImage(boolean isImageOriginale) {
        try {
            int idRecu = Integer.parseInt(readLine());
            String fileName = readLine();
            System.out.println("ID " + idRecu + "filename : " + fileName);
            long fileSize = Long.parseLong(readLine());

            System.out.println("Réception de l'image " + fileName + " (" + fileSize + " octets)");
            
            String folder;
            if(isImageOriginale == true){
                folder = this.cheminImagesOriginales; // Vers Dossier Originale
            }
            else{folder = this.cheminImagesPersonnalisees;} // Vers Dossier Personnalisee
            
            
            if (folder == null || folder.isEmpty()) {
                System.out.println("Erreur Nom du dossier null ou vide : " + folder);
                System.out.println("Ecriture dans le dossier : ./images_recues_erreur");
                folder = "./images_recues_erreur"; // dossier par défaut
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

            if (totalRead == fileSize)
                System.out.println("Image sauvegardée avec succès dans : " + folder + " (" + totalRead + " octets)");
            else
                System.out.println("Image incomplète (" + totalRead + " / " + fileSize + " octets)");

        } catch (IOException e) {
            System.out.println("Erreur lors de la réception de l'image : " + e.getMessage());
        }
    }

    public void setClientPrincipal(Client cp)
    {
        client = cp;
    }
}

