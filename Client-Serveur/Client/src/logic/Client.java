package logic;

import java.util.ArrayList;
import java.util.HashMap;
import echange.ConsulterEchange;
import echange.MessageEchange;
import echange.ProposerEchange;
import echange.ResultatEchange;
import echange.MenuEchange;
import combat.Combat;
import combat.MenuCombat;
import combat.ResultatCombat;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import view.Carte;
import classesPrincipales.Rarete;
import view.BottomNavBarre;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.io.File;
import logic.RetourServeur;
import javafx.application.Platform;

public class Client {
	
	private int id;
	private String identifiant;
	private String motDePasse;
	private String nomUtilisateur;
	private boolean estBot;
	
	ObservableList<Carte> collection = FXCollections.observableArrayList();
	ObservableList<Carte> mainDuJoueur = FXCollections.observableArrayList();
    private int carteDuJourRecu = 0;
    
    private HashMap<String, Image> cache = new HashMap<String, Image>();
    private int photoDeProfil;
    private int cartePrefere;
    
    private Carte CarteDuJour;
    private BottomNavBarre currentNavBarre;
    
    private ObservableList<Client> propositionCombat = FXCollections.observableArrayList();
    private ObservableList<MessageEchange> propositionEchange = FXCollections.observableArrayList();
    
    private ProposerEchange enEchange;
	private MenuEchange menuEchange;
    private boolean enAttenteEchange = false;
    
    private MenuCombat menuCombat;
    private boolean enAttenteCombat = false;
    
    private Combat combat;
    private boolean enCombat = false;

	private boolean isInMenuCombat;
	private boolean isInMenuEchange;



	MediaPlayer mediaPlayer;
	private boolean musiqueActive = true;   
	private double musiqueVolume = 0.5;    

    private Serveur serveur;

    // --- Parameterized Constructor ---
	/**
	 * Constructor for the Client class with parameters.
	 * Initializes the client with user details, connects to the database to retrieve the collection,
	 * and starts the background music.
	 * @param id The unique identifier for the client.
	 * @param identifiant The username/login ID.
	 * @param motDePasse The password.
	 * @param nomUtilisateur The display name of the user.
	 * @param estBot Boolean indicating if the client is a bot.
	 * @param pdp The profile picture ID.
	 * @param carteP The preferred card ID.
	 * @param client1 Boolean flag for client distinction (primary vs secondary).
	 * @param s The server instance associated with this client.
	 */
	public Client(int id, String identifiant, String motDePasse, String nomUtilisateur,boolean estBot,int pdp,int carteP,boolean client1,Serveur s)
	{
		serveur = s;

		this.id = id;
		this.identifiant=identifiant;
		this.motDePasse=motDePasse;
		this.nomUtilisateur= nomUtilisateur;
		RequetesBaseDeDonnees bdd = new RequetesBaseDeDonnees();
		
		if(id !=0)
		{
			String path = new File("bin/music/music.wav").toURI().toString();
			Media media = new Media(path);
			mediaPlayer = new MediaPlayer(media);
			mediaPlayer.play();

			mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
			mediaPlayer.setVolume(0.5);   // base volume 50%
			mediaPlayer.play();           // starts automatically
		}

		this.collection = bdd.reconstituerCollectionJoueur(this,id);
		RequetesBaseDeDonnees infosCarte = new RequetesBaseDeDonnees();
		this.mainDuJoueur= infosCarte.reconstituerMainJoueur(this.collection,this);
		

		photoDeProfil = pdp;
    	cartePrefere = carteP;
		
		this.estBot = estBot;

	}
	
    // --- Empty Constructor ---
	/**
	 * Default constructor for the Client class.
	 * Initializes a client with default values (ID 0, empty name, not a bot).
	 */
    public Client() {
        this.id = 0;
        this.nomUtilisateur = "";
		this.estBot = false;
		this.cartePrefere = -1;
		this.photoDeProfil = -1;
    }
    
	/**
	 * Adds a card to the client's collection and updates the hand if applicable.
	 * If a card with the same ID already exists, the method returns.
	 * It also updates the server about the new hand composition.
	 * @param c The card to be added.
	 */
    public void obtientUneCarte(Carte c) {

		if(currentNavBarre != null) {
			currentNavBarre.activerBoutonCombat();
			currentNavBarre.activerBoutonEchange();
		}
    	
		for(Carte cTmp : collection)
		{
			if (c.getId()==cTmp.getId())
				return;
		}
		collection.set(c.getId()-1, c);
		int tabOrdre[]= {2,3,1,4,0};
		for(int k=0;k<5;k++)
		{
			if(mainDuJoueur.get(tabOrdre[k]).getRarete()==Rarete.AUCUNE)
			{
				mainDuJoueur.set(
						tabOrdre[k],
						new Carte(
							c.getTitre(),
							c.getPv(),
							c.getAtk(),
							c.getCheminImage(),
							c.getRarete(),
							c.getDescription(),
							c.getTailleCarte(),
							true,
							true,
							c.getId(),
							this
						)
					);
				serveur.ajouterMain(""+c.getId());
				collection.get(c.getId()-1).setEstDansMain(true);
				mainDuJoueur.get(tabOrdre[k]).retournerCarte();
				
				break;
			}
		}
    }
    
	/**
	 * Adds a card to the collection when it falls outside the standard collection range.
	 * Used for cards that are added dynamically to the end of the list.
	 * Updates the player's hand and notifies the server.
	 * @param c The card to be added.
	 */
    public void obtientUneCarteHorsCollection(Carte c) {

		if(currentNavBarre != null) {
			currentNavBarre.activerBoutonCombat();
			currentNavBarre.activerBoutonEchange();
		}

		collection.add(c);
		int tabOrdre[]= {2,3,1,4,0};
		for(int k=0;k<5;k++)
		{
			if(mainDuJoueur.get(tabOrdre[k]).getRarete()==Rarete.AUCUNE)
			{
				mainDuJoueur.set(
						tabOrdre[k],
						new Carte(
							c.getTitre(),
							c.getPv(),
							c.getAtk(),
							c.getCheminImage(),
							c.getRarete(),
							c.getDescription(),
							c.getTailleCarte(),
							true,
							true,
							c.getId(),
							this
						)
					);
				collection.get(collection.size()-1).setEstDansMain(true);
				mainDuJoueur.get(tabOrdre[k]).retournerCarte();
				serveur.ajouterMain(""+c.getId());
				break;
			}
		}
    }
    
	/**
	 * Removes a card that is outside the standard collection logic.
	 * Updates the hand by removing the card and potentially filling the slot with another available card.
	 * Updates the UI buttons based on hand validity.
	 * @param cc The card to be removed.
	 */
    public void suppresionCarteHorsCollection(Carte cc) {
		collection.removeIf(carte -> carte.getId() == cc.getId());

		for(int k=0; k<5;k++)
		{
			if(mainDuJoueur.get(k).getId()== cc.getId())
			{
				serveur.retirerMain(""+cc.getId());
				for(Carte c : collection)
				{
					if(c.getRarete()!=Rarete.AUCUNE)
					{
						if(!c.getEstDansMain())
						{
							c.setEstDansMain(true);
							serveur.ajouterMain(""+c.getId());
							mainDuJoueur.set(k,c);
							break;
						}
					}
				}
				if(mainDuJoueur.get(k).getId()== cc.getId())
				{
					mainDuJoueur.set(k,new Carte(50,true));
					if(currentNavBarre != null) {
						currentNavBarre.desactiverBoutonCombat();
    					currentNavBarre.desactiverBoutonEchange();
					}
					reorganiserLaMainDuJoueur(mainDuJoueur);
				}
			}
		}
		for(int k=0; k<5;k++)
		{
			if(mainDuJoueur.get(k).getRarete()!=Rarete.AUCUNE)
			{
				currentNavBarre.activerBoutonCombat();
				currentNavBarre.activerBoutonEchange();
			}
		}
    }
    
	/**
	 * Removes a card from the main collection by ID.
	 * Replaces the card in the collection with a placeholder and updates the player's hand.
	 * Manages the activation state of combat and exchange buttons.
	 * @param carteId The ID of the card to remove.
	 */
    public void suppressionCarteCollection(int carteId) {
		serveur.retirerMain(""+carteId);
		for(int k = 0; k<collection.size();k++)
		{
			if(collection.get(k).getRarete()!=Rarete.AUCUNE)
			{
				if(collection.get(k).getId()==carteId)
				{
					collection.set(k, new Carte(50,false));
				}
			}
		}
		for(int k=0; k<5;k++)
		{
			if(mainDuJoueur.get(k).getId()== carteId)
			{
				for(Carte c : collection)
				{
					if(c.getRarete()!=Rarete.AUCUNE)
					{
						if(!c.getEstDansMain())
						{
							c.setEstDansMain(true);
							serveur.ajouterMain(""+c.getId());
							mainDuJoueur.set(k,c);				
							break;
						}
					}
				}
				if(mainDuJoueur.get(k).getId()== carteId)
				{
					mainDuJoueur.set(k,new Carte(50,true));
					if(currentNavBarre != null) {
						currentNavBarre.desactiverBoutonCombat();
						currentNavBarre.desactiverBoutonEchange();
					}

					reorganiserLaMainDuJoueur(mainDuJoueur);
				}
			}
		}
		for(int k=0; k<5;k++)
		{
			if(mainDuJoueur.get(k).getRarete()!=Rarete.AUCUNE)
			{
				currentNavBarre.activerBoutonCombat();
				currentNavBarre.activerBoutonEchange();
			}
		}
    }
    
	/**
	 * Reorganizes the player's hand based on a specific visual order.
	 * Static utility method to sort cards into the correct slots (e.g., center, left, right).
	 * @param listeAreorganiser The observable list of cards representing the hand to be reorganized.
	 */
    public static void reorganiserLaMainDuJoueur(ObservableList<Carte> listeAreorganiser){
    		ArrayList<Carte> tmpListe = new ArrayList<Carte>();
    		for(int k=0;k<5;k++)
    		{
    			tmpListe.add(new Carte(50,true));
    		}
    		
    		int tabOrdre[]= {2,3,1,4,0};
    		int acc = 0;
    		
    		for(int k=0;k<5;k++)
    		{
    			if(listeAreorganiser.get(k).getRarete()!=Rarete.AUCUNE)
    			{
    				tmpListe.set(tabOrdre[acc], listeAreorganiser.get(k));
    				acc++;
    			}
    		}
    		listeAreorganiser.setAll(tmpListe);
    }
    
	/**
	 * Initiates a combat session with another client.
	 * Sets up the combat scene and transitions the UI.
	 * @param idClientAffronter The ID of the opponent client.
	 * @param quiCommence Integer indicating which player starts the turn.
	 */
    public void lancerCombat(int idClientAffronter,int quiCommence){
		Client clientAffronter = serveur.getClient(""+idClientAffronter);
	    	Combat c = new Combat(menuCombat.getPrimaryStage(), this,clientAffronter,quiCommence);
		Platform.runLater(() -> {
	    	menuCombat.getPrimaryStage().setScene(c.getSceneCombat());
		});
		enAttenteCombat = false;
	    enCombat = true;
    }
	
	/**
	 * Handles the end of a combat where the player won.
	 * Transitions the UI to the result screen.
	 * @param carteGagnee The ID of the card won in the combat.
	 * @param clientDeconnecte Boolean indicating if the opponent disconnected.
	 */
    public void resultatCombatGagne(int carteGagnee,boolean clientDeconnecte){
    		ResultatCombat rc = new ResultatCombat(combat.getPrimaryStage(),this,carteGagnee,true,clientDeconnecte);
		Platform.runLater(() -> {
    		combat.getPrimaryStage().setScene(rc.getSceneResCombat());
		});
	    	enCombat = false;
	}
    
    
	/**
	 * Opens the exchange proposal interface.
	 * @param primaryStage The main stage of the application.
	 * @param clientPourEchanger The client with whom to propose an exchange.
	 */
    public void lancerPropositionEchange(Stage primaryStage,Client clientPourEchanger){
    		ProposerEchange enEchange = new ProposerEchange(primaryStage,this,clientPourEchanger);
    		primaryStage.setScene(enEchange.getSceneEchange());
    }
    
	/**
	 * Opens the interface to consult a received exchange proposal.
	 * @param primaryStage The main stage of the application.
	 * @param clientPrincipal The current client instance.
	 * @param me The message object containing exchange details.
	 */
    public void consulterEchange(Stage primaryStage,Client clientPrincipal,MessageEchange me){
    		ConsulterEchange ce = new ConsulterEchange(primaryStage,clientPrincipal,me);
    		primaryStage.setScene(ce.getSceneConsulterEchange());
    }
    
	/**
	 * Displays the result of an exchange transaction.
	 * Updates the UI state to reflect the outcome.
	 * @param echangeAccepte True if the exchange was accepted.
	 * @param erreurCarteInexistante True if an error occurred due to missing cards.
	 * @param clientDeconnecte True if the other client disconnected.
	 */
    public void resultatEchange( boolean echangeAccepte,boolean erreurCarteInexistante,boolean clientDeconnecte){
    	enAttenteEchange = false;
    	ResultatEchange re = new ResultatEchange(enEchange.getPrimaryStage(),this,enEchange.getIdCarteClient1(),
		enEchange.getIdCarteClient2(),echangeAccepte,erreurCarteInexistante,clientDeconnecte);
		Platform.runLater(() -> {
			enEchange.getPrimaryStage().setScene(re.getSceneResEchange());
		});
    }
    
    
	/**
	 * Handles logic when the other player disconnects while in an exchange context.
	 * Updates lists and redirects the UI based on the current state (menu or active exchange).
	 * @param idClientDeconnecte The ID of the disconnected client.
	 */
    public void enAttenteEchangeJoueurQuiSeDeconnecte(int idClientDeconnecte){
		supprimerDansListeEchange(idClientDeconnecte);
		if(isInMenuEchange)
		{
			if(menuEchange!=null)
			{
				Platform.runLater(() -> {
					menuEchange.choisirUnJoueurPourEchanger();

				});
			}
		}else{
			if(!enAttenteEchange)
			{
				return;
			}else
			{
				if(enEchange.getIdClient2()==idClientDeconnecte)
				{
					ResultatEchange re = new ResultatEchange(enEchange.getPrimaryStage(),this,enEchange.getIdCarteClient1(),
					enEchange.getIdCarteClient2(),false,false,true);
					Platform.runLater(() -> {
						enEchange.getPrimaryStage().setScene(re.getSceneResEchange());
					});
					enAttenteEchange = false;
				}
			}
		}
		
    }
    
	/**
	 * Notifies the exchange object that the second player is currently consulting the offer.
	 */
    public void client2ConsulteEchange(){
    	enEchange.joueur2ConsulteEchange();
    }
    
    
	/**
	 * Handles logic when the other player disconnects while in a combat context.
	 * Manages state cleanup and determines the winner if the match was active.
	 * @param idClientDeconnecte The ID of the disconnected client.
	 */
    public void enAttenteCombatJoueurQuiSeDeconnecte(int idClientDeconnecte){
		supprimerDansListeCombat(idClientDeconnecte);
		if(isInMenuCombat && !enAttenteCombat)
		{
			if(menuCombat!=null)
			{
				Platform.runLater(() -> {
					menuCombat.choisirUnJoueurACombattre();
				});
			}
		}else
		{
			if(!enAttenteCombat)
			{
				if(!enCombat)
				{
					return;
				}
			}else
			{
				if(menuCombat.getIdClientenAttente()==idClientDeconnecte)
				{
					Platform.runLater(() -> {
						menuCombat.leClient2ARefuseCombat(true);
					});
					enAttenteCombat = false;
					return;
				}
			}
			
			if(!enCombat)
			{
				return;
			}else
			{
				if(combat.getClientSecondaire().getId()==idClientDeconnecte)
				{
					int newCarte = combat.quelleCartePerdu(true,false);
					resultatCombatGagne(newCarte,true);

					Client clientSecondaire = combat.getClientSecondaire();
					Stage primaryStage = combat.getPrimaryStage();
					
					int quiACommence = combat.getQuiCommence();
					String idClientDemandeur;
					String idClientAccepteur;
					String demandeurAGagnee;
					if(quiACommence == 1)
					{
						idClientDemandeur = ""+clientSecondaire.getId();
						idClientAccepteur = ""+id;
						demandeurAGagnee = "false";

					}else
					{
						idClientDemandeur = ""+id;
						idClientAccepteur = ""+clientSecondaire.getId();
						demandeurAGagnee = "true";
					}
					ResultatCombat rc = new ResultatCombat(primaryStage,this,newCarte,true,false);
					Platform.runLater(() -> {
						primaryStage.setScene(rc.getSceneResCombat());
					});
					enCombat = false;

					serveur.envoyerResultatCombattreCarte(idClientDemandeur,idClientAccepteur,demandeurAGagnee,""+newCarte);
				}	
			}
		}
    }
    
	/**
	 * Updates the UI when the second client refuses the combat proposal.
	 */
    public void client2RefusePropositionCombat() {
		if(enAttenteCombat)
		{
			Platform.runLater(() -> {
				menuCombat.leClient2ARefuseCombat(false);
			});	
			enAttenteCombat = false;
		}
    }
    
	/**
	 * Executes an attack action initiated by the second client (opponent).
	 * Delegates the action to the active Combat instance.
	 * @param idCarteClient2 The ID of the opponent's card attacking.
	 * @param idCarteClient1 The ID of the player's card being attacked.
	 * @param degats The amount of damage dealt.
	 */
    public void client2LanceAttaque(int idCarteClient2, int idCarteClient1,int degats)
    {	

		if(enCombat)
		{
			combat.phaseClient2Attaque(idCarteClient2, idCarteClient1, degats);
		}

    }


	/**
	 * Refresh lists when a new distant client connects.
	 * Updates the combat or exchange selection menus if they are active.
	 */
	public void nouvelleConnexionClientDistant()
	{
		if(isInMenuCombat)
		{
			if(menuCombat!=null)
			{
				Platform.runLater(() -> {
					menuCombat.choisirUnJoueurACombattre();
				});
			}
		}
		if(isInMenuEchange)
		{
			if(menuEchange!=null)
			{
				Platform.runLater(() -> {
					menuEchange.choisirUnJoueurPourEchanger();

				});
			}
		}
	}
    
    

    // --- Getters ---

	/**
	 * Gets the client's ID.
	 * @return The ID of the client.
	 */
    public int getId() {
        return id;
    }

	/**
	 * Gets the client's identifier (username/login).
	 * @return The identifier string.
	 */
    public String getIdentifiant() {
        return identifiant;
    }

	/**
	 * Gets the client's password.
	 * @return The password string.
	 */
    public String getMotDePasse(){
        return motDePasse;
    }

	/**
	 * Gets the client's display name.
	 * @return The user name.
	 */
    public String getNomUtilisateur() {
        return nomUtilisateur;
    }
    
	/**
	 * Checks if the client is a bot.
	 * @return True if bot, false otherwise.
	 */
    public boolean getEstBot()
    {
    		return estBot;
    }

	/**
	 * Gets the client's card collection.
	 * @return An ObservableList of cards.
	 */
    public ObservableList<Carte> getCollection() {
        return collection;
    }
    
	/**
	 * Gets the ID of the received daily card.
	 * @return The card ID.
	 */
    public int getCarteDuJourRecu(){
    	return this.carteDuJourRecu;
    }
    
	/**
	 * Gets the daily card object.
	 * @return The Carte object.
	 */
    public Carte getCarteDuJour(){
    	return this.CarteDuJour;
    }
    
	/**
	 * Gets the client's current hand.
	 * @return An ObservableList of cards in hand.
	 */
    public ObservableList<Carte> getMainJoueur()
    {
    	return this.mainDuJoueur;
    }
    
	/**
	 * Gets the cache of images.
	 * @return A HashMap linking strings to Image objects.
	 */
    public HashMap<String,Image> getListeImages() {
    		return this.cache;
    }
    
	/**
	 * Gets the profile picture ID.
	 * @return The profile picture ID.
	 */
    public int getPdp(){
    	return photoDeProfil;
    }
	/**
	 * Gets the preferred card ID.
	 * @return The preferred card ID.
	 */
    public int getCartePrefere(){
        return cartePrefere;
    }

	/**
	 * Gets the media player instance.
	 * @return The MediaPlayer object.
	 */
	public MediaPlayer getMediaPlayer()
	{
		return mediaPlayer;
	}

	/**
	 * Checks if music is currently active.
	 * @return True if music is on, false otherwise.
	 */
	public boolean isMusiqueActive() {
   		return musiqueActive;
	}

	/**
	 * Sets the music active state.
	 * @param active Boolean to turn music on or off.
	 */
	public void setMusiqueActive(boolean active) {
		this.musiqueActive = active;
	}

	/**
	 * Gets the current music volume.
	 * @return The volume level (0.0 to 1.0).
	 */
	public double getMusiqueVolume() {
		return musiqueVolume;
	}

	/**
	 * Sets the music volume.
	 * @param volume The new volume level.
	 */
	public void setMusiqueVolume(double volume) {
		this.musiqueVolume = volume;
	}

	/**
	 * Checks if the client is currently in combat.
	 * @return True if in combat, false otherwise.
	 */
	public boolean getEnCombat()
	{
		return enCombat;
	}

	/**
	 * Gets the list of combat propositions.
	 * @return An ObservableList of clients proposing combat.
	 */
    public ObservableList<Client> getPropositionCombat() {
        return propositionCombat;
    }

	/**
	 * Gets the list of exchange propositions.
	 * @return An ObservableList of exchange messages.
	 */
    public ObservableList<MessageEchange> getPropositionEchange() {
        return propositionEchange;
    }

	/**
	 * Gets the server instance connected to this client.
	 * @return The Serveur object.
	 */
	public Serveur getServeur()
	{
		return serveur;
	}

	/**
	 * Gets the current bottom navigation bar instance.
	 * @return The BottomNavBarre object.
	 */
	public BottomNavBarre getCurrentNavBarre()
	{
		return currentNavBarre;
	}


    
    
    
    // --- Setters ---

	/**
     * Sets the Server instance. 
     * Essential for dependency injection in tests.
     * @param s The server instance.
     */
    public void setServeur(Serveur s) {
        this.serveur = s;
    }

	/**
	 * Sets the client ID.
	 * @param id The new ID.
	 */
    public void setId(int id) {
    	this.id = id;
    }

	/**
	 * Sets the client identifier.
	 * @param identifiant The new identifier.
	 */
    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

	/**
	 * Sets the client password.
	 * @param motDePasse The new password.
	 */
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

	/**
	 * Sets the client user name.
	 * @param nomUtilisateur The new user name.
	 */
    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

	/**
	 * Sets the card collection.
	 * @param collection The new list of cards.
	 */
    public void setCollection(ObservableList<Carte> collection) {
        this.collection = collection;
    }

	/**
	 * Adds a single card to the collection.
	 * @param carte The card to add.
	 */
    public void ajouterCollection(Carte carte){
    		this.collection.add(carte);
    }
    
	/**
	 * Sets the received daily card ID.
	 * @param i The card ID.
	 */
    public void setCarteDuJourRecu(int i){
    		this.carteDuJourRecu = i;
    }
    
	/**
	 * Sets the daily card object.
	 * @param c The card object.
	 */
    public void setCarteDuJour(Carte c){
    		this.CarteDuJour = c;
    }
    
	/**
	 * Sets the player's hand.
	 * @param nouvelleMain The new list of cards for the hand.
	 */
    public void setMainJoueur(ObservableList<Carte> nouvelleMain){
    		this.mainDuJoueur = nouvelleMain;
    }
    
	/**
	 * Sets the profile picture ID.
	 * @param newIm The new image ID.
	 */
    public void setImagePdp(int newIm){
    		photoDeProfil=newIm;
    }
	/**
	 * Sets the preferred card ID.
	 * @param cartePrefere The new preferred card ID.
	 */
    public void setCartePrefere(int cartePrefere) {
        this.cartePrefere = cartePrefere;
    }

	/**
	 * Sets the bot status using a boolean.
	 * @param estBot True if bot, false otherwise.
	 */
	public void setEstBot(boolean estBot) {
    this.estBot = estBot;
	}

	/**
	 * Sets the bot status using a string value.
	 * Parses "1" as true, others as false.
	 * @param val The string value to parse.
	 */
	public void setEstBot(String val) {
		if (val == null) {
			this.estBot = false;
		} else if (val.equals("1")) {
			this.estBot = true;
		} else {
			this.estBot = Boolean.parseBoolean(val);
		}
	}
    
	/**
	 * Adds a client to the combat proposition list.
	 * Prevents duplicates and updates the UI notifications.
	 * @param idC The ID of the client proposing combat.
	 */
    public void ajouterDansListeCombat(int idC) {

		Client c = serveur.getClient(""+idC);

        for(Client c2 : propositionCombat)
        {
        		if(c2.getId()==c.getId())
        		{
        			return;
        		}
        }

		Platform.runLater(() -> {
			propositionCombat.add(c);
			currentNavBarre.mettreAJourNotification();
			if(isInMenuCombat && !enAttenteCombat)
			{
				if(menuCombat != null)
				{
					menuCombat.notificationsEnCours();
				}
			}
		});
    }

	/**
	 * Adds a request to the exchange proposition list.
	 * Prevents duplicates and updates the UI notifications.
	 * @param idC The ID of the client proposing the exchange.
	 * @param carteDemandee The ID of the requested card.
	 * @param carteClient2 The ID of the offered card.
	 */
    public void ajouterDansListeEchange(int idC,int carteDemandee,int carteClient2) {

		Client c = serveur.getClient(""+idC);
    		for(MessageEchange m : propositionEchange)
    		{
    			if(m.getClientDemandeur().getId()==c.getId())
    			{
    				return;
    			}
    		}
        propositionEchange.add(new MessageEchange(c,carteDemandee,carteClient2));
        currentNavBarre.mettreAJourNotification();
		Platform.runLater(() -> {
			if(isInMenuEchange)
			{
				if(menuEchange!= null)
				{
					menuEchange.notificationsEnCours();
				}
			}
		});

    }

	/**
	 * Removes a client from the combat proposition list.
	 * Updates the UI notifications.
	 * @param idClient The ID of the client to remove.
	 */
    public void supprimerDansListeCombat(int idClient) {
		Platform.runLater(() -> {
			propositionCombat.removeIf(c -> c.getId() == idClient);
        	Platform.runLater(() -> {
				if (currentNavBarre != null) {
					currentNavBarre.mettreAJourNotification();
				}
			});
			if(isInMenuCombat && !enAttenteCombat)
			{
				if(menuCombat != null)
				{
					menuCombat.notificationsEnCours();
				}
			}
		});
    }

	/**
	 * Removes a request from the exchange proposition list.
	 * Updates the UI notifications.
	 * @param idClient The ID of the client whose request should be removed.
	 */
    public void supprimerDansListeEchange(int idClient) {
        propositionEchange.removeIf(m -> m.getClientDemandeur().getId() == idClient);
        Platform.runLater(() -> {
			if (currentNavBarre != null) {
				currentNavBarre.mettreAJourNotification();
			}
		});
		if(isInMenuEchange)
		{
			if(menuEchange != null)
				{
					menuEchange.notificationsEnCours();
				}
		}
    }
    
	/**
	 * Sets the current bottom navigation bar.
	 * @param newN The new BottomNavBarre object.
	 */
    public void setNewNavBarre(BottomNavBarre newN){
    		currentNavBarre = newN;
    }
    
	/**
	 * Sets the active exchange proposal.
	 * @param newEchange The new ProposerEchange object.
	 */
    public void setEnPropositionDEchange(ProposerEchange newEchange){
    		enEchange = newEchange;
    }
    
	/**
	 * Sets the waiting status for an exchange.
	 * @param b True if waiting, false otherwise.
	 */
    public void setEnAttenteEchange(boolean b){
    		enAttenteEchange = b;
    }
    
	/**
	 * Sets the waiting status for a combat.
	 * @param b True if waiting, false otherwise.
	 */
    public void setEnAttenteCombat(boolean b){
		enAttenteCombat = b;
    }
    
	/**
	 * Sets the in-combat status.
	 * @param b True if in combat, false otherwise.
	 */
    public void setEnCombat(boolean b) {
    	enCombat = b;
    }
    
	/**
	 * Sets the combat menu controller.
	 * @param menuCombat The MenuCombat object.
	 */
    public void setMenuCombat(MenuCombat menuCombat) {
        this.menuCombat = menuCombat;
    }

	/**
	 * Sets the exchange menu controller.
	 * @param menuEchange The MenuEchange object.
	 */
	public void setMenuEchange(MenuEchange menuEchange) {
		this.menuEchange = menuEchange;
	}
    
	/**
	 * Sets the active combat instance.
	 * @param Combat The Combat object.
	 */
    public void setCombat(Combat Combat) {
        this.combat = Combat;
    }

	/**
	 * Sets the flag indicating if the user is in the combat menu.
	 * @param isInMenuCombat Boolean status.
	 */
	public void setInMenuCombat(boolean isInMenuCombat) {
		this.isInMenuCombat = isInMenuCombat;
	}

	/**
	 * Sets the flag indicating if the user is in the exchange menu.
	 * @param isInMenuEchange Boolean status.
	 */
	public void setInMenuEchange(boolean isInMenuEchange) {
		this.isInMenuEchange = isInMenuEchange;
	}

	/**
	 * Changes the background music.
	 * Stops the current music, loads the new file, and plays it if music is active.
	 * @param cheminFichier The file path to the new music file.
	 */
	public void changerMusique(String cheminFichier) {
		// Stop old music
		if (mediaPlayer != null) {
			mediaPlayer.stop();
		}

		// Load new media
		Media media = new Media(new File(cheminFichier).toURI().toString());
		mediaPlayer = new MediaPlayer(media);

		// Reapply existing settings
		mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
		mediaPlayer.setVolume(musiqueVolume); // resumes current volume

		if (musiqueActive) {
			mediaPlayer.play(); // resumes On/Off state
		} else {
			mediaPlayer.pause();
		}
	}
}