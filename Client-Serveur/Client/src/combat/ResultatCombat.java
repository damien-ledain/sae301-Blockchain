package combat;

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

public class ResultatCombat {
	private Scene combat;
	private Stage primaryStage;
	
	private Client clientPrincipal;
	private Carte carteTransferee;
	
	private boolean clientDeconnecte;
	
	HBox top;
	private BorderPane contener;
	
	private String vert = "#D4F7E6";
	private String rouge = "#FF868E";
	private String hoverRouge = "#D06970";
	
	/**
	 * Constructor for the ResultatCombat class.
	 * Initializes the result scene, determines the styling based on the match outcome, and loads the transferred card.
	 * * @param pm The primary stage of the application.
	 * @param cp The main client (user).
	 * @param carteTransfert The ID of the card being transferred (won or lost).
	 * @param combatGagne Boolean indicating if the player won the combat.
	 * @param clientDeconnecte Boolean indicating if the opponent disconnected.
	 */
	public ResultatCombat(Stage pm, Client cp,int carteTransfert, boolean combatGagne,boolean clientDeconnecte)
	{
		primaryStage = pm;
		clientPrincipal = cp;
		clientPrincipal.setEnCombat(false);
		Platform.runLater(() -> {
			primaryStage.setTitle("K-CARTES - Resultat du combat");
		});
		contener = new BorderPane();
		combat = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());

		clientPrincipal.changerMusique("bin/music/music.wav");

		this.clientDeconnecte = clientDeconnecte;
		carteTransferee = RequetesBaseDeDonnees.getCarteWithId(carteTransfert, 100, false, false, clientPrincipal);
		

		
		if(combatGagne)
		{
			contener.setStyle("-fx-background-color: linear-gradient(to right, "+vert+" 0%, #FFFFFF 10%, #FFFFFF 90%, "+vert+" 100%);");
		}else
		{
			contener.setStyle(" -fx-background-color: linear-gradient(to right, "+rouge+" 0%, #FFFFFF 20%, #FFFFFF 80%, "+rouge+" 100%);");
		}
		
		
		Label titreResCombat = new Label("Résultat du combat !");
		titreResCombat.styleProperty().bind(
            combat.widthProperty()
                     .multiply(30.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
        top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
        
        HBox revenirFleche = new HBox();
	    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(combat.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(titreResCombat, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {

	    		if(combatGagne)
	    		{
	    			if(carteTransferee.getId()<51)
	    			{
	    				clientPrincipal.obtientUneCarte(carteTransferee);
	    			}else
	    			{
	    				clientPrincipal.obtientUneCarteHorsCollection(carteTransferee);
	    			}
	    		}else
	    		{
	    			if(carteTransferee.getId()<51)
	    			{
	    				clientPrincipal.suppressionCarteCollection(carteTransfert);
	    			}else
	    			{
	    				clientPrincipal.suppresionCarteHorsCollection(carteTransferee);
	    			}
	    		}
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
            	primaryStage.setScene(ea.getSceneEcranAccueil());
	    });
	    	
	    	top.getChildren().addAll(revenirFleche,titreResCombat);
		
		contener.setTop(top);
		
		if(combatGagne)
		{
			resultatCombatGagne();
		}else
		{
			resultatCombatPerdu();
		}
		
		

	}
	
	/**
	 * Configures the user interface for a victorious combat result.
	 * Displays the won card, adds a button to return to the home screen, and starts a background animation.
	 */
	public void resultatCombatGagne() 
	{
	    	Label carteGagnee = new Label("  Carte gagnée ");
	    	carteGagnee.styleProperty().bind(
	            combat.widthProperty()
	                     .multiply(15.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );

	    	
	    	carteTransferee.tailleCarteProperty().bind(
	    			combat.widthProperty().multiply(120.0 / 640.0)
		 );

	    	
	    	VBox c1 = new VBox(20,carteGagnee,carteTransferee.getSPCarte());
	    	c1.setAlignment(Pos.CENTER);
	    	
	    	String res;
	    	if(!clientDeconnecte)
	    	{
	    		res = "Vous avez gagné le combat !! ";
	    	}else
	    	{
	    		res = "Vous avez gagné le combat, le joueur s'est déconnecté.";
	    	}
	    	

	    	Label combatGagne = new Label(res);
	    	combatGagne.styleProperty().bind(
	    			combat.widthProperty()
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
	    	        combat.widthProperty().multiply(400.0 / 1200.0)
	    	    );
	    	retourAccueil.prefHeightProperty().bind(
	    	    combat.heightProperty().multiply(80.0 / 900.0)
	    			);
			
	    	retourAccueil.setOnAction(event -> {
	    		if(carteTransferee.getId()<51)
    			{
    				clientPrincipal.obtientUneCarte(carteTransferee);
    			}else
    			{
    				clientPrincipal.obtientUneCarteHorsCollection(carteTransferee);
    			}
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
            	primaryStage.setScene(ea.getSceneEcranAccueil());
		});
	    	
	    	Label retour = new Label("Retourner à l'accueil");
	    	retour.styleProperty().bind(
	            combat.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #145A32; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	retourAccueil.setGraphic(retour);
	    	
	    	
	    	VBox cartePlusRetourAccueil = new VBox(40,c1,combatGagne,retourAccueil);
	    	cartePlusRetourAccueil.setAlignment(Pos.CENTER);
	    	
	    	
	    	contener.setCenter(cartePlusRetourAccueil);
	    	
	    	
	    	// Rectangle covering the whole screen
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
	 * Configures the user interface for a lost combat result.
	 * Displays the lost card and adds a button to return to the home screen.
	 */
	public void resultatCombatPerdu()
	{
	
		Label cartePerdu = new Label("  Carte perdue ");
		cartePerdu.styleProperty().bind(
	            combat.widthProperty()
	                     .multiply(15.0).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );

	    	carteTransferee.tailleCarteProperty().bind(
	    			combat.widthProperty().multiply(120.0 / 640.0)
		 );
	
	    	
	    	VBox c1 = new VBox(20,cartePerdu,carteTransferee.getSPCarte());
	    	c1.setAlignment(Pos.CENTER);
	
	    	Label combatPerdu = new Label("Vous avez perdu le combat");
	    	combatPerdu.styleProperty().bind(
	    			combat.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #145A32; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	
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
	    	        combat.widthProperty().multiply(400.0 / 1200.0)
	    	    );
	    	retourAccueil.prefHeightProperty().bind(
	    	    combat.heightProperty().multiply(80.0 / 900.0)
	    			);
			
	    	retourAccueil.setOnAction(event -> {
	    		if(carteTransferee.getId()<51)
    			{
    				clientPrincipal.suppressionCarteCollection(carteTransferee.getId());
    			}else
    			{
    				clientPrincipal.suppresionCarteHorsCollection(carteTransferee);
    			}
	    		EcranAccueil ea = new EcranAccueil(primaryStage, clientPrincipal);
	            primaryStage.setScene(ea.getSceneEcranAccueil());
		});
	    Label retour = new Label("Retourner à l'accueil");
	    retour.styleProperty().bind(
	            combat.widthProperty()
	                     .multiply(20).divide(900)
	                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
	        );
	    	retourAccueil.setGraphic(retour);
	    	
	    	
	    	VBox cartePlusRetourAccueil = new VBox(40,c1,combatPerdu,retourAccueil);
	    	cartePlusRetourAccueil.setAlignment(Pos.CENTER);
	    	
	    	
	    	contener.setCenter(cartePlusRetourAccueil);
	}
	
	/**
	 * Retrieves the Scene object for the combat result.
	 * * @return The JavaFX Scene containing the result view.
	 */
	public Scene getSceneResCombat()
	{
		return combat;
	}

}