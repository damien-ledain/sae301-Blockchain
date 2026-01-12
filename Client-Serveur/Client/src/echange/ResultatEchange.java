package echange;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.Carte;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import classesPrincipales.Rarete;
import javafx.application.Platform;
import logic.Serveur;

public class ResultatEchange {
	private Scene echange;
	private Stage primaryStage;
	
	private Client clientPrincipal;
	
	private Carte carteDemandee;
	private Carte carteDeClient2;
	
	private boolean refusAutomatique;
	private boolean clientDeconnecte;
	
	HBox top;
	private BorderPane contener;
	
	private String vert = "#D4F7E6";
	private String rouge = "#FF868E";
	private String hoverRouge = "#D06970";
	
	private String styleEchangeRes = "-fx-background-radius: 10; -fx-padding: 10 10; " //"-fx-background-color: #D4F7E6; 
            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
	
	/**
	 * Constructor for the ResultatEchange class.
	 * Initializes the exchange result scene, setting up the stage, loading the involved cards, 
	 * and determining the background style based on the exchange outcome.
	 * @param pm The primary stage of the application.
	 * @param cp The main client instance.
	 * @param carteClientPrincipal The ID of the card provided by the main client.
	 * @param carteClient2 The ID of the card provided by the second client.
	 * @param echangeAccepte True if the exchange was accepted, false otherwise.
	 * @param erreurCarteInexistante True if the exchange failed due to a missing card.
	 * @param clientDeconnecte True if the exchange failed due to client disconnection.
	 */
	public ResultatEchange(Stage pm, Client cp,int carteClientPrincipal,int carteClient2, boolean echangeAccepte,boolean erreurCarteInexistante,boolean clientDeconnecte)
	{
		primaryStage = pm;
		Platform.runLater(() -> {
			primaryStage.setTitle("K-CARTES - Resultat de l'échange");
		});
		clientPrincipal = cp;
		contener = new BorderPane();
		echange = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		refusAutomatique = erreurCarteInexistante;
		this.clientDeconnecte = clientDeconnecte;
		carteDemandee = RequetesBaseDeDonnees.getCarteWithId(carteClientPrincipal, 100, false, false, clientPrincipal);
		carteDeClient2 = RequetesBaseDeDonnees.getCarteWithId(carteClient2, 100, false, false, clientPrincipal);
		
		
		
		
		
		if(echangeAccepte)
		{
			contener.setStyle("-fx-background-color: linear-gradient(to right, "+vert+" 0%, #FFFFFF 10%, #FFFFFF 90%, "+vert+" 100%);");
		}else
		{
			contener.setStyle(" -fx-background-color: linear-gradient(to right, "+rouge+" 0%, #FFFFFF 20%, #FFFFFF 80%, "+rouge+" 100%);");
		}
		
		
		Label titreResEchange = new Label("Résultat de l'échange");
		titreResEchange.styleProperty().bind(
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
	    	HBox.setMargin(titreResEchange, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
            	primaryStage.setScene(ea.getSceneEcranAccueil());
	    });
	    	
	    	top.getChildren().addAll(revenirFleche,titreResEchange);
		
		contener.setTop(top);
		
		if(echangeAccepte)
		{
			resultatEchangeAccepte();
		}else
		{
			resultatEchangeRefuse();
		}
		
		

	}
	
	/**
	 * Configures the user interface for an accepted exchange.
	 * Displays the exchanged cards, a success message, and a dynamic background animation.
	 */
	public void resultatEchangeAccepte() 
	{
		Image echangeI = new Image(getClass().getResourceAsStream("logos/echange.png"));
	    	ImageView echangeV = new ImageView(echangeI);
	    	echangeV.fitWidthProperty().bind(echange.widthProperty().multiply(32).divide(900)); 
	    	echangeV.fitHeightProperty().bind(echangeV.fitWidthProperty());
	    	
	    	
	    	Label carteClient1 = new Label("  Carte reçue ");
	    	carteClient1.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(15.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
			
		Label carteClient2 = new Label("Carte échangée");
			carteClient2.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(15).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	
	    	carteDemandee.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(120.0 / 640.0)
		        );
	    	
	    	carteDeClient2.tailleCarteProperty().bind(
		            echange.widthProperty().multiply(120.0 / 640.0)
		        );
	    	
	    	VBox c1 = new VBox(20,carteClient1,carteDemandee.getSPCarte());
	    	c1.setAlignment(Pos.CENTER);
	    	VBox c2 = new VBox(20,carteClient2,carteDeClient2.getSPCarte());
	    	c2.setAlignment(Pos.CENTER);
	    	
	    	HBox cartesPlusLogoAleatoire = new HBox(40,c2,echangeV,c1);
	    	cartesPlusLogoAleatoire.setAlignment(Pos.CENTER);
	    	
	    	Label echangeAccepte = new Label("L'échange a été accepté !!");
	    	echangeAccepte.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #145A32; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	
	    	
	    	String style = "-fx-background-color: #FFB552;" +
		            "-fx-text-fill: white;" +
		            "-fx-font-weight: bold;" +
		            "-fx-background-radius: 8;";
	    	
	    	Button retourAccueil = new Button();
	    	retourAccueil.setStyle(style);
	    	retourAccueil.setEffect(Historique.creerOmbre());
	    	retourAccueil.hoverProperty().addListener((obs, oldVal, newVal) -> {
		        if (newVal)
		        	retourAccueil.setStyle(style +"-fx-background-color: #D79846;-fx-text-fill: #D1D1D1;");
	    	        else
	    	        	retourAccueil.setStyle(style);
	    	    });
	    	retourAccueil.prefWidthProperty().bind(
	    	        echange.widthProperty().multiply(400.0 / 1200.0)
	    	    );
	    	retourAccueil.prefHeightProperty().bind(
	    	    echange.heightProperty().multiply(80.0 / 900.0)
	    			);
			
	    	retourAccueil.setOnAction(event -> {

				if(carteDemandee.getId()>50)
				{
					clientPrincipal.suppresionCarteHorsCollection(carteDemandee);
				}else
				{
					clientPrincipal.suppressionCarteCollection(carteDemandee.getId());
				}
	    		
				if(carteDeClient2.getId()>50)
				{
					clientPrincipal.obtientUneCarteHorsCollection(carteDeClient2);
				}else
				{
					clientPrincipal.obtientUneCarte(carteDeClient2);
				}
	    		
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
                primaryStage.setScene(ea.getSceneEcranAccueil());
		});
	    Label retour = new Label("Retourner à l'accueil");
	    retour.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #145A32; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	retourAccueil.setGraphic(retour);
	    	
	    	
	    	VBox cartesPlusRetourAccueil = new VBox(40,cartesPlusLogoAleatoire,echangeAccepte,retourAccueil);
	    	cartesPlusRetourAccueil.setAlignment(Pos.CENTER);
	    	
	    	
	    	contener.setCenter(cartesPlusRetourAccueil);
	    	
	    	
	    	// Rectangle covering the entire screen
	    	Rectangle bg = new Rectangle();
	    	bg.widthProperty().bind(contener.widthProperty());
	    	bg.heightProperty().bind(contener.heightProperty());

	    	// Base gradient
	    	bg.setFill(new LinearGradient(
	    	        0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
	    	        new Stop(0.00, Color.web("#6BFDAA")), 
    	            new Stop(0.35, Color.web("#C0FFDC")),  
    	            new Stop(0.50, Color.web("#E2FFEF")), 
    	            new Stop(0.55, Color.web("#C0FFDC")),
    	            new Stop(1.00, Color.web("#6BFDAA"))
	    	));

	    	// Place this rectangle behind EVERYTHING
	    	contener.getChildren().add(0, bg);
	    	
	    	SimpleDoubleProperty pos = new SimpleDoubleProperty(0);

	    	// Whenever "pos" changes, rebuild the gradient
	    	pos.addListener((obs, oldV, newV) -> {
	    	    double p = newV.doubleValue();

	    	    bg.setFill(new LinearGradient(
	    	            p, 0,
	    	            p + 1, 0,
	    	            true, CycleMethod.REPEAT,
	    	            new Stop(0.00, Color.web("#6BFDAA")), 
	    	            new Stop(0.35, Color.web("#C0FFDC")),
	    	            new Stop(0.50, Color.web("#E2FFEF")), 
	    	            new Stop(0.65, Color.web("#C0FFDC")),
	    	            new Stop(1.00, Color.web("#6BFDAA"))
	    	    ));
	    	});

	    	// Timeline: pos increases slowly from 0 -> 1 in a loop
	    	Timeline t = new Timeline(
	    	        new KeyFrame(Duration.ZERO, new KeyValue(pos, 0)),
	    	        new KeyFrame(Duration.seconds(2), new KeyValue(pos, 1))
	    	);

	    	t.setCycleCount(Animation.INDEFINITE);
	    	t.play();
	    	
	}
	
	/**
	 * Configures the user interface for a refused exchange.
	 * Displays the reason for the refusal (automatic, disconnection, or manual) and the cards involved.
	 */
	public void resultatEchangeRefuse()
	{
		
		
		carteDemandee.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(50.0 / 640.0)
	        );
    	
		carteDeClient2.tailleCarteProperty().bind(
	            echange.widthProperty().multiply(50.0 / 640.0)
	        );
		
		
		
		VBox zoneDeTexte = new VBox(40);
		zoneDeTexte.setAlignment(Pos.CENTER);
	    zoneDeTexte.setEffect(Historique.creerOmbre()); 
	    zoneDeTexte.setStyle(styleEchangeRes + "-fx-background-color: "+rouge+";");
	    
	    zoneDeTexte.minHeightProperty().bind(echange.heightProperty().multiply(500).divide(900));
	    zoneDeTexte.maxHeightProperty().bind(echange.heightProperty().multiply(500).divide(900));
	    
	    zoneDeTexte.minWidthProperty().bind(echange.widthProperty().multiply(400).divide(900));
	    zoneDeTexte.maxWidthProperty().bind(echange.widthProperty().multiply(400).divide(900));
	    
	    
	    Label explication;
	    
	    if(refusAutomatique)
	    {
	    	explication = new Label("Le joueur a refusé l'échange automatiquement que vous lui avez proposé de la carte "
		    		+carteDeClient2.getId()+" contre votre carte "+carteDemandee.getId()
		    		+" car au moment de l'échange, il ne possédait plus la carte demandée.");
	    }else if(clientDeconnecte)
	    {
	    		explication = new Label("Le client s'est déconnecté, l'échange a été refusé automatiquement");
	    }else
	    {
	    		explication = new Label("Le joueur a refusé l'échange que vous lui avez proposé de la carte "
	    	    		+carteDeClient2.getId()+" contre votre carte "+carteDemandee.getId());
	    }
	    zoneDeTexte.getChildren().add(explication);
	    
	    
	    explication.styleProperty().bind(
	        echange.widthProperty()
	                 .multiply(20).divide(900)
	                 .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );
	    explication.setWrapText(true);
	    
	    
	    
	    VBox zonePourCarte = new VBox(40);
	    zonePourCarte.setAlignment(Pos.CENTER);
	    zonePourCarte.setEffect(Historique.creerOmbre()); 
	    zonePourCarte.setStyle(styleEchangeRes+ "-fx-background-color: "+rouge+";");
	    
	    zonePourCarte.minHeightProperty().bind(echange.heightProperty().multiply(500).divide(900));
	    zonePourCarte.maxHeightProperty().bind(echange.heightProperty().multiply(500).divide(900));
	    
	    zonePourCarte.minWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    zonePourCarte.maxWidthProperty().bind(echange.widthProperty().multiply(300).divide(900));
	    
	    
	    
	    Image echangeI = new Image(getClass().getResourceAsStream("logos/close.png"));
	    	ImageView echangeV = new ImageView(echangeI);
	    	echangeV.fitWidthProperty().bind(echange.widthProperty().multiply(20).divide(900)); 
	    	echangeV.fitHeightProperty().bind(echangeV.fitWidthProperty());
	    	
	    	Label carteClient1 = new Label("        Votre carte       ");
	    	carteClient1.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(10.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
			
		Label carteClient2 = new Label("La carte de l'autre joueur");
		carteClient2.styleProperty().bind(
	        echange.widthProperty()
	                 .multiply(10).divide(900)
	                 .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	    );
		
		VBox c1 = new VBox(20,carteClient1,carteDemandee.getSPCarte());
	    	c1.setAlignment(Pos.CENTER);
	    	VBox c2 = new VBox(20,carteClient2,carteDeClient2.getSPCarte());
	    	c2.setAlignment(Pos.CENTER);
		
	
	    	HBox cartesPlusLogoAleatoire = new HBox(15,c1,echangeV,c2);
	    	cartesPlusLogoAleatoire.setAlignment(Pos.CENTER);
	
	    	Label titreEchangeRefuse = new Label("Échange refusé :");
	    	titreEchangeRefuse.styleProperty().bind(
		        echange.widthProperty()
		                 .multiply(20).divide(900)
		                 .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
		    );
	    	
	    	
	    	
	    	zonePourCarte.getChildren().addAll(titreEchangeRefuse,cartesPlusLogoAleatoire);
	    
	    
	    
	    HBox zones = new HBox(70,zoneDeTexte,zonePourCarte);
	    zones.setAlignment(Pos.CENTER);
	    
	    
	    String style = "-fx-background-color: "+rouge+";" +
	            "-fx-text-fill: white;" +
	            "-fx-font-weight: bold;" +
	            "-fx-background-radius: 8;";
    	
	    	Button retourAccueil = new Button();
	    	retourAccueil.setStyle(style);
	    	retourAccueil.setEffect(Historique.creerOmbre());
	    	retourAccueil.hoverProperty().addListener((obs, oldVal, newVal) -> {
		        if (newVal)
		        	retourAccueil.setStyle(style +"-fx-background-color: "+hoverRouge+";");
	    	        else
	    	        	retourAccueil.setStyle(style);
	    	    });
	    	retourAccueil.prefWidthProperty().bind(
	    	        echange.widthProperty().multiply(400.0 / 1200.0)
	    	    );
	    	retourAccueil.prefHeightProperty().bind(
	    	    echange.heightProperty().multiply(80.0 / 900.0)
	    			);
			
	    	retourAccueil.setOnAction(event -> {
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	            primaryStage.setScene(ea.getSceneEcranAccueil());
		});
	    Label retour = new Label("Retourner à l'accueil");
	    retour.styleProperty().bind(
	            echange.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	retourAccueil.setGraphic(retour);
	    
	    VBox center = new VBox(40,zones,retourAccueil);
	    center.setAlignment(Pos.CENTER);
	    
	    
	    
	    contener.setCenter(center);
	}
	
	/**
	 * Retrieves the scene displaying the result of the exchange.
	 * @return The JavaFX Scene object.
	 */
	public Scene getSceneResEchange()
	{
		return echange;
	}

}