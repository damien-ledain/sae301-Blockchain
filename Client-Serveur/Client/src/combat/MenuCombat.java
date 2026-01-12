package combat;


import javafx.animation.RotateTransition;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import view.BottomNavBarre;
import java.util.ArrayList;
import view.Carte;
import classesPrincipales.Rarete;
import javafx.beans.binding.Bindings;
import javafx.scene.text.Font;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.text.FontWeight;
import javafx.scene.Node;
import logic.Serveur;


public class MenuCombat {
	private Scene menuCombat;
	private Client clientPrincipal;
	private Stage primaryStage;
	private BorderPane contener;

	private boolean combatVraiJoueur;

	private VBox vboxBoutonsCombattre;
	private HBox hboxChoisirJoueur;
	
	HBox revenirFleche;
	VBox container = new VBox(10);
	
	private int idClientProposition;
	
	
	final String BUTTON_STYLE ="-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
    final String HOVER_STYLE = "-fx-background-color: #C1E2D3;";
    
    IntegerProperty etatCenter = new SimpleIntegerProperty();
	
    /**
     * Constructor for the MenuCombat class.
     * Initializes the combat menu scene, layout, and event listeners.
     * * @param pm The primary stage of the application.
     * @param cp The main client instance.
     * @param siNotificationOuPas Initial state indicator (0 for buttons, 1 for player selection/notifications).
     */
	public MenuCombat(Stage pm,Client cp, int siNotificationOuPas)
	{
		etatCenter.set(siNotificationOuPas);
		clientPrincipal = cp;
		clientPrincipal.setMenuCombat(this);
		clientPrincipal.setInMenuCombat(true);
		primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Menu des combats");
		contener = new BorderPane();
		menuCombat = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());

		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre bottom = new BottomNavBarre(menuCombat, primaryStage, clientPrincipal,2);
		contener.setBottom(bottom.getBottomNavBarre());
		
		combatVraiJoueur = true;
		idClientProposition = -1;
		
		// In the constructor, after creating contener and menuCombat
		boutonsCombattre();
		choisirUnJoueurACombattre();

		// Define the center based on whether there are notifications or not
		if (siNotificationOuPas == 0) {
			contener.setCenter(vboxBoutonsCombattre);
		} else if (siNotificationOuPas == 1) {
			contener.setCenter(hboxChoisirJoueur);
			notificationsEnCours();
		}
		
		// --- listener on the etatCenter property ---
		etatCenter.addListener((observable, oldValue, newValue) -> {
		    contener.setCenter(null); // clear the center

		    if (newValue.intValue() == 0) {
				boutonsCombattre();
		        contener.setCenter(vboxBoutonsCombattre);
		    } 
		    else if (newValue.intValue() == 1) {
				choisirUnJoueurACombattre();
		        contener.setCenter(hboxChoisirJoueur);
		        notificationsEnCours();
		    }
		});
	 
	    contener.setTop(creerBanderole("Combats !",menuCombat));

	}
	
	
    /**
     * Creates a decorative banner for the top of the scene.
     * Generates a stylized VBox containing the title with shadow effects.
     * * @param nomTitre The title text to display.
     * @param s The scene to bind dimensions to.
     * @return A VBox containing the styled banner.
     */
	public static VBox creerBanderole(String nomTitre,Scene s)
	{
		VBox titreDeOuf = new VBox();
	    titreDeOuf.setMinHeight(300);
	    BorderPane.setMargin(titreDeOuf, new Insets(40, 0, 0, 0));
	    
	    
	    HBox titreDeOufHaut = new HBox();
	    titreDeOufHaut.setMinHeight(100);
	    titreDeOufHaut.setMaxHeight(100);
	    
	    titreDeOufHaut.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufHaut.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufHaut.setStyle("""
	    	    -fx-background-color: #1EF993;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 1 0 0 0;
	    	""");
	    
	    // Top shadow (lighter, softer)
	    DropShadow shadowTitreHaut = new DropShadow();
	    shadowTitreHaut.setRadius(20);
	    shadowTitreHaut.setSpread(0.05);
	    shadowTitreHaut.setOffsetX(0);
	    shadowTitreHaut.setOffsetY(-8); // upwards
	    shadowTitreHaut.setColor(Color.rgb(0, 0, 0, 0.25));
	    titreDeOufHaut.setEffect(shadowTitreHaut);
	    
	    
	    HBox titreDeOufMilieu = new HBox();
	    titreDeOufMilieu.setAlignment(Pos.CENTER);
	    titreDeOufMilieu.setMinHeight(100);
	    titreDeOufMilieu.setMaxHeight(100);
	    
	    titreDeOufMilieu.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufMilieu.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufMilieu.setStyle("""
	    	    -fx-background-color: #AEFFDA;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 1 0 1 0;
	    	""");

	 // Bottom shadow (classic, relief effect)
	    DropShadow shadowBas = new DropShadow();
	    shadowBas.setRadius(25);
	    shadowBas.setSpread(0.1);
	    shadowBas.setOffsetX(0);
	    shadowBas.setOffsetY(8);
	    shadowBas.setColor(Color.rgb(0, 0, 0, 0.4));

	    // Top shadow (lighter, softer)
	    DropShadow shadowHaut = new DropShadow();
	    shadowHaut.setRadius(20);
	    shadowHaut.setSpread(0.05);
	    shadowHaut.setOffsetX(0);
	    shadowHaut.setOffsetY(-8); // upwards
	    shadowHaut.setColor(Color.rgb(0, 0, 0, 0.25));

	    // Combine both: the top applies "over" the bottom
	    shadowHaut.setInput(shadowBas);

	    // Applying the combined effect
	    titreDeOufMilieu.setEffect(shadowHaut);

	    Label labelTitre = new Label(nomTitre);
	    labelTitre.styleProperty().bind(
	        s.heightProperty()
	                 .multiply(40.0).divide(900)
	                 .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F;"
	                 		+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"));
	    titreDeOufMilieu.getChildren().addAll(labelTitre);
	    
	    
	    
	    HBox titreDeOufBas = new HBox();
		VBox.setMargin(titreDeOufBas, new Insets(0,0,30,0));
	    titreDeOufBas.setMinHeight(100);
	    titreDeOufBas.setMaxHeight(100);
	    
	    titreDeOufBas.minHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    titreDeOufBas.maxHeightProperty().bind(s.heightProperty().multiply(100).divide(900));
	    
	    titreDeOufBas.setStyle("""
	    	    -fx-background-color: #1EF993;
	    	    -fx-border-color: black transparent black transparent;
	    	    -fx-border-width: 0 0 1 0;
	    	""");

	    // Adding a drop shadow
	    DropShadow shadow = new DropShadow();
	    shadow.setRadius(25);
	    shadow.setSpread(0.1);
	    shadow.setOffsetX(0);
	    shadow.setOffsetY(8);
	    shadow.setColor(Color.rgb(0, 0, 0, 0.4));
	    titreDeOufBas.setEffect(shadow);
	    
	    titreDeOufHaut.setViewOrder(0.0);
	    titreDeOufBas.setViewOrder(0.0);
	    titreDeOufMilieu.setViewOrder(-1.0);
	    
	    
	    titreDeOuf.getChildren().addAll(titreDeOufHaut,titreDeOufMilieu,titreDeOufBas);
	    
	    
	    return titreDeOuf;
	}

	
    /**
     * Initializes the buttons for choosing the combat mode.
     * Creates "Fight with a player" and "Fight with a bot" buttons and adds them to a VBox.
     */
	public void boutonsCombattre()
	{
		Button combattreAvecUnJoueur = new Button("Combattre avec un joueur");
	    combattreAvecUnJoueur.setStyle(BUTTON_STYLE);

	    combattreAvecUnJoueur.prefWidthProperty().bind(
	    		menuCombat.widthProperty().multiply(450.0 / 1200.0)
	    );
	    combattreAvecUnJoueur.prefHeightProperty().bind(
	    		menuCombat.heightProperty().multiply(40.0 / 900.0)
	    );
	    combattreAvecUnJoueur.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	combattreAvecUnJoueur.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	combattreAvecUnJoueur.setStyle(BUTTON_STYLE);
	    });

	    combattreAvecUnJoueur.setOnAction(e -> {
	    	combatVraiJoueur = true;
	    		etatCenter.set(1);
	    });
	    combattreAvecUnJoueur.setEffect(Historique.creerOmbre()); 
	    
	    
	    

	    Button combattreAvecUnBot = new Button("Combattre avec un bot");
	    combattreAvecUnBot.setStyle(BUTTON_STYLE);

	    combattreAvecUnBot.prefWidthProperty().bind(
	    		menuCombat.widthProperty().multiply(450.0 / 1200.0)
	    );
	    combattreAvecUnBot.prefHeightProperty().bind(
	    		menuCombat.heightProperty().multiply(40.0 / 900.0)
	    );

	    combattreAvecUnBot.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	combattreAvecUnBot.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	combattreAvecUnBot.setStyle(BUTTON_STYLE);
	    });
	    combattreAvecUnBot.setOnAction(e -> {
	    	combatVraiJoueur = false;
	    	etatCenter.set(1);
	    });
	    combattreAvecUnBot.setEffect(Historique.creerOmbre()); 
	    
	    VBox boutonsCombattre = new VBox(20,combattreAvecUnJoueur,combattreAvecUnBot);
	    boutonsCombattre.setAlignment(Pos.CENTER);
	    
	    vboxBoutonsCombattre = boutonsCombattre;
	}
	
	
	
	
    /**
     * Displays the list of available players or bots to fight.
     * Populates the container with the list of connected clients or bots and setup interaction buttons.
     */
	public void choisirUnJoueurACombattre()
	{
		container.getChildren().clear();
		container.setAlignment(Pos.TOP_CENTER);
		HBox flecheScrollPaneEtInfoCourantes = new HBox(50);
		flecheScrollPaneEtInfoCourantes.setAlignment(Pos.TOP_CENTER);
		
		ScrollPane actionsEnCours = new ScrollPane();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
		ImageView flecheView = new ImageView(fleche);
		flecheView.setPickOnBounds(true);
		
		flecheView.fitWidthProperty().bind(menuCombat.widthProperty().multiply(60.0).divide(900));
		flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
		EcranAccueil.addHoverScale(flecheView, 1.15, 200);


		revenirFleche = new HBox();
		revenirFleche.getChildren().add(flecheView);
		
		revenirFleche.setOnMouseClicked(event -> {
			etatCenter.set(0);
		});
		
		
		ObservableList<Client> listeClients = FXCollections.observableArrayList();
		ArrayList<Client> tmpArray;
		if(combatVraiJoueur)
		{
			tmpArray = clientPrincipal.getServeur().getActiveClient(clientPrincipal.getId());
		}else
		{
			tmpArray = clientPrincipal.getServeur().getFreeBot();
		}

		for(Client cTmp : tmpArray)
		{
			listeClients.add(cTmp);
		}
	
		container.setStyle("-fx-background-color: #D4F7E6;");
		container.setPadding(new Insets(10));
		Label labelJoueursConnectes = new Label("Liste des joueurs connectés");
	    labelJoueursConnectes.styleProperty().bind(
		menuCombat.heightProperty()
				.multiply(20.0).divide(900)
				.asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F;"
						+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"
						+ " -fx-underline: true;"));
		container.getChildren().add(labelJoueursConnectes);
		
		// For each connected client, create a line
		for (Client client : listeClients) {
			HBox ligne = new HBox(20); // 20 px spacing between name and buttons
			ligne.setAlignment(Pos.CENTER_LEFT);

			// Client name
			Label nomClient = new Label(client.getNomUtilisateur());
			nomClient.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
			nomClient.setMinWidth(50);
			
			String proposerOuLancer;
			if(client.getEstBot())
			{
					proposerOuLancer = "Lancer ";
			}else
			{
					proposerOuLancer = "Proposer ";
			}

			Label nomBtnCombat = new Label(proposerOuLancer+"combat");
		
			nomBtnCombat.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, menuCombat.getWidth() * 10 / 700),
					menuCombat.widthProperty()
				)
			);
			Button proposerCombat = new Button();
			proposerCombat.minWidthProperty().bind(
				nomBtnCombat.widthProperty().add(30) 
			);
			proposerCombat.setGraphic(nomBtnCombat);

			proposerCombat.setOnAction(e -> {
				
				if(combatVraiJoueur)
				{
					idClientProposition = client.getId();
					boolean clientMePropose = false;
					for(Client cTmp : clientPrincipal.getPropositionCombat())
					{
						if(cTmp.getId() == idClientProposition)
						{
							clientMePropose = true;
						}
					}
					if(clientMePropose==false)
					{
						contener.getBottom().setDisable(true);
						revenirFleche.setVisible(false);
						container.setDisable(true);
						clientPrincipal.setEnAttenteCombat(true);
						clientPrincipal.getServeur().envoyerDemandeCombattreCarte(""+idClientProposition);
						
						Button annuler = proposerCombatJoueurAttente(client.getNomUtilisateur());
						annuler.setOnAction(event ->{
							clientPrincipal.setEnAttenteCombat(false);
							revenirFleche.setVisible(true);
							container.setDisable(false);
							contener.getBottom().setDisable(false);
							notificationsEnCours();
							clientPrincipal.getServeur().envoyerAnnulerDemandeCombattreCarte(""+idClientProposition);
							idClientProposition = -1;
						});
					}

				}else
				{
					clientPrincipal.getServeur().envoyerDemandeCombattreCarte(""+client.getId());
					clientPrincipal.lancerCombat(client.getId(), 2);
				}
			});
			proposerCombat.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
			proposerCombat.setEffect(Historique.creerOmbre());
			
			proposerCombat.hoverProperty().addListener((obs, oldVal, newVal) -> {
					if (newVal)
						proposerCombat.setStyle(BUTTON_STYLE +"-fx-background-color: #AAC3B7;");
					else
						proposerCombat.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
				});
			

			Button voirMain = new Button();

			Label nomBtnVoirMain = new Label("Voir main");
		
			nomBtnVoirMain.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, menuCombat.getWidth() * 10 / 700),
					menuCombat.widthProperty()
				)
			);
			voirMain.setGraphic(nomBtnVoirMain);
				voirMain.minWidthProperty().bind(
				nomBtnVoirMain.widthProperty().add(30)
			);

			voirMain.setOnAction(e -> {
				voirMainJoueur(client);
			});
			voirMain.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
			voirMain.setEffect(Historique.creerOmbre());
			voirMain.hoverProperty().addListener((obs, oldVal, newVal) -> {
				if (newVal)
					voirMain.setStyle(BUTTON_STYLE +"-fx-background-color: #AAC3B7;");
				else
					voirMain.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
			});
									
		
			ligne.getChildren().addAll(nomClient, proposerCombat, voirMain);
			container.getChildren().add(ligne);
		}

		

		// ScrollPane containing the VBox
		ScrollPane scrollPane = new ScrollPane(container);
		scrollPane.setFitToWidth(true); // the VBox takes the full width
		scrollPane.setFitToHeight(true);
		scrollPane.setPannable(true);
		scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // no horizontal scroll
		scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
		scrollPane.setStyle(BUTTON_STYLE);
		scrollPane.setEffect(Historique.creerOmbre()); 
		scrollPane.maxHeightProperty().bind(menuCombat.heightProperty().multiply(300).divide(900));
		scrollPane.minWidthProperty().bind(menuCombat.widthProperty().multiply(400).divide(900));
		scrollPane.maxWidthProperty().bind(menuCombat.widthProperty().multiply(400).divide(900));

		flecheScrollPaneEtInfoCourantes.getChildren().addAll(revenirFleche,scrollPane,actionsEnCours);
	
		
		hboxChoisirJoueur = flecheScrollPaneEtInfoCourantes;
	}
	
	
    /**
     * Updates and displays current combat notifications.
     * Manages the UI list of players who have proposed a combat.
     */
	public void notificationsEnCours()
	{
	    VBox zoneDeTexte = new VBox(10);
	    zoneDeTexte.maxHeightProperty().bind(menuCombat.heightProperty().multiply(300).divide(900));
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle(BUTTON_STYLE + "-fx-background-radius: 0;");
	    zoneDeTexte.setPrefWidth(300);
	    zoneDeTexte.setPadding(new Insets(10));
		zoneDeTexte.setAlignment(Pos.TOP_CENTER);

		Label labelListeProp = new Label("Liste des propositions");
	    labelListeProp.styleProperty().bind(
		menuCombat.heightProperty()
				.multiply(20.0).divide(900)
				.asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F;"
						+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"
						+ " -fx-underline: true;"));
		zoneDeTexte.getChildren().add(labelListeProp);
		

	    // ScrollPane
	    ScrollPane scrollPane = new ScrollPane(zoneDeTexte);
	    scrollPane.setFitToWidth(true);
	    scrollPane.setFitToHeight(true);
	    scrollPane.setPannable(true);
	    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
	    scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
	    scrollPane.setStyle(BUTTON_STYLE );
	    scrollPane.setEffect(Historique.creerOmbre()); 
	    scrollPane.maxHeightProperty().bind(menuCombat.heightProperty().multiply(300).divide(900));

	    Node centreNode = contener.getCenter();
		if (!(centreNode instanceof HBox centre)) {
			return;
		}

		centre.getChildren().set(2, scrollPane);
	    
	    if(!combatVraiJoueur)
	    {
	    	zoneDeTexte.setVisible(false);
	    	scrollPane.setVisible(false);
	    }

	    for (int k = 0; k < clientPrincipal.getPropositionCombat().size(); k++)
	    {
	    	final int index =k;
	        String nom = clientPrincipal.getPropositionCombat().get(k).getNomUtilisateur();

	        // VBox for 1 notification
	        VBox boxNotif = new VBox(5);
	        boxNotif.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");
	        boxNotif.setPadding(new Insets(10));
	        boxNotif.setEffect(Historique.creerOmbre());

	        // Label for the user name
	        Label nomLabel = new Label(nom + " veut combattre !");
	        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

	        // Accept button (green)
	        Button btnAccepter = new Button("Accepter");
	        String styleAccepter ="-fx-background-color: #37c172;" +
		    	            "-fx-text-fill: white;" +
		    	            "-fx-font-weight: bold;" +
		    	            "-fx-background-radius: 8;";
	        btnAccepter.setStyle(styleAccepter);
	        btnAccepter.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	btnAccepter.setStyle(styleAccepter+"-fx-background-color: #299457;-fx-text-fill: #D1D1D1;");
    	        else
    	        	btnAccepter.setStyle(styleAccepter );
    	    });
	        btnAccepter.setEffect(Historique.creerOmbre());
	        
	        

	        // Refuse button (red)
	        Button btnRefuser = new Button("Refuser");
	        String styleRefuser = "-fx-background-color: #d9534f;" +
		            "-fx-text-fill: white;" +
		            "-fx-font-weight: bold;" +
		            "-fx-background-radius: 8;";
	        btnRefuser.setStyle(styleRefuser);
	        btnRefuser.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	btnRefuser.setStyle(styleRefuser +"-fx-background-color: #A24340;-fx-text-fill: #D1D1D1;");
    	        else
    	        	btnRefuser.setStyle(styleRefuser);
    	    });
	        btnRefuser.setEffect(Historique.creerOmbre());

	        // HBox for the buttons
	        HBox boutons = new HBox(10, btnAccepter, btnRefuser);
	        boutons.setAlignment(Pos.CENTER_RIGHT);

	        boxNotif.getChildren().addAll(nomLabel, boutons);

	        zoneDeTexte.getChildren().add(boxNotif);

	        btnAccepter.setOnAction(e -> {
				clientPrincipal.getServeur().recupererImages("images_cartes","images_personnalisees");
				clientPrincipal.getServeur().envoyerLancerCombattreCarte(""+clientPrincipal.getPropositionCombat().get(index).getId());
				clientPrincipal.lancerCombat(clientPrincipal.getPropositionCombat().get(index).getId(),1);
				clientPrincipal.supprimerDansListeCombat(clientPrincipal.getPropositionCombat().get(index).getId());
	        });

	        btnRefuser.setOnAction(e -> {
				clientPrincipal.getServeur().envoyerRefuserCombattreCarte(""+clientPrincipal.getPropositionCombat().get(index).getId());
	        	clientPrincipal.supprimerDansListeCombat(clientPrincipal.getPropositionCombat().get(index).getId());
	        	notificationsEnCours();
				
	        });
	    }
	}
	
    /**
     * Displays a waiting screen when a combat proposal is pending.
     * Shows a loading animation and a button to cancel the proposal.
     * * @param nomJoueur The name of the player being challenged.
     * @return The cancel button, allowing the controller to attach an action.
     */
	public Button proposerCombatJoueurAttente(String nomJoueur)
	{
		VBox zoneDeTexte = new VBox(20);
		zoneDeTexte.setAlignment(Pos.CENTER);
		zoneDeTexte.setMinWidth(320);
		zoneDeTexte.maxHeightProperty().bind(menuCombat.heightProperty().multiply(300).divide(900));
		zoneDeTexte.setEffect(Historique.creerOmbre()); 
		zoneDeTexte.setStyle(BUTTON_STYLE + "-fx-border-width: 2");
		
		Label enAttente = new Label("En Attente de : "+nomJoueur);
		enAttente.styleProperty().bind(
	        menuCombat.widthProperty()
	            .multiply(20.0).divide(900)
	            .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold;"
	                    + "-fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );
		
		ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("logos/telechargement.png")));
		logo.setFitWidth(40);
		logo.setFitHeight(40);
		
		RotateTransition rotate = new RotateTransition(Duration.seconds(2), logo);
		rotate.setByAngle(360);
		rotate.setCycleCount(RotateTransition.INDEFINITE);
		rotate.play();
		
		
		
		Button annulerProposerCombat = new Button("Annuler la proposition de combat");
		annulerProposerCombat.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
		annulerProposerCombat.setEffect(Historique.creerOmbre());
		annulerProposerCombat.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	annulerProposerCombat.setStyle(BUTTON_STYLE +"-fx-background-color: #AAC3B7;");
	        else
	        	annulerProposerCombat.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
	    });
		
		
		zoneDeTexte.getChildren().addAll(enAttente,logo,annulerProposerCombat);
		
		HBox centre = (HBox) contener.getCenter();
		centre.getChildren().set(2, zoneDeTexte);
		
		
		return annulerProposerCombat;
	}
	
	
	
	
    /**
     * Displays the cards (hand) of a specific player.
     * Fetches the player's deck and displays it in the center of the screen.
     * * @param secondClient The client whose hand is to be viewed.
     */
	public void voirMainJoueur(Client secondClient)
	{
		clientPrincipal.setInMenuCombat(false);
		clientPrincipal.getServeur().recupererImages("images_cartes","images_personnalisees");

		Label titreMainJoueur = new Label("Voici la main de "+secondClient.getNomUtilisateur());
		titreMainJoueur.styleProperty().bind(
            menuCombat.widthProperty()
                     .multiply(40.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        HBox top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
		ImageView flecheView = new ImageView(fleche);
		flecheView.setPickOnBounds(true);
		
		flecheView.fitWidthProperty().bind(menuCombat.widthProperty().multiply(40.0).divide(900));
		flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
		EcranAccueil.addHoverScale(flecheView, 1.15, 200);

		revenirFleche.getChildren().add(flecheView);
		
		HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
		HBox.setMargin(titreMainJoueur, new Insets(20,0,0,0));
		
		revenirFleche.setOnMouseClicked(event -> {
			clientPrincipal.setInMenuCombat(true);
			contener.setTop(creerBanderole("Combats !",menuCombat));
			etatCenter.set(0);
			notificationsEnCours();
		});
		
		top.getChildren().addAll(revenirFleche,titreMainJoueur);

		ArrayList<Integer> mainInt = clientPrincipal.getServeur().recupererMain(""+secondClient.getId());
		ArrayList<Carte> mainJoueurDistant = new ArrayList<Carte>();

		for(Integer i : mainInt)
		{
			mainJoueurDistant.add(clientPrincipal.getServeur().getCarte(""+i,50,false,false,clientPrincipal));
		}

		
		while(mainJoueurDistant.size() < 5) {
			mainJoueurDistant.add(new Carte(50,false));
		}

		ArrayList<Carte> tmpListe = new ArrayList<Carte>();
		for(int k=0;k<5;k++)
		{
			tmpListe.add(new Carte(50,true));
		}
		
		int tabOrdre[]= {2,3,1,4,0};
		int acc = 0;
		
		for(int k=0;k<5;k++)
		{
			if(mainJoueurDistant.get(k).getRarete()!=Rarete.AUCUNE)
			{
				tmpListe.set(tabOrdre[acc], mainJoueurDistant.get(k));
				acc++;
			}
		}
		mainJoueurDistant.clear();
		mainJoueurDistant.addAll(tmpListe);

		HBox newCentre = EcranAccueil.ligneCartes(primaryStage,menuCombat,"menuCombat",mainJoueurDistant,clientPrincipal);
		newCentre.maxWidthProperty().bind(menuCombat.widthProperty());

		contener.setCenter(newCentre);
		contener.setTop(top);
		
	}
	
	
    /**
     * Handles the scenario where the opponent refuses the combat proposal.
     * Displays an alert informing the user of the refusal or disconnection.
     * * @param refusAutomatique True if the refusal was due to disconnection, false if manual.
     */
	public void leClient2ARefuseCombat(boolean refusAutomatique)
	{
		
	    HBox centre = (HBox) contener.getCenter();
	    Node node = centre.getChildren().get(2);

		if (node instanceof VBox vbox) {
			vbox.getChildren().clear();
		}
		else if (node instanceof ScrollPane sp) {
			if (sp.getContent() instanceof VBox vbox) {
				vbox.getChildren().clear();
			}
		}
		
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Le joueur a refusé.");
        
        String causeRefus = "Votre proposition de combat a été déclinée";
        if(refusAutomatique)
        {
        	causeRefus = causeRefus + " automatiquement, le joueur s'est déconnecté.";
        }
        
        alert.setHeaderText(causeRefus);

        ButtonType boutonCompris = new ButtonType("     Compris    ", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(boutonCompris);

        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.applyCss();

        ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
        if (buttonBar != null) {
            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
            buttonBar.setStyle("-fx-alignment: center;"); 
        }
        alert.showAndWait().ifPresent(reponse -> {
            if (reponse == boutonCompris) {
            		revenirFleche.setVisible(true);
           		container.setDisable(false);
           		contener.getBottom().setDisable(false);
           		notificationsEnCours();
				choisirUnJoueurACombattre();
            }
        });

		
	}
	
    /**
     * Gets the ID of the client currently being proposed a combat.
     * * @return The ID of the pending client proposition.
     */
	public int getIdClientenAttente() {
	    return idClientProposition;
	}
	
    /**
     * Gets the primary stage of the application.
     * * @return The primary Stage object.
     */
	public Stage getPrimaryStage()
	{
		return primaryStage;
	}
	
	
    /**
     * Gets the scene object for the combat menu.
     * * @return The MenuCombat Scene.
     */
	public Scene getSceneMenuCombat()
	{
		return this.menuCombat;
	}

}