package echange;

import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.Carte;
import classesPrincipales.Collection;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import classesPrincipales.JoueurChangeSaMain;
import classesPrincipales.Rarete;
import logic.Serveur;

public class ConsulterEchange {
	private Scene echange;
	private Stage primaryStage;
	
	private Client clientPrincipal;
	private Client clientSecondaire;
	
	private Carte carteDemandee;
	private Carte carteAEchangerClient2;
	
	private HBox top;
	HBox boutons = new HBox();
	private BorderPane contener;
	private ImageView flecheView;

	private EventHandler<? super MouseEvent> flecheHandlerInitial;
	
	/**
	 * Constructor for the ConsulterEchange class.
	 * Initializes the user interface for consulting an exchange proposal, including loading images and card details.
	 * @param pm The primary stage of the application.
	 * @param cp The main client instance.
	 * @param me The message containing the exchange details.
	 */
	public ConsulterEchange(Stage pm, Client cp,MessageEchange me)
	{
		primaryStage = pm;
		clientPrincipal = cp;

		clientPrincipal.getServeur().recupererImages("images_cartes","images_personnalisees");

		primaryStage.setTitle("K-CARTES - Consultation échange");
		contener = new BorderPane();
		echange = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		carteDemandee = RequetesBaseDeDonnees.getCarteWithId(me.getCarteQueDemandeClient(), 100, false, false, clientPrincipal);
		carteAEchangerClient2 = RequetesBaseDeDonnees.getCarteWithId(me.getIdCarteClientDemandeur(), 100, false, false, clientPrincipal);
		clientSecondaire = me.getClientDemandeur();
		
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		Label titrePropositionEchange = new Label("Proposition d'echange de "+clientSecondaire.getNomUtilisateur());
		titrePropositionEchange.styleProperty().bind(
            echange.widthProperty()
                     .multiply(30.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(echange.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(titrePropositionEchange, new Insets(20,0,0,0));
	    	
	    	flecheHandlerInitial = event -> {
	    	    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	    	    alert.setTitle("Refuser l'échange");
	    	    alert.setHeaderText("Quitter vous fera refuser l'échange automatiquement ?"
	    	            + "\n Êtes-vous sur de vouloir quitter ?");
	
	    	    ButtonType boutonConfirmer = new ButtonType("Quitter et refuser");
	    	    ButtonType boutonAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
	
	    	    alert.getButtonTypes().setAll(boutonConfirmer, boutonAnnuler);
	
	    	    DialogPane dialogPane = alert.getDialogPane();
	    	    dialogPane.applyCss();
	
	    	    ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
	    	    if (buttonBar != null) {
	    	        buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
	    	        buttonBar.setStyle("-fx-alignment: center;");
	    	    }
	
	    	    alert.showAndWait().ifPresent(reponse -> {
	    	        if (reponse == boutonConfirmer) {
						clientPrincipal.getServeur().reponseEchangerCarte(""+carteDemandee.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId(),"false","false");
	    	            EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	    	            primaryStage.setScene(ea.getSceneEcranAccueil());
	    	        }
	    	    });
	    	};
	
	    	flecheView.setOnMouseClicked(flecheHandlerInitial);

	    	
	    	top.getChildren().addAll(revenirFleche,titrePropositionEchange);
		
		contener.setTop(top);
		carteAEchanger();
		accepterOuRefuser();
		
	}
	
	
	/**
	 * Displays the cards involved in the exchange.
	 * Sets up the center view with the player's card, the opponent's card, and a button to consult the collection.
	 */
	public void carteAEchanger() 
	{
		boutons.setDisable(false);
		top.getChildren().get(0).setVisible(true);
		
		Image echangeI = new Image(getClass().getResourceAsStream("logos/echange.png"));
	    	ImageView echangeV = new ImageView(echangeI);
	    	echangeV.fitWidthProperty().bind(echange.widthProperty().multiply(32).divide(900)); 
	    	echangeV.fitHeightProperty().bind(echangeV.fitWidthProperty());
	    	
	    	
	    	Label carteClient1 = new Label("        Votre carte       ");
	    	carteClient1.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(15.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
			
		Label carteClient2 = new Label("La carte de l'autre joueur");
		carteClient2.styleProperty().bind(
            echange.widthProperty()
                     .multiply(15).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
	    	
	    	carteDemandee.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(110.0 / 640.0)
		        );
	    	
	    	carteAEchangerClient2.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(110.0 / 640.0)
		        );
	    	
	    	VBox c1 = new VBox(20,carteClient1,carteDemandee.getSPCarte());
	    	c1.setAlignment(Pos.CENTER);
	    	VBox c2 = new VBox(20,carteClient2,carteAEchangerClient2.getSPCarte());
	    	c2.setAlignment(Pos.CENTER);
	    	
	    	HBox cartesPlusLogoAleatoire = new HBox(40,c1,echangeV,c2);
	    	cartesPlusLogoAleatoire.setAlignment(Pos.CENTER);
	    	
	    	
	    	HBox revenirFleche = new HBox();
		    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheViewCollection = new ImageView(fleche);
	    	flecheViewCollection.setPickOnBounds(true);
	    	
	    	flecheViewCollection.fitWidthProperty().bind(echange.widthProperty().multiply(40.0).divide(900));
	    	flecheViewCollection.fitHeightProperty().bind(flecheViewCollection.fitWidthProperty());
	    	
	    	
	    	HBox revenirFlecheFantome = new HBox();
		   
	    	ImageView flecheViewFantomeCollection = new ImageView(fleche);
	    	flecheViewFantomeCollection.setPickOnBounds(true);
	    	
	    	flecheViewFantomeCollection.fitWidthProperty().bind(echange.widthProperty().multiply(40.0).divide(900));
	    	flecheViewFantomeCollection.fitHeightProperty().bind(flecheViewCollection.fitWidthProperty());
	    	flecheViewFantomeCollection.setVisible(false);
	    	
	    	
	    	EcranAccueil.addHoverScale(flecheViewCollection, 1.15, 200);
	    	flecheViewCollection.setOnMouseClicked( event ->{
	    		carteAEchanger();
	    	});
	
	    	revenirFlecheFantome.getChildren().add(flecheViewFantomeCollection);
	    	revenirFleche.getChildren().add(flecheViewCollection);
	    	
	    	VBox collection = Collection.genererCollection("collection",
					echange,
					primaryStage,
					clientPrincipal,
					new JoueurChangeSaMain(),
					contener,new ProposerEchange(),
					new Client());
	    	
	    	HBox collectionPlusretour = new HBox(30,flecheViewCollection,collection,flecheViewFantomeCollection);
	    	collectionPlusretour.setAlignment(Pos.TOP_CENTER);
	    	
    	
    	// Refuse button (red)
        Button btnConsulterCollection = new Button();
        String styleRefuser = "-fx-background-color: #FFCE69;" +
	            "-fx-text-fill: white;" +
	            "-fx-font-weight: bold;" +
	            "-fx-background-radius: 8;";
        btnConsulterCollection.setStyle(styleRefuser);
        btnConsulterCollection.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	btnConsulterCollection.setStyle(styleRefuser +"-fx-background-color: #DFB35C;-fx-text-fill: #D1D1D1;");
	        else
	        	btnConsulterCollection.setStyle(styleRefuser);
	    });
        btnConsulterCollection.setEffect(Historique.creerOmbre());
        
        btnConsulterCollection.prefWidthProperty().bind(
    	        echange.widthProperty().multiply(300.0 / 1200.0)
    	    );
        btnConsulterCollection.prefHeightProperty().bind(
    	        echange.heightProperty().multiply(60.0 / 900.0)
    	    );
        Label btnConsulterCollectionLabel = new Label("Consulter votre collection");
        btnConsulterCollectionLabel.styleProperty().bind(
            echange.widthProperty()
                    .multiply(15).divide(900)
                    .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
        btnConsulterCollection.setGraphic(btnConsulterCollectionLabel);
        btnConsulterCollection.setOnAction(e -> {
        		top.getChildren().get(0).setVisible(false);
        		boutons.setDisable(true);
        		contener.setCenter(collectionPlusretour);
        	
        });
	    	
	    	
	    	VBox cartesPlusBoutonCollection = new VBox(40,cartesPlusLogoAleatoire,btnConsulterCollection);
	    	cartesPlusBoutonCollection.setAlignment(Pos.CENTER);
	
	    	contener.setCenter(cartesPlusBoutonCollection);
	}
	
	
	/**
	 * Sets up the acceptance and refusal logic.
	 * Creates the buttons to accept or refuse the exchange and handles the verification of card ownership.
	 */
	public void accepterOuRefuser()
	{
        // Accept button (green)
        Button btnAccepter = new Button();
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

        btnAccepter.prefWidthProperty().bind(
	        echange.widthProperty().multiply(300.0 / 1200.0)
	    );
        btnAccepter.prefHeightProperty().bind(
	        echange.heightProperty().multiply(60.0 / 900.0)
	    );
        Label accepterLabel = new Label("Accepter");
        accepterLabel.styleProperty().bind(
            echange.widthProperty()
                    .multiply(15).divide(900)
                    .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
        btnAccepter.setGraphic(accepterLabel);
        btnAccepter.setOnAction(e -> {
        	Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	        alert.setTitle("Accepter l'échange");
	        alert.setHeaderText("Êtes-vous sur de vouloir accepter l'échange ?");
	
	        ButtonType boutonConfirmer = new ButtonType("Accpeter l'échange");
	        ButtonType boutonAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
	
	        alert.getButtonTypes().setAll(boutonConfirmer, boutonAnnuler);
	
	        DialogPane dialogPane = alert.getDialogPane();
	        dialogPane.applyCss();
	
	        ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
	        if (buttonBar != null) {
	            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
	            buttonBar.setStyle("-fx-alignment: center;"); 
	        }
	
	        alert.showAndWait().ifPresent(reponse -> {
	            if (reponse == boutonConfirmer) {
	            	clientPrincipal.getServeur().reponseEchangerCarte(""+carteDemandee.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId(),"true","false");
	            	
					if(carteDemandee.getId()>50)
					{
						clientPrincipal.suppresionCarteHorsCollection(carteDemandee);
					}else
					{
						clientPrincipal.suppressionCarteCollection(carteDemandee.getId());
					}
					

					if(carteAEchangerClient2.getId()>50)
					{
						clientPrincipal.obtientUneCarteHorsCollection(carteAEchangerClient2);
					}else
					{
						clientPrincipal.obtientUneCarte(carteAEchangerClient2);
					}
	            	
	            	
	            	EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	            	primaryStage.setScene(ea.getSceneEcranAccueil());
	            }
	        });
        });

        
        // Refuse button (red)
        Button btnRefuser = new Button();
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
        
        btnRefuser.prefWidthProperty().bind(
    	        echange.widthProperty().multiply(300.0 / 1200.0)
    	    );
        btnRefuser.prefHeightProperty().bind(
    	        echange.heightProperty().multiply(60.0 / 900.0)
    	    );
        Label refuserLabel = new Label("Refuser");
        refuserLabel.styleProperty().bind(
            echange.widthProperty()
                    .multiply(15).divide(900)
                    .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
        btnRefuser.setGraphic(refuserLabel);
        btnRefuser.setOnAction(e -> {
	        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
	        alert.setTitle("Refuser l'échange");
	        alert.setHeaderText("Êtes-vous sur de vouloir refuser l'échange ?");
	
	        ButtonType boutonConfirmer = new ButtonType("Refuser l'échange");
	        ButtonType boutonAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
	
	        alert.getButtonTypes().setAll(boutonConfirmer, boutonAnnuler);
	
	        DialogPane dialogPane = alert.getDialogPane();
	        dialogPane.applyCss();
	
	        ButtonBar buttonBar = (ButtonBar) dialogPane.lookup(".button-bar");
	        if (buttonBar != null) {
	            buttonBar.setButtonOrder(ButtonBar.BUTTON_ORDER_NONE); 
	            buttonBar.setStyle("-fx-alignment: center;"); 
	        }
	
	        alert.showAndWait().ifPresent(reponse -> {
	            if (reponse == boutonConfirmer) {
					clientPrincipal.getServeur().reponseEchangerCarte(""+carteDemandee.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId(),"false","false");
	            	EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	            	primaryStage.setScene(ea.getSceneEcranAccueil());
	            }
	        });
        });
        
        
        String descriptionEchange = "Le joueur vous propose la carte "+(carteAEchangerClient2.getId())+ 
        		" en échange de la carte "+(carteDemandee.getId())+" de votre collection. ";
        
        boolean verifierSiLeClientPossedeLaCartePourErreur = true;
        for(int k=0; k< clientPrincipal.getCollection().size();k++)
        {
        	if(clientPrincipal.getCollection().get(k).getRarete()!=Rarete.AUCUNE)
        	{
        		if(clientPrincipal.getCollection().get(k).getId()==carteDemandee.getId())
        		{
        			verifierSiLeClientPossedeLaCartePourErreur = false;
        		}
        	}
        }
        
        
        Label erreurCarteManquante = new Label("Malheureusement, vous ne posseder plus la carte, donc vous êtes obligé de refuser.");
        erreurCarteManquante.styleProperty().bind(
            echange.widthProperty()
                    .multiply(18).divide(900)
                    .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #B00020; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );

        erreurCarteManquante.setVisible(false);
        erreurCarteManquante.setManaged(false);

        if (verifierSiLeClientPossedeLaCartePourErreur) {
            btnAccepter.setDisable(true);
            erreurCarteManquante.setVisible(true);
            erreurCarteManquante.setManaged(true);
			clientPrincipal.getServeur().reponseEchangerCarte(""+carteDemandee.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId(),"false","true");

            flecheView.removeEventHandler(MouseEvent.MOUSE_CLICKED, flecheHandlerInitial);

	         flecheView.setOnMouseClicked(event -> {
	             EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	             primaryStage.setScene(ea.getSceneEcranAccueil());
	         });
            
            btnRefuser.setOnAction(e -> {
                EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
                primaryStage.setScene(ea.getSceneEcranAccueil());
            });
            
            
        }
        
        Label labelDesEchange = new Label(descriptionEchange);
        labelDesEchange.styleProperty().bind(
            echange.widthProperty()
                    .multiply(20).divide(900)
                    .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );

        // HBox for the buttons
        boutons = new HBox(100, btnAccepter, btnRefuser);
        boutons.setAlignment(Pos.CENTER);
        
        VBox desEchangePlusBoutons = new VBox(40,labelDesEchange,erreurCarteManquante,boutons);
        desEchangePlusBoutons.setAlignment(Pos.CENTER);
        BorderPane.setMargin(desEchangePlusBoutons, new Insets(0,0,50,0));
        
        contener.setBottom(desEchangePlusBoutons);

        
	}
	
	
	/**
	 * Retrieves the scene for consulting the exchange.
	 * @return The JavaFX Scene object for the exchange consultation.
	 */
	public Scene getSceneConsulterEchange()
	{
		return echange;
	}

}