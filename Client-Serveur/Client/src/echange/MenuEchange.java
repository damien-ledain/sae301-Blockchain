package echange;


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
import logic.Client;
import logic.RequetesBaseDeDonnees;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import view.BottomNavBarre;
import java.util.ArrayList;
import combat.MenuCombat;
import javafx.beans.binding.Bindings;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.application.Platform;
import javafx.scene.Node;
import logic.Serveur;


public class MenuEchange {
	private Scene menuEchange;
	private Client clientPrincipal;
	private Stage primaryStage;
	private BorderPane contener;
	
	private boolean echangeVraiJoueur;

	private VBox vboxBoutonsEchange;
	private HBox hboxChoisirJoueur;

	VBox container = new VBox(10);
	
	final String BUTTON_STYLE ="-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
    final String HOVER_STYLE = "-fx-background-color: #C1E2D3;";
    
    IntegerProperty etatCenter = new SimpleIntegerProperty();
	
	/**
	 * Constructor for MenuEchange.
	 * Initializes the exchange menu scene, sets up the layout, and configures the bottom navigation bar.
	 * It also sets up a listener to switch between the main exchange buttons and the player selection view based on the state.
	 * @param pm The primary stage of the application.
	 * @param cp The main client instance.
	 * @param siNotificationOuPas Integer flag indicating the initial state (0 for buttons, 1 for notifications/player selection).
	 */
	public MenuEchange(Stage pm,Client cp, int siNotificationOuPas)
	{
		etatCenter.set(siNotificationOuPas);
		clientPrincipal = cp;
		clientPrincipal.setMenuEchange(this);
		clientPrincipal.setInMenuEchange(true);
		primaryStage = pm;
		primaryStage.setTitle("K-CARTES - Menu des échanges");
		contener = new BorderPane();
		menuEchange = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());

		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre bottom = new BottomNavBarre(menuEchange, primaryStage, clientPrincipal,3);
		contener.setBottom(bottom.getBottomNavBarre());
		
		echangeVraiJoueur = true;
		
		// In the constructor, after creating contener and menuCombat
		boutonsEchange();
		choisirUnJoueurPourEchanger();

		// Define the center depending on whether notifications are active or not
		if (siNotificationOuPas == 0) {
			contener.setCenter(vboxBoutonsEchange);
		} else if (siNotificationOuPas == 1) {
			contener.setCenter(hboxChoisirJoueur);
			notificationsEnCours();
		}
		
		// --- listener on the etatCenter property ---
		etatCenter.addListener((observable, oldValue, newValue) -> {
		    contener.setCenter(null); // clear the center

		    if (newValue.intValue() == 0) {
				boutonsEchange();
		        contener.setCenter(vboxBoutonsEchange);
		    } 
		    else if (newValue.intValue() == 1) {
				choisirUnJoueurPourEchanger();
		        contener.setCenter(hboxChoisirJoueur);
		        notificationsEnCours();
		    }
		});
	 
	    contener.setTop(MenuCombat.creerBanderole("Echanges !",menuEchange));

	}

	
	/**
	 * Creates the main buttons for the exchange menu.
	 * Sets up buttons to choose between exchanging with a real player or a bot.
	 * Updates the `vboxBoutonsEchange` field with the created layout.
	 */
	public void boutonsEchange()
	{
		Button echangeAvecUnJoueur = new Button("Échanger avec un joueur");
		echangeAvecUnJoueur.setStyle(BUTTON_STYLE);

		echangeAvecUnJoueur.prefWidthProperty().bind(
	    		menuEchange.widthProperty().multiply(450.0 / 1200.0)
	    );
		echangeAvecUnJoueur.prefHeightProperty().bind(
	    		menuEchange.heightProperty().multiply(40.0 / 900.0)
	    );
		echangeAvecUnJoueur.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	echangeAvecUnJoueur.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	echangeAvecUnJoueur.setStyle(BUTTON_STYLE);
	    });

		echangeAvecUnJoueur.setOnAction(e -> {
			echangeVraiJoueur = true;
	    		etatCenter.set(1);
	    });
		echangeAvecUnJoueur.setEffect(Historique.creerOmbre()); 
	    
	    
	    

	    Button echangerAvecUnBot = new Button("Échanger avec un bot");
	    echangerAvecUnBot.setStyle(BUTTON_STYLE);

	    echangerAvecUnBot.prefWidthProperty().bind(
	    		menuEchange.widthProperty().multiply(450.0 / 1200.0)
	    );
	    echangerAvecUnBot.prefHeightProperty().bind(
	    		menuEchange.heightProperty().multiply(40.0 / 900.0)
	    );

	    echangerAvecUnBot.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	echangerAvecUnBot.setStyle(BUTTON_STYLE + HOVER_STYLE);
	        else
	        	echangerAvecUnBot.setStyle(BUTTON_STYLE);
	    });
	    echangerAvecUnBot.setOnAction(e -> {
    			echangeVraiJoueur = false;
		    	etatCenter.set(1);
	    });
	    echangerAvecUnBot.setEffect(Historique.creerOmbre()); 
	    
	    VBox echangerBtn = new VBox(20,echangeAvecUnJoueur,echangerAvecUnBot);
	    echangerBtn.setAlignment(Pos.CENTER);
	    
	    vboxBoutonsEchange = echangerBtn;
	}
	
	
	
	
	/**
	 * Builds the view for selecting a player to exchange with.
	 * Fetches the list of active clients or bots from the server and displays them.
	 * Updates the `hboxChoisirJoueur` field with the player selection interface.
	 */
	public void choisirUnJoueurPourEchanger()
	{
		container.getChildren().clear();
		container.setAlignment(Pos.TOP_CENTER);
		HBox flecheScrollPaneEtInfoCourantes = new HBox(50);
		flecheScrollPaneEtInfoCourantes.setAlignment(Pos.TOP_CENTER);
		
		ScrollPane actionsEnCours = new ScrollPane();
		
		HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
		ImageView flecheView = new ImageView(fleche);
		flecheView.setPickOnBounds(true);
		
		flecheView.fitWidthProperty().bind(menuEchange.widthProperty().multiply(60.0).divide(900));
		flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
		EcranAccueil.addHoverScale(flecheView, 1.15, 200);

		revenirFleche.getChildren().add(flecheView);
		
		revenirFleche.setOnMouseClicked(event -> {
				etatCenter.set(0);
		});
		
		ObservableList<Client> listeClients = FXCollections.observableArrayList();
		ArrayList<Client> tmpArray;
		if(echangeVraiJoueur)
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
		menuEchange.heightProperty()
				.multiply(20.0).divide(900)
				.asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F;"
						+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);"
						+ " -fx-underline: true;"));
		container.getChildren().add(labelJoueursConnectes);
        
        // For each connected client, create a row
        for (Client client : listeClients) {
            HBox ligne = new HBox(20); // 20 px spacing between name and buttons
            ligne.setAlignment(Pos.CENTER_LEFT);

            // Client name
            Label nomClient = new Label(client.getNomUtilisateur());
            nomClient.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            nomClient.setMinWidth(150);


			Label nomBtnPropEchange = new Label("Proposer un Échange");
			nomBtnPropEchange.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, menuEchange.getWidth() * 10 / 700),
					menuEchange.widthProperty()
				)
			);
            Button proposerEchange = new Button();
			proposerEchange.setGraphic(nomBtnPropEchange);
            proposerEchange.setOnAction(e -> {
				int idClientProposition = client.getId();
				boolean clientMePropose = false;
				for(MessageEchange me : clientPrincipal.getPropositionEchange())
				{
					if(me.getClientDemandeur().getId() == idClientProposition)
					{
						clientMePropose = true;
					}
				}
				if(clientMePropose==false)
				{
					clientPrincipal.setInMenuEchange(false);
					clientPrincipal.lancerPropositionEchange(primaryStage, client);
				}
            });
            proposerEchange.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
            proposerEchange.setEffect(Historique.creerOmbre());
            proposerEchange.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	proposerEchange.setStyle(BUTTON_STYLE +"-fx-background-color: #AAC3B7;");
    	        else
    	        	proposerEchange.setStyle(BUTTON_STYLE+"-fx-background-color: #D2FFEB;");
    	    });
            
            
        
            ligne.getChildren().addAll(nomClient, proposerEchange);
            container.getChildren().add(ligne);
        }

        // ScrollPane containing the VBox
        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true); // the VBox takes full width
        scrollPane.setFitToHeight(true);
        scrollPane.setPannable(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle(BUTTON_STYLE);
        scrollPane.setEffect(Historique.creerOmbre()); 
        scrollPane.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));
        scrollPane.minWidthProperty().bind(menuEchange.widthProperty().multiply(400).divide(900));
        scrollPane.maxWidthProperty().bind(menuEchange.widthProperty().multiply(400).divide(900));
    
	    flecheScrollPaneEtInfoCourantes.getChildren().addAll(revenirFleche,scrollPane,actionsEnCours);
	    
	    	
	    hboxChoisirJoueur = flecheScrollPaneEtInfoCourantes;
	}
	
	
	/**
	 * Updates the current notifications panel with active exchange proposals.
	 * Dynamically refreshes the list of incoming exchange requests in the UI.
	 */
	public void notificationsEnCours()
	{
	    VBox zoneDeTexte = new VBox(10);
	    zoneDeTexte.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle(BUTTON_STYLE + "-fx-background-radius: 0;");
	    zoneDeTexte.setPrefWidth(300);
	    zoneDeTexte.setPadding(new Insets(10));
		zoneDeTexte.setAlignment(Pos.TOP_CENTER);

		Label labelListeProp = new Label("Liste des propositions");
	    labelListeProp.styleProperty().bind(
		menuEchange.heightProperty()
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
	    scrollPane.maxHeightProperty().bind(menuEchange.heightProperty().multiply(300).divide(900));

		Node centreNode = contener.getCenter();
		if (!(centreNode instanceof HBox centre)) {
			return;
		}
		Platform.runLater(() -> {
	    	centre.getChildren().set(2, scrollPane);
		});
	    
	    if(!echangeVraiJoueur)
	    {
	    		zoneDeTexte.setVisible(false);
	    		scrollPane.setVisible(false);
	    }

	    for (int k = 0; k < clientPrincipal.getPropositionEchange().size(); k++)
	    {
	    	final int index =k;
	        String nom = clientPrincipal.getPropositionEchange().get(k).getClientDemandeur().getNomUtilisateur();

	        // VBox for 1 notification
	        VBox boxNotif = new VBox(5);
	        boxNotif.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10;");
	        boxNotif.setPadding(new Insets(10));
	        boxNotif.setEffect(Historique.creerOmbre());

	        // Label of the username
	        Label nomLabel = new Label(nom + " veut échanger !");
	        nomLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

	        // Refuse button (red) - Note: Variable name is 'btnConsulter' but comment mentioned refuse, logic is consult.
	        Button btnConsulter = new Button("   Consulter   ");
	        String styleConsulter = "-fx-background-color: #FFB552;" +
		            "-fx-text-fill: white;" +
		            "-fx-font-weight: bold;" +
		            "-fx-background-radius: 8;";
	        btnConsulter.setStyle(styleConsulter);
	        btnConsulter.hoverProperty().addListener((obs, oldVal, newVal) -> {
    	        if (newVal)
    	        	btnConsulter.setStyle(styleConsulter +"-fx-background-color: #D79846;-fx-text-fill: #D1D1D1;");
    	        else
    	        	btnConsulter.setStyle(styleConsulter);
    	    });
	        btnConsulter.setEffect(Historique.creerOmbre());

	        // HBox for buttons
	        HBox boutons = new HBox(10, btnConsulter);
	        boutons.setAlignment(Pos.CENTER_RIGHT);

	        boxNotif.getChildren().addAll(nomLabel, boutons);

	        zoneDeTexte.getChildren().add(boxNotif);
	        
	        btnConsulter.setOnAction(e -> {
				clientPrincipal.setInMenuEchange(false);
				clientPrincipal.getServeur().envoyerConsulteEchangerCarte(""+clientPrincipal.getPropositionEchange().get(index).getClientDemandeur().getId());
				clientPrincipal.consulterEchange(primaryStage,clientPrincipal,clientPrincipal.getPropositionEchange().get(index));
				clientPrincipal.getPropositionEchange().remove(index);
	        });
	    }
	}
	
	
	/**
	 * Retrieves the exchange menu scene.
	 * @return The JavaFX Scene object for the exchange menu.
	 */
	public Scene getSceneMenuEchange()
	{
		return this.menuEchange;
	}

}