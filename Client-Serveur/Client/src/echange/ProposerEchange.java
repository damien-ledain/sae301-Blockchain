package echange;

import javafx.animation.RotateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import view.Carte;
import classesPrincipales.Collection;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import classesPrincipales.JoueurChangeSaMain;
import classesPrincipales.Rarete;
import javafx.application.Platform;
import logic.Serveur;

public class ProposerEchange {
	private Scene echange;
	private Stage primaryStage;
	
	private Client clientPrincipal;
	private Client clientSecondaire;
	
	private Carte carteAEchangerClient1;
	private Carte carteAEchangerClient2;
	
	private BorderPane contener;
	private VBox right;
	private HBox top; 

	
	/**
	 * Default constructor for ProposerEchange.
	 * Creates an instance without initializing the UI components.
	 */
	public ProposerEchange(){
	}
	
	
	/**
	 * Constructor initializing the exchange proposal interface.
	 * Sets up the stage, loads necessary resources, and configures the layout including collections and navigation.
	 * @param pm The primary stage of the application.
	 * @param client1 The principal client (user).
	 * @param client2 The secondary client (opponent/partner).
	 */
	public ProposerEchange(Stage pm, Client client1, Client client2)
	{
		primaryStage = pm;
		
		primaryStage.setTitle("K-CARTES - Proposer un échange");
		contener = new BorderPane();
		echange = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		clientPrincipal = client1;
		clientSecondaire = client2;

		clientPrincipal.getServeur().recupererImages("images_cartes","images_personnalisees");
		
		clientPrincipal.setEnPropositionDEchange(this);
		
		carteAEchangerClient1 = new Carte(180,false);
		carteAEchangerClient1.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(95.0 / 640.0)
	        );
		carteAEchangerClient2 = new Carte(180,false);
		carteAEchangerClient2.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(95.0 / 640.0)
	        );

		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");

		Label titrePropositionEchange = new Label("Proposition d'un Echange a "+client2.getNomUtilisateur());
		titrePropositionEchange.styleProperty().bind(
            echange.widthProperty()
                     .multiply(30.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(echange.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(titrePropositionEchange, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    		MenuEchange menuEchange = new MenuEchange(primaryStage,clientPrincipal,0);
        		primaryStage.setScene(menuEchange.getSceneMenuEchange());
	    });
	    	
	    	top.getChildren().addAll(revenirFleche,titrePropositionEchange);
		
		contener.setTop(top);
		
		VBox collection1 = Collection.genererCollection("echange1",echange,primaryStage,clientPrincipal, new JoueurChangeSaMain(),contener,this, new Client());
		VBox collection2 = Collection.genererCollection("echange2",echange,primaryStage,clientPrincipal, new JoueurChangeSaMain(),contener,this,clientSecondaire);
		
		VBox left = new VBox(20,collection1,collection2);
		
		VBox.setMargin(collection1, new Insets(10,10,0,10));
		VBox.setMargin(collection2, new Insets(0,10,10,10));
		
		right = new VBox(30,new VBox(),new VBox());
		right.setAlignment(Pos.CENTER);
		BorderPane.setMargin(right, new Insets(0,60,0,0));
		
		carteAEchanger();
		
		
		contener.setLeft(left);
		contener.setRight(right);
		notificationsEnCours();
		
	}
	
	/**
	 * Updates the visual display of the cards selected for exchange.
	 * Configures styling and placement of the card images in the UI.
	 */
	public void carteAEchanger() 
	{
		Image echangeI = new Image(getClass().getResourceAsStream("logos/echange.png"));
	    	ImageView echangeV = new ImageView(echangeI);
	    	echangeV.fitWidthProperty().bind(echange.widthProperty().multiply(20).divide(900)); 
	    	echangeV.fitHeightProperty().bind(echangeV.fitWidthProperty());
	    	
	    	StackPane sp1 = new StackPane(carteAEchangerClient1.getSPCarte());
	    	StackPane sp2 = new StackPane(carteAEchangerClient2.getSPCarte());
	    	
	    	if(carteAEchangerClient1.getRarete()==Rarete.AUCUNE )
	    	{
	    		sp1.setStyle("-fx-border-color: transparent;"
	      	             + "-fx-border-width: 6 1 6 1;");
	    	}
	    	if(carteAEchangerClient2.getRarete()==Rarete.AUCUNE)
	    	{
	    		sp2.setStyle("-fx-border-color: transparent;"
	      	             + "-fx-border-width: 6 0 6 0;");
	    	}

	    	HBox cartesPlusLogoAleatoire = new HBox(15,sp1,echangeV,sp2);
	    	cartesPlusLogoAleatoire.setAlignment(Pos.CENTER);
	
	    	right.getChildren().set(0, cartesPlusLogoAleatoire);
	}
	
	
	/**
	 * Displays the proposal controls or status messages in the right panel.
	 * Shows the "Propose Exchange" button if cards are valid, or prompt text otherwise.
	 */
	public void notificationsEnCours()
	{
		contener.getLeft().setDisable(true);
		top.getChildren().get(0).setVisible(true);
	    VBox zoneDeTexte = new VBox(40);
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle("-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px; -fx-text-fill: #37966F;");
	    
	    zoneDeTexte.minHeightProperty().bind(echange.heightProperty().multiply(300).divide(900));
	    zoneDeTexte.maxHeightProperty().bind(echange.heightProperty().multiply(300).divide(900));
	    
	    zoneDeTexte.minWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    zoneDeTexte.maxWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    
	    zoneDeTexte.setPadding(new Insets(10));

	    right.getChildren().set(1, zoneDeTexte);

        Button btnProposerEchange = new Button("   Proposer l'échange   ");
        String style = "-fx-background-color: #FFB552;" +
	            "-fx-text-fill: white;" +
	            "-fx-font-weight: bold;" +
	            "-fx-background-radius: 8;";
        btnProposerEchange.setStyle(style);
        btnProposerEchange.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	btnProposerEchange.setStyle(style +"-fx-background-color: #D79846;-fx-text-fill: #D1D1D1;");
    	        else
    	        	btnProposerEchange.setStyle(style);
    	    });
        btnProposerEchange.setEffect(Historique.creerOmbre());
        
        btnProposerEchange.setOnAction(e -> {
        		if(!clientSecondaire.getEstBot())
        		{
					clientPrincipal.getServeur().envoyerDemandeEchangerCarte(""+carteAEchangerClient1.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId());
        			attendreReponseJoueur("En Attente de : "+clientSecondaire.getNomUtilisateur());
        		}else
        		{
        			clientPrincipal.getServeur().envoyerDemandeEchangerCarte(""+carteAEchangerClient1.getId(),""+clientSecondaire.getId(),""+carteAEchangerClient2.getId());
        		}
        		
        });
        
        Label descriptionEchange;
        
        if(carteAEchangerClient1.getRarete()==Rarete.AUCUNE || carteAEchangerClient2.getRarete()==Rarete.AUCUNE)
        {
	        	descriptionEchange = new Label("Veuillez sélectionner des cartes pour proposer un échange a "+clientSecondaire.getNomUtilisateur()+" !");
	            descriptionEchange.styleProperty().bind(
	                echange.widthProperty()
	                         .multiply(15.0).divide(900)
	                         .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	            );
	        btnProposerEchange.setDisable(true);
        }else
        {
        		
	        	descriptionEchange = new Label("Proposer d'échanger \""+carteAEchangerClient1.getTitre()+"\" de votre collection contre \""+ carteAEchangerClient2.getTitre()+"\" de "+clientSecondaire.getNomUtilisateur()+ " ?");
	        descriptionEchange.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(15.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
        }
 
        descriptionEchange.setWrapText(true);
        VBox.setMargin(descriptionEchange, new Insets(20));

        zoneDeTexte.getChildren().addAll(descriptionEchange,btnProposerEchange);
        zoneDeTexte.setAlignment(Pos.CENTER);
        
        right.getChildren().set(1, zoneDeTexte);
        
        contener.getLeft().setDisable(false);
		top.getChildren().get(0).setVisible(true);
        
	}
	
	/**
	 * Sets the UI to a waiting state while expecting a response from the other player.
	 * Displays a loading animation and a cancellation button.
	 * @param attente The status message to display.
	 */
	public void attendreReponseJoueur(String attente)
	{
		clientPrincipal.setEnAttenteEchange(true);
		
		VBox zoneDeTexte = new VBox(40);
		zoneDeTexte.setAlignment(Pos.CENTER);
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle("-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px; -fx-text-fill: #37966F;");
	    
	    zoneDeTexte.minHeightProperty().bind(echange.heightProperty().multiply(300).divide(900));
	    zoneDeTexte.maxHeightProperty().bind(echange.heightProperty().multiply(300).divide(900));
	    
	    zoneDeTexte.minWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    zoneDeTexte.maxWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    
	    
	    Label enAttente = new Label(attente);
		enAttente.styleProperty().bind(
	        echange.widthProperty()
	            .multiply(12.0).divide(900)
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
		
		String style = "-fx-background-color: #D4F7E6; -fx-background-radius: 10; -fx-padding: 10 10; "
	            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
		
		Button annulerProposerEchange = new Button("Annuler la proposition d'échange");
		annulerProposerEchange.setStyle(style+"-fx-background-color: #D2FFEB;");
		annulerProposerEchange.setEffect(Historique.creerOmbre());
		annulerProposerEchange.hoverProperty().addListener((obs, oldVal, newVal) -> {
	        if (newVal)
	        	annulerProposerEchange.setStyle(style +"-fx-background-color: #AAC3B7;");
	        else
	        	annulerProposerEchange.setStyle(style+"-fx-background-color: #D2FFEB;");
	    });
		
		annulerProposerEchange.setOnAction(event -> {
			
			clientPrincipal.setEnAttenteEchange(false);
			carteAEchangerClient1 = new Carte(180,false);
			carteAEchangerClient1.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(95.0 / 640.0)
		        );
			carteAEchangerClient2 = new Carte(180,false);
			carteAEchangerClient2.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(95.0 / 640.0)
		        );
			carteAEchanger();
			notificationsEnCours();
			clientPrincipal.getServeur().envoyerAnnulerDemandeEchangerCarte(""+clientSecondaire.getId());
	
		});
		
		if(attente.equals(clientSecondaire.getNomUtilisateur()+" consulte l'échange"))
		{
			annulerProposerEchange.setDisable(true);
		}
		
		zoneDeTexte.getChildren().addAll(enAttente,logo,annulerProposerEchange);
		
		Platform.runLater(() -> {
			right.getChildren().set(1, zoneDeTexte);
		});
	    
		contener.getLeft().setDisable(true);
		top.getChildren().get(0).setVisible(false);
	    
	}
	
	
	
	
	/**
	 * Sets the card selected by the principal client for the exchange.
	 * Updates the UI and notifications.
	 * @param c The card selected by the user.
	 */
	public void setCarteAEchangerClient1(Carte c)
	{
		carteAEchangerClient1 = c;
		carteAEchangerClient1.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(95.0 / 640.0)
	        );
		carteAEchanger();
		notificationsEnCours();
	}
	
	/**
	 * Sets the card selected from the secondary client's collection.
	 * Updates the UI and notifications.
	 * @param c The card selected from the opponent's deck.
	 */
	public void setCarteAEchangerClient2(Carte c)
	{
		carteAEchangerClient2 = c;
		carteAEchangerClient2.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(95.0 / 640.0)
	        );
		carteAEchanger();
		notificationsEnCours();
	}
	
	
	
	/**
	 * Updates the interface to reflect that the second player is currently consulting the exchange.
	 * Triggers the waiting screen with an appropriate message.
	 */
	public void joueur2ConsulteEchange()
	{
		attendreReponseJoueur(clientSecondaire.getNomUtilisateur()+" consulte l'échange");
	}
	
	/**
	 * Gets the ID of the secondary client.
	 * @return The ID of the second client.
	 */
	public int getIdClient2()
	{
		return clientSecondaire.getId();
	}
	
	/**
	 * Gets the primary stage of the application.
	 * @return The JavaFX Stage object.
	 */
	public Stage getPrimaryStage()
	{
		return primaryStage;
	}
	
	/**
	 * Gets the ID of the card offered by the principal client.
	 * @return The ID of the user's card.
	 */
	public int getIdCarteClient1()
	{
		return carteAEchangerClient1.getId();
	}
	
	/**
	 * Gets the ID of the card requested from the secondary client.
	 * @return The ID of the opponent's card.
	 */
	public int getIdCarteClient2()
	{
		return carteAEchangerClient2.getId();
	}
	
	/**
	 * Gets the scene object for the exchange proposal view.
	 * @return The JavaFX Scene object.
	 */
	public Scene getSceneEchange()
	{
		return this.echange;
	}
}