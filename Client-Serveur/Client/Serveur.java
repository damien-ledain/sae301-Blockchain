import java.io.*;
import java.net.*;
import java.util.ArrayList;

public class Serveur {
    
    public String host = "127.0.0.1";
    public int port = 65432;
    public boolean connectedToServeur = false;
    public boolean connectedToAccount = false;

    // Info Utilisateur
    public int Id = 0;
    public String nom = "none";
    public String identifiant = "none";
    public String mdp = "none";
    public String estBot = "none";
    public int cartePref = 0;
    public int imageProfil = 0;
    
    private Commande cmd; // Commande courante que l'on va traiter
    private Commande cmdBuilder; // Commande qui permet de construire la commande courante
    private RetourServeur retourServeur; // Message des retours du serveur pour le programme principal
    private ArrayList<DemandeEchange> listDemandeEchange; // Liste de toutes les demandes d'Echange que reçoit le client

    // Communication socket
    private Socket socket;
    private InputStream socketIn;
    private OutputStream socketOut;
    
    // Thread
    private Thread listenerThread;
    private Thread senderThread;
    private volatile String argumentServeur = "";

    // Instance du programme principal
    //private App client = new App();
    
    // Constructeur
    public Serveur(RetourServeur retourServeur, ArrayList<DemandeEchange> listDemandeEchange) {
        this.cmdBuilder = new Commande();
        this.cmd = new Commande();
        this.retourServeur = retourServeur;
        this.listDemandeEchange = listDemandeEchange;
    }
    
    // Récupère Commande
    private void traiterCommande(Commande cmdBuilder){
        // Crée une copie locale pour éviter que d’autres threads la modifient
        this.cmd = new Commande();
        for (int i = 0; i < cmdBuilder.arguments.length; i++) {
            this.cmd.arguments[i] = cmdBuilder.arguments[i];
        }
        // écriture de l'attribut commande à la fin pour lancer le traitement de la commande
        this.cmd.commande = cmdBuilder.commande; 
    }
    
    private void nettoyerCommande(){
        cmd.commande = "";
    }

    // --- Méthode public utilisait par le programme principal ---
    
    public void seConnecter(boolean bloquant) {
        try {
            socket = new Socket(host, port);
            System.out.println("Connecté au serveur " + host + ":" + port);
            connectedToServeur = true;
            
            creerThreads();
            
            if (bloquant) {
                senderThread.join(); // attend la fin
            }

        } catch (IOException | InterruptedException e) {
            System.out.println("Erreur : " + e.getMessage());
            seDeconnecter();
            return;
        }
    }
    
    public void seDeconnecter() {
        connectedToServeur = false;
        System.out.print("Fermeture : ");
        
        try {
            if (socketOut != null) socketOut.close();
            if (socketIn != null) socketIn.close();
            if (socket != null && !socket.isClosed()) {
                socket.close();
                System.out.print("|Socket| ");
            }
        } catch (IOException e) {
            System.out.println("Erreur fermeture socket : " + e.getMessage());
        }

        if (listenerThread != null && listenerThread.isAlive()) {
            listenerThread.interrupt();
            System.out.print("|Thread listener| ");
        }

        if (senderThread != null && senderThread.isAlive()) {
            senderThread.interrupt();
            System.out.print("|Thread sender| ");
        }
        System.out.print("\n");
        // Attend leur fin
        System.out.println("Attente de la vrai fin des threads");
        try {
            if (listenerThread != null) listenerThread.join(0);
            if (senderThread != null) senderThread.join(0);
            System.out.println("Bonne fermeture des threads !");
        } catch (InterruptedException e) {
            System.out.println("Tchetche des threads : " + e);
        }
        
        System.out.println("Fermeture terminée !");
    }

    private void envoyerCommandeArguments(String commande, String[] args){
        String request = commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<args.length; k++){
            request += args[k] + "\n";
            System.out.print(" " + args[k]);
        }
        System.out.print("\n");

        try{
            socketOut.write(request.getBytes("UTF-8"));
            socketOut.flush();
        }catch(IOException e){
            System.out.println("Erreur lors de l'envoie du message vers le serveur : " + e.getMessage());
        }
    }

    public void envoyerImage(String idImage, String cheminImage){
        cmdBuilder.commande = "IMAGE";
        cmdBuilder.arguments[0] = idImage;
        cmdBuilder.arguments[1] = cheminImage;
        traiterCommande(cmdBuilder);
    }

    public void recupererImages(String cheminImagesOriginales, String cheminImagesPersonnalisees){
        cmdBuilder.commande = "RECUP IMAGE";
        cmdBuilder.arguments[0] = cheminImagesOriginales;
        cmdBuilder.arguments[1] = cheminImagesPersonnalisees;
        traiterCommande(cmdBuilder);
    }

    public void creerCarte(String idCarte, String titreCarte, String pvCarte, String atqCarte, String idImage, String cheminImage, String rareteCarte, String descriptionCarte){
        cmdBuilder.commande = "CREER_CARTE";
        cmdBuilder.arguments[0] = idCarte;
        cmdBuilder.arguments[1] = titreCarte;
        cmdBuilder.arguments[2] = pvCarte;
        cmdBuilder.arguments[3] = atqCarte;
        cmdBuilder.arguments[4] = idImage;
        cmdBuilder.arguments[5] = cheminImage;
        cmdBuilder.arguments[6] = rareteCarte;
        cmdBuilder.arguments[7] = descriptionCarte;
        traiterCommande(cmdBuilder);
    }
    public void combattreCarte(String idClient2){
        cmdBuilder.commande = "COMBATTRE_CARTE";
        cmdBuilder.arguments[0] = idClient2;
        traiterCommande(cmdBuilder);
    }
    public void debloquerCarte(String idCarte){
        cmdBuilder.commande = "DEBLOQUER_CARTE";
        cmdBuilder.arguments[0] = idCarte;
        traiterCommande(cmdBuilder);
    }
    public void echangerCarte(String idCarte1, String idClient2, String idCarte2){
        cmdBuilder.commande = "ECHANGER_CARTE";
        cmdBuilder.arguments[0] = idCarte1;
        cmdBuilder.arguments[1] = idClient2;
        cmdBuilder.arguments[2] = idCarte2;
        traiterCommande(cmdBuilder);
    }
    public void supprimerCarte(String idCarte){
        cmdBuilder.commande = "SUPPRIMER_CARTE";
        cmdBuilder.arguments[0] = idCarte;
        traiterCommande(cmdBuilder);
    }

    public void ajouterMain(String idCarte){
        cmdBuilder.commande = "AJOUTER_MAIN";
        cmdBuilder.arguments[0] = idCarte;
        traiterCommande(cmdBuilder);
    }
    public void retirerMain(String idCarte){
        cmdBuilder.commande = "RETIRER_MAIN";
        cmdBuilder.arguments[0] = idCarte;
        traiterCommande(cmdBuilder);
    }

    public void inscriptionClient(String nomClient, String idClient, String mdpClient, String estBot){
        cmdBuilder.commande = "INSCRIPTION_CLIENT";
        cmdBuilder.arguments[0] = nomClient;
        cmdBuilder.arguments[1] = idClient;
        cmdBuilder.arguments[2] = mdpClient;
        cmdBuilder.arguments[3] = estBot;
        traiterCommande(cmdBuilder);
    }

    public void modifierNom(String nom){
        cmdBuilder.commande = "NOM_CLIENT";
        cmdBuilder.arguments[0] = nom;
        traiterCommande(cmdBuilder);
    }
    public void modifierCartePref(String idCarte){
        cmdBuilder.commande = "CARTE_PREF";
        cmdBuilder.arguments[0] = idCarte;
        traiterCommande(cmdBuilder);
    }
    public void modifierImageProfil(String idImage){
        cmdBuilder.commande = "IMAGE_PROFIL";
        cmdBuilder.arguments[0] = idImage;
        traiterCommande(cmdBuilder);
    }
    
    public void connexionClient(String idClient, String mdpClient){
        cmdBuilder.commande = "CONNEXION_CLIENT";
        cmdBuilder.arguments[0] = idClient;
        cmdBuilder.arguments[1] = mdpClient;
        traiterCommande(cmdBuilder);
    }
    public void deconnexionClient(){
        cmdBuilder.commande = "DECONNEXION_CLIENT";
        traiterCommande(cmdBuilder);
    }

    public int getFreeIdCarte() throws IOException{
        // Envoie requête
        String request = "GET_FREE_ID_CARTE\n";
        System.out.printf("Requête : %s", request);
        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande get free id envoyée");


        int idFreeCarte = Integer.parseInt(getArgServ());

        return idFreeCarte;
    }
    public Client getClient(String idClient){
        String cmd = "GET_CLIENT";
        String[] args = {idClient};
        envoyerCommandeArguments(cmd, args);

        // Récupération client
        Client clientRec = new Client();
        clientRec.idJoueur = Integer.parseInt(getArgServ());
        clientRec.nom = getArgServ();
        clientRec.estBot = getArgServ();
        clientRec.idCartePref = Integer.parseInt(getArgServ());
        clientRec.idImageProfil = Integer.parseInt(getArgServ());

        return clientRec;
    }
    public Carte getCarte(String idCarte){
        String cmd = "GET_CARTE";
        String[] args = {idCarte};
        envoyerCommandeArguments(cmd, args);

        // Récupération carte
        Carte carteRec = new Carte();
        carteRec.idCarte = Integer.parseInt(getArgServ());
        carteRec.titre = getArgServ();
        carteRec.atq = Integer.parseInt(getArgServ());
        carteRec.description = getArgServ();
        carteRec.pv = Integer.parseInt(getArgServ());
        carteRec.rarete = getArgServ();
        carteRec.idImage = Integer.parseInt(getArgServ());

        return carteRec;
    }
    public ArrayList<Client> getActiveClient(){
        String cmd = "GET_ID_ACTIVE_CLIENT";
        String[] args = {};
        envoyerCommandeArguments(cmd, args);

        // Récupération du nombre et des id des client connectés au serveur
        int nbrActiveClient = Integer.parseInt(getArgServ());
        String[] listIdActiveClient = new String[nbrActiveClient];
        for(int i = 0; i < nbrActiveClient; i++){
            listIdActiveClient[i] = getArgServ();
        }

        // Récupération de leurs infos
        ArrayList<Client> listActiveClient = new ArrayList<Client>();
        for(int i = 0; i<nbrActiveClient; i++){
            Client newClient = getClient(listIdActiveClient[i]);
            listActiveClient.add(newClient);
        }

        return listActiveClient;
    }
    public ArrayList<Carte> recupererMain(String idClient){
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
        ArrayList<Carte> mainClient = new ArrayList<Carte>();
        for(int i = 0; i<nbrCarteDansMain; i++){
            Carte newCarte = getCarte(listIdCarteDansMain[i]);
            mainClient.add(newCarte);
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

    public void reponseDemandeEchange(String idClientDistant, String reponseDemande){
        cmdBuilder.commande = "REPONSE_DEMANDE_ECHANGE";
        cmdBuilder.arguments[0] = idClientDistant;
        cmdBuilder.arguments[1] = reponseDemande;
        traiterCommande(cmdBuilder);
    }


    public void autreCommande(String message){
        cmdBuilder.commande = message;
        traiterCommande(cmdBuilder);
    }

    
    private void creerThreads(){
        try{
          socketIn = socket.getInputStream();
          socketOut = socket.getOutputStream();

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
            String response = "";
            while (connectedToServeur) {
                // On lit une ligne simple du serveur
                response = readLine();
                
                if (response == null) break;

                if (response.equalsIgnoreCase("RETURN ID")) {
                    Id = Integer.parseInt(readLine());
                    continue;
                }

                if (response.equalsIgnoreCase("RETURN ID IMAGE")) {
                    recupererImagesManquantes();
                    System.out.print("> ");
                    continue;
                }

                if (response.equalsIgnoreCase("RECUP IMAGE ORIGINALE")) {
                    recevoirImage(true);
                    System.out.print("> ");
                    continue;
                }
                if (response.equalsIgnoreCase("RECUP IMAGE PERSONNALISEE")) {
                    recevoirImage(false);
                    System.out.print("> ");
                    continue;
                }
                if (response.equalsIgnoreCase("OK CREER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte créée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR CREER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte non créée";
                    continue;
                }
                if (response.equalsIgnoreCase("OK COMBATTRE_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Combat terminé";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR COMBATTRE_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Le combat a rencontré une erreur";
                    continue;
                }
                if (response.equalsIgnoreCase("OK DEBLOQUER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte débloquée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR DEBLOQUER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte non débloquée";
                    continue;
                }
                if (response.equalsIgnoreCase("DEMANDE ECHANGER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Demande d'un echange de carte";
                    recevoirDemandeEchangerCarte();
                    continue;
                }
                if (response.equalsIgnoreCase("ACCEPTER ECHANGER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = readLine();
                    continue;
                }
                if (response.equalsIgnoreCase("REFUSER ECHANGER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = readLine();
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR ECHANGER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = readLine();
                    continue;
                }
                if (response.equalsIgnoreCase("OK SUPPRIMER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte supprimée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR SUPPRIMER_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte non supprimée";
                    continue;
                }
                if (response.equalsIgnoreCase("OK AJOUTER_MAIN")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte ajoutée à la main";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR AJOUTER_MAIN")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte non ajoutée à la main";
                    continue;
                }
                if (response.equalsIgnoreCase("OK RETIRER_MAIN")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte retirée de la main";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR RETIRER_MAIN")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte non retirée de la main";
                    continue;
                }
                if (response.equalsIgnoreCase("OK INSCRIPTION_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Inscription réussie du client";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR INSCRIPTION_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = readLine();
                    continue;
                }
                if (response.equalsIgnoreCase("OK NOM_CLIENT")) {
                    recevoirNom();
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Nom du client modifiée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR NOM_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Problème modification Nom du client";
                    continue;
                }
                if (response.equalsIgnoreCase("OK CARTE_PREF")) {
                    recevoirCartePref();
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte pref du client modifiée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR CARTE_PREF")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Problème modification Carte Pref du client";
                    continue;
                }
                if (response.equalsIgnoreCase("OK IMAGE_PROFIL")) {
                    recevoirImageProfil();
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Image profil du client modifiée";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR IMAGE_PROFIL")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Problème modification Image profil du client";
                    continue;
                }
                if (response.equalsIgnoreCase("OK CONNEXION_CLIENT")) {
                    recevoirConnexion();
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Connexion réussie du client";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR CONNEXION_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Connexion non réussie du client";
                    continue;
                }
                if (response.equalsIgnoreCase("OK DECONNEXION_CLIENT")) {
                    recevoirDeconnexion();
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Deconnexion réussie du client";
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR DECONNEXION_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Deconnexion non réussie du client";
                    continue;
                }

                if (response.equalsIgnoreCase("RETURN GET_FREE_ID_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Free id Carte reçu";
                    setArgServ(readLine());
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR GET_FREE_ID_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Erreur Free id Carte";
                    setArgServ(readLine());
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN GET_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Client reçu";
                    for(int i = 0; i < 5; i++){
                        setArgServ(readLine());
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR GET_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Erreur Client";
                    for(int i = 0; i < 5; i++){
                        setArgServ("0");
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN GET_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Carte reçu";
                    for(int i = 0; i < 7; i++){
                        setArgServ(readLine());
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("ERREUR GET_CARTE")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Erreur Carte";
                    for(int i = 0; i < 7; i++){
                        setArgServ("0");
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN GET_ID_ACTIVE_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Id Active Client reçu";
                    String nbrIdActiveClient = readLine();
                    setArgServ(nbrIdActiveClient);
                    for(int i = 0; i < Integer.parseInt(nbrIdActiveClient); i++){
                        setArgServ(readLine());
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN GET_ID_MAIN_CLIENT")) {
                    retourServeur.typeMessage = response;
                    retourServeur.message = "Id Main Client reçu";
                    String nbrIdCarteDansMain = readLine();
                    setArgServ(nbrIdCarteDansMain);
                    for(int i = 0; i < Integer.parseInt(nbrIdCarteDansMain); i++){
                        setArgServ(readLine());
                    }
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN NBR_ACTION_CLIENT")) {
                    setArgServ(readLine());
                    continue;
                }
                if (response.equalsIgnoreCase("RETURN ACTION")) {
                    String typeAction = readLine();
                    // Pour chaque action
                    setArgServ(typeAction); // Envoie le type de l'action
                    setArgServ(readLine()); // Envoie le timestamp
                    if(typeAction.equals("CREER_CARTE") || typeAction.equals("DEBLOQUER_CARTE") || typeAction.equals("SUPPRIMER_CARTE")){
                        setArgServ(readLine()); // Nom Carte
                        setArgServ(readLine()); // Id Carte
                    }
                    if(typeAction.equals("COMBATTRE_CARTE")){
                        setArgServ(readLine()); // Est client gagnant
                        setArgServ(readLine()); // idClient2
                        setArgServ(readLine()); // nomClient2
                        setArgServ(readLine()); // idCarteVolee
                        setArgServ(readLine()); // nomCarteVolee
                    }
                    if(typeAction.equals("ECHANGER_CARTE")){
                        setArgServ(readLine()); // idClient2
                        setArgServ(readLine()); // nomClient2
                        setArgServ(readLine()); // idCarteEchangee
                        setArgServ(readLine()); // nomCarteEchangee
                        setArgServ(readLine()); // idCarteRecu
                        setArgServ(readLine()); // nomCarteRecu
                    }
                    continue;
                }
                

                System.out.println("\n[Serveur] " + response);
                System.out.print("> ");
                

                if (response.contains("Connexion refusée")) {
                    seDeconnecter();
                    return;
                }
            }

            System.out.println("\nConnexion au serveur perdue.");
            seDeconnecter();
            return;

        } catch (IOException e) {
            if (connectedToServeur) System.out.println("\nConnexion au serveur perdue.");
        } finally {
            if (connectedToServeur) seDeconnecter();
        }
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
    // Thread d'envoi
    // -------------------------
    private void envoyerMessages() {
        try {
            while (connectedToServeur) {
                // Pause pour éviter que le processus boucle trop vite
                if (cmd.commande.isEmpty()) {
                    // Affichage test du retour serveur
                    // Si le serveur à fait un retour
                    if(!retourServeur.typeMessage.equals("") || !retourServeur.message.equals("")){
                        System.out.println(retourServeur.typeMessage + " : " + retourServeur.message);
                        retourServeur.typeMessage = "";
                        retourServeur.message = "";
                        System.out.print("> ");
                    }

                    try { Thread.sleep(10); } catch (InterruptedException e) { break; }
                    continue;
                }


                // Afficher ID
                if(Id == 0){
                    socketOut.write(("GET ID\n").getBytes("UTF-8"));
                    socketOut.flush();
                }
                
                if (cmd.commande == null || cmd.commande.equalsIgnoreCase("QUIT")) {
                    System.out.println("Fermeture du client...");
                    nettoyerCommande();
                    seDeconnecter();
                    break;
                }
                
                if (cmd.commande.equalsIgnoreCase("IMAGE")) {
                    // on passe socket et console, on récupère OutputStream à l'intérieur
                    envoyerImage(Integer.parseInt(cmd.arguments[0]), cmd.arguments[1]);
                    nettoyerCommande();
                    System.out.print("> ");
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("RECUP IMAGE")) {
                    envoyerDemandeIdImage();
                    nettoyerCommande();
                    System.out.print("> ");
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("CREER_CARTE")) {
                    // Si c'est une nouvelle image est utilisé que celles du jeu (id > 50)
                    // Et que le nom de l'image n'est pas None (pour les Test)
                    if(Integer.parseInt(cmd.arguments[4]) > 50 && !cmd.arguments[5].equalsIgnoreCase("./images_a_envoyer/none")){
                        envoyerImage(Integer.parseInt(cmd.arguments[4]), cmd.arguments[5]); // Envoyer l'image à la BDD
                    }
                    
                    envoyerDemandeCreerCarte();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("COMBATTRE_CARTE")) {
                    envoyerDemandeCombattreCarte();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("DEBLOQUER_CARTE")) {
                    envoyerDemandeDebloquerCarte();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("ECHANGER_CARTE")) {
                    envoyerDemandeEchangerCarte();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("SUPPRIMER_CARTE")) {
                    envoyerDemandeSupprimerCarte();
                    nettoyerCommande();
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("AJOUTER_MAIN")) {
                    envoyerDemandeAjouterMain();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("RETIRER_MAIN")) {
                    envoyerDemandeRetirerMain();
                    nettoyerCommande();
                    continue;
                }
                
                if (cmd.commande.equalsIgnoreCase("INSCRIPTION_CLIENT")) {
                    envoyerDemandeInscriptionClient();
                    nettoyerCommande();
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("NOM_CLIENT")) {
                    envoyerDemandeModifierNom();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("CARTE_PREF")) {
                    envoyerDemandeModifierCartePref();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("IMAGE_PROFIL")) {
                    envoyerDemandeModifierImageProfil();
                    nettoyerCommande();
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("CONNEXION_CLIENT")) {
                    envoyerDemandeConnexionClient();
                    nettoyerCommande();
                    continue;
                }
                if (cmd.commande.equalsIgnoreCase("DECONNEXION_CLIENT")) {
                    envoyerDemandeDeconnexionClient();
                    nettoyerCommande();
                    continue;
                }

                if (cmd.commande.equalsIgnoreCase("REPONSE_DEMANDE_ECHANGE")) {
                    envoyerReponseDemandeEchangerCarte();
                    nettoyerCommande();
                    continue;
                }
                
                // Arrête l'exécution du thread si déconnecté 
                // avant envoie de message pour éviter l'erreur
                if (connectedToServeur == false) break;

                
                socketOut.write((cmd.commande + "\n").getBytes("UTF-8"));
                nettoyerCommande();
                socketOut.flush();
            }
        } catch (IOException e) {
            if (connectedToServeur) // éviter spam après fermeture
                System.out.println("Erreur lors de la communication : " + e.getMessage());
        }
    }
    
    // -------------------------
    // Envoie une image au serveur
    // -------------------------
    private void envoyerImage(int idImage, String pathImage) {
        try {
            System.out.println("Image à envoyée : ID: " + idImage + " path : " + cmd.arguments[1]);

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

    private void envoyerDemandeIdImage() throws IOException{
        String request = "GET ID IMAGE\n";
        socketOut.write(request.getBytes("UTF-8"));
    }

    private void recupererImagesManquantes() throws IOException{
        // -- Récupérer tous les id image du client --
        File dossier = new File(cmd.arguments[0]); // Dossier Originale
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

            dossier = new File(cmd.arguments[1]); // Dossier Personnalisee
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
                folder = cmd.arguments[0]; // Vers Dossier Originale
            }
            else{folder = cmd.arguments[1];} // Vers Dossier Personnalisee
            
            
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

    private void envoyerDemandeCreerCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<8; k++){
            if(k != 5){ // Ne pas envoyer l'emplacement de la carte
                request += cmd.arguments[k] + "\n";
                System.out.print(" " + cmd.arguments[k]);
            }
        }
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Creer Carte envoyée");
    }
    private void envoyerDemandeCombattreCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Combattre Carte envoyée");
    }
    private void envoyerDemandeDebloquerCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Debloquer Carte envoyée");
    }
    private void envoyerDemandeEchangerCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<3; k++){
            request += cmd.arguments[k] + "\n";
            System.out.print(" " + cmd.arguments[k]);
        }
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Echanger Carte envoyée");
    }
    private void envoyerDemandeSupprimerCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Supprimer Carte envoyée");
    }

    private void envoyerDemandeAjouterMain() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Ajouter Main envoyée");
    }
    private void envoyerDemandeRetirerMain() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Retirer Main envoyée");
    }

    private void envoyerDemandeInscriptionClient() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<4; k++){
            request += cmd.arguments[k] + "\n";
            System.out.print(" " + cmd.arguments[k]);
        }
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Inscription Client envoyée");
    }

    private void envoyerDemandeModifierNom() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Modifier Nom envoyée");
    }
    private void envoyerDemandeModifierCartePref() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Modifier Carte Pref envoyée");
    }
    private void envoyerDemandeModifierImageProfil() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        request += cmd.arguments[0] + "\n";
        System.out.print(" " + cmd.arguments[0]);
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Modifier Image Profil envoyée");
    }

    private void envoyerDemandeConnexionClient() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<2; k++){
            request += cmd.arguments[k] + "\n";
            System.out.print(" " + cmd.arguments[k]);
        }
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Connexion Client envoyée");
    }
    private void envoyerDemandeDeconnexionClient() throws IOException{
        String request = cmd.commande + "\n";

        System.out.printf("Requête : %s", request);

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Demande Deconnexion Client envoyée");
    }
    private void envoyerReponseDemandeEchangerCarte() throws IOException{
        String request = cmd.commande + "\n";

        System.out.print("Requête : ");
        for(int k = 0; k<2; k++){
            request += cmd.arguments[k] + "\n";
            System.out.print(" " + cmd.arguments[k]);
        }
        System.out.print("\n");

        socketOut.write(request.getBytes("UTF-8"));
        socketOut.flush();
        System.out.println("Reponse Echanger Carte envoyée");
    }

    private void recevoirDemandeEchangerCarte() throws IOException{
        DemandeEchange demandeEchange = new DemandeEchange();
        demandeEchange.idClientDistant = readLine();

        listDemandeEchange.add(demandeEchange);
    }
    private void recevoirNom() throws IOException{
        this.nom = readLine();
    }
    private void recevoirCartePref() throws IOException{
        this.cartePref = Integer.parseInt(readLine());
    }
    private void recevoirImageProfil() throws IOException{
        this.imageProfil = Integer.parseInt(readLine());
    }
    private void recevoirConnexion() throws IOException{
        this.Id = Integer.parseInt(readLine());
        this.nom = readLine();
        this.identifiant = readLine();
        this.mdp = readLine();
        this.estBot = readLine();
        this.cartePref = Integer.parseInt(readLine());
        this.imageProfil = Integer.parseInt(readLine());
        this.connectedToAccount = Boolean.parseBoolean(readLine());
    }
    private void recevoirDeconnexion() throws IOException{
        this.Id = Integer.parseInt(readLine());
        this.nom = "none";
        this.identifiant = "none";
        this.mdp = "none";
        this.estBot = "none";
        this.cartePref = 0;
        this.imageProfil = 0;
        this.connectedToAccount = false;
    }
}

