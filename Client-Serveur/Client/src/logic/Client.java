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

    // --- Constructeur Paramétré ---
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
			mediaPlayer.setVolume(0.5);   // volume de base 50%
			mediaPlayer.play();           // démarre automatiquement
		}

		this.collection = bdd.reconstituerCollectionJoueur(this,id);
		RequetesBaseDeDonnees infosCarte = new RequetesBaseDeDonnees();
		this.mainDuJoueur= infosCarte.reconstituerMainJoueur(this.collection,this);
		

		photoDeProfil = pdp;
    	cartePrefere = carteP;
		
		this.estBot = estBot;

	}
	
    // --- Constructeur Vide ---
    public Client() {
        this.id = 0;
        this.nomUtilisateur = "";
		this.estBot = false;
		this.cartePrefere = -1;
		this.photoDeProfil = -1;
    }
    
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
    
    public void lancerCombat(int idClientAffronter,int quiCommence){
		Client clientAffronter = serveur.getClient(""+idClientAffronter);
	    	Combat c = new Combat(menuCombat.getPrimaryStage(), this,clientAffronter,quiCommence);
		Platform.runLater(() -> {
	    	menuCombat.getPrimaryStage().setScene(c.getSceneCombat());
		});
		enAttenteCombat = false;
	    enCombat = true;
    }
	
    public void resultatCombatGagne(int carteGagnee,boolean clientDeconnecte){
    		ResultatCombat rc = new ResultatCombat(combat.getPrimaryStage(),this,carteGagnee,true,clientDeconnecte);
		Platform.runLater(() -> {
    		combat.getPrimaryStage().setScene(rc.getSceneResCombat());
		});
	    	enCombat = false;
	}
    
    
    public void lancerPropositionEchange(Stage primaryStage,Client clientPourEchanger){
    		ProposerEchange enEchange = new ProposerEchange(primaryStage,this,clientPourEchanger);
    		primaryStage.setScene(enEchange.getSceneEchange());
    }
    
    public void consulterEchange(Stage primaryStage,Client clientPrincipal,MessageEchange me){
    		ConsulterEchange ce = new ConsulterEchange(primaryStage,clientPrincipal,me);
    		primaryStage.setScene(ce.getSceneConsulterEchange());
    }
    
    public void resultatEchange( boolean echangeAccepte,boolean erreurCarteInexistante,boolean clientDeconnecte){
    	enAttenteEchange = false;
    	ResultatEchange re = new ResultatEchange(enEchange.getPrimaryStage(),this,enEchange.getIdCarteClient1(),
		enEchange.getIdCarteClient2(),echangeAccepte,erreurCarteInexistante,clientDeconnecte);
		Platform.runLater(() -> {
			enEchange.getPrimaryStage().setScene(re.getSceneResEchange());
		});
    }
    
    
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
    
    public void client2ConsulteEchange(){
    	enEchange.joueur2ConsulteEchange();
    }
    
    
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
    
    public void client2RefusePropositionCombat() {
		if(enAttenteCombat)
		{
			Platform.runLater(() -> {
				menuCombat.leClient2ARefuseCombat(false);
			});	
			enAttenteCombat = false;
		}
    }
    
    public void client2LanceAttaque(int idCarteClient2, int idCarteClient1,int degats)
    {	

		if(enCombat)
		{
			combat.phaseClient2Attaque(idCarteClient2, idCarteClient1, degats);
		}

    }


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
    
    

    // --- Guetteurs (Getters) ---

    public int getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getMotDePasse(){
        return motDePasse;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }
    
    public boolean getEstBot()
    {
    		return estBot;
    }

    public ObservableList<Carte> getCollection() {
        return collection;
    }
    
    public int getCarteDuJourRecu(){
    	return this.carteDuJourRecu;
    }
    
    public Carte getCarteDuJour(){
    	return this.CarteDuJour;
    }
    
    public ObservableList<Carte> getMainJoueur()
    {
    	return this.mainDuJoueur;
    }
    
    public HashMap<String,Image> getListeImages() {
    		return this.cache;
    }
    
    public int getPdp(){
    	return photoDeProfil;
    }
    public int getCartePrefere(){
        return cartePrefere;
    }

	public MediaPlayer getMediaPlayer()
	{
		return mediaPlayer;
	}

	public boolean isMusiqueActive() {
   		return musiqueActive;
	}

	public void setMusiqueActive(boolean active) {
		this.musiqueActive = active;
	}

	public double getMusiqueVolume() {
		return musiqueVolume;
	}

	public void setMusiqueVolume(double volume) {
		this.musiqueVolume = volume;
	}

	public boolean getEnCombat()
	{
		return enCombat;
	}

    public ObservableList<Client> getPropositionCombat() {
        return propositionCombat;
    }

    public ObservableList<MessageEchange> getPropositionEchange() {
        return propositionEchange;
    }

	public Serveur getServeur()
	{
		return serveur;
	}

	public BottomNavBarre getCurrentNavBarre()
	{
		return currentNavBarre;
	}


    
    
    
    // --- Setteurs (Setters) ---

	/**
     * Sets the Server instance. 
     * Essential for dependency injection in tests.
     * @param s The server instance.
     */
    public void setServeur(Serveur s) {
        this.serveur = s;
    }

    public void setId(int id) {
    	this.id = id;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public void setCollection(ObservableList<Carte> collection) {
        this.collection = collection;
    }

    public void ajouterCollection(Carte carte){
    		this.collection.add(carte);
    }
    
    public void setCarteDuJourRecu(int i){
    		this.carteDuJourRecu = i;
    }
    
    public void setCarteDuJour(Carte c){
    		this.CarteDuJour = c;
    }
    
    public void setMainJoueur(ObservableList<Carte> nouvelleMain){
    		this.mainDuJoueur = nouvelleMain;
    }
    
    public void setImagePdp(int newIm){
    		photoDeProfil=newIm;
    }
    public void setCartePrefere(int cartePrefere) {
        this.cartePrefere = cartePrefere;
    }

	public void setEstBot(boolean estBot) {
    this.estBot = estBot;
	}

	public void setEstBot(String val) {
		if (val == null) {
			this.estBot = false;
		} else if (val.equals("1")) {
			this.estBot = true;
		} else {
			this.estBot = Boolean.parseBoolean(val);
		}
	}
    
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
    
    public void setNewNavBarre(BottomNavBarre newN){
    		currentNavBarre = newN;
    }
    
    public void setEnPropositionDEchange(ProposerEchange newEchange){
    		enEchange = newEchange;
    }
    
    public void setEnAttenteEchange(boolean b){
    		enAttenteEchange = b;
    }
    
    public void setEnAttenteCombat(boolean b){
		enAttenteCombat = b;
    }
    
    public void setEnCombat(boolean b) {
    	enCombat = b;
    }
    
    public void setMenuCombat(MenuCombat menuCombat) {
        this.menuCombat = menuCombat;
    }

	public void setMenuEchange(MenuEchange menuEchange) {
		this.menuEchange = menuEchange;
	}
    
    public void setCombat(Combat Combat) {
        this.combat = Combat;
    }

	public void setInMenuCombat(boolean isInMenuCombat) {
		this.isInMenuCombat = isInMenuCombat;
	}

	public void setInMenuEchange(boolean isInMenuEchange) {
		this.isInMenuEchange = isInMenuEchange;
	}

	public void changerMusique(String cheminFichier) {
		// Arrêter l'ancienne musique
		if (mediaPlayer != null) {
			mediaPlayer.stop();
		}

		// Charger le nouveau média
		Media media = new Media(new File(cheminFichier).toURI().toString());
		mediaPlayer = new MediaPlayer(media);

		// Réappliquer les paramètres existants
		mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
		mediaPlayer.setVolume(musiqueVolume); // reprend le volume actuel

		if (musiqueActive) {
			mediaPlayer.play(); // reprend l'état On/Off
		} else {
			mediaPlayer.pause();
		}
	}
}




