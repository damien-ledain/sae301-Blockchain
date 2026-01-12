package view;

import echange.MenuEchange;
import combat.MenuCombat;
import classesPrincipales.Rarete;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import classesPrincipales.EcranAccueil;
import classesPrincipales.Historique;
import classesPrincipales.Parametre;
import javafx.application.Platform;

public class BottomNavBarre {
	private HBox bottomNavBarre;
	private Client clientPrincipal;
	
    private BooleanProperty notificationCombat = new SimpleBooleanProperty(false);
    private BooleanProperty notificationEchange = new SimpleBooleanProperty(false);
    
    private final IntegerProperty compteurCombat = new SimpleIntegerProperty(0);
    private final IntegerProperty compteurEchange = new SimpleIntegerProperty(0);

	private Button combatB;
    private Button echangeB;

	
	/**
	 * Constructor for the BottomNavBarre class.
	 * Initializes the bottom navigation bar with buttons for Home, Combat, Exchange, History, and Settings.
	 * Binds notification properties and sets up event handlers for navigation.
	 * @param scene The current scene where the bar is displayed.
	 * @param primaryStage The main stage of the application.
	 * @param cp The main client instance.
	 * @param numeroPage The integer index of the active page (1: Home, 2: Combat, 3: Exchange, 4: History, 5: Settings).
	 */
	public BottomNavBarre(Scene scene,Stage primaryStage,Client cp,int numeroPage)
	{
		notificationCombat.bind(compteurCombat.greaterThan(0));
		notificationEchange.bind(compteurEchange.greaterThan(0));
		clientPrincipal = cp;
		clientPrincipal.setNewNavBarre(this);
		
		mettreAJourNotification();
		bottomNavBarre = new HBox ();
		bottomNavBarre.setStyle("""
			    -fx-background-color: linear-gradient(to bottom, #FFFFFF 0%, #FFFFFF 1%, #A8E6CF 3%, #A8E6CF 100%);
			""");
		bottomNavBarre.setPrefSize(900, 100);
		bottomNavBarre.setAlignment(Pos.CENTER);
		bottomNavBarre.spacingProperty().bind(scene.widthProperty().multiply(140).divide(900));	
		bottomNavBarre.minWidthProperty().bind(scene.widthProperty().multiply(900).divide(900));
		bottomNavBarre.minHeightProperty().bind(scene.heightProperty().multiply(100).divide(640));
		
		String styleButton = "-fx-border-radius: 10;-fx-border-width: 3;-fx-border-color: white;-fx-background-color: #D4F7E6;-fx-background-radius: 10; -fx-padding: 8; ";
		String styleButtonPage = "-fx-border-width: 3;-fx-background-radius: 10;-fx-border-color: #37966F;-fx-background-color: #D4F7E6; -fx-padding: 8; -fx-border-radius: 10;";
		String hoverStyle = "-fx-background-color: #A0D8FF;-fx-border-color: Blue;"; 
		
		Image accueil = new Image(getClass().getResourceAsStream("logos/accueil.png"));
    	ImageView accueilV = new ImageView(accueil);
    	accueilV.fitWidthProperty().bind(scene.widthProperty().multiply(40).divide(900)); 
    	accueilV.fitHeightProperty().bind(accueilV.fitWidthProperty());
    	Button accueilB = new Button();
    	accueilB.setGraphic(accueilV);
    	if(numeroPage==1)
    	{
        	accueilB.setStyle(styleButtonPage);
    		accueilB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	accueilB.setStyle(styleButtonPage + hoverStyle);
                } else {
                	accueilB.setStyle(styleButtonPage);
                }
            });
    	}else 
    	{
        	accueilB.setStyle(styleButton);
    		accueilB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	accueilB.setStyle(styleButton + hoverStyle);
                } else {
                	accueilB.setStyle(styleButton);
                }
            });
        	accueilB.setOnAction(e -> {
				clientPrincipal.setInMenuCombat(false);
				clientPrincipal.setInMenuEchange(false);
                EcranAccueil ecranAccueil = new EcranAccueil(primaryStage, clientPrincipal);
                primaryStage.setScene(ecranAccueil.getSceneEcranAccueil());
            });
    	}
    	

    	Image combat = new Image(getClass().getResourceAsStream("logos/combat.png"));
    	ImageView combatV = new ImageView(combat);
    	combatV.fitWidthProperty().bind(scene.widthProperty().multiply(40).divide(900)); 
    	combatV.fitHeightProperty().bind(combatV.fitWidthProperty());
    	combatB = new Button();

		if(!verifierSiJoueurPossedeCartePourDisableCombatEchange())
		{
			combatB.setDisable(true);
		}else if(clientPrincipal.getCollection().size()>99)
		{
			combatB.setDisable(true);
		}

    	combatB.setGraphic(combatV);
    	if(numeroPage==2)
    	{
        	combatB.setStyle(styleButtonPage);
	    	combatB.hoverProperty().addListener((obs, oldVal, newVal) -> {
	            if (newVal) {
	            	combatB.setStyle(styleButtonPage + hoverStyle);
	            } else {
	            	combatB.setStyle(styleButtonPage);
	            }
	        });
    	}else 
    	{
        	combatB.setStyle(styleButton);
    		combatB.hoverProperty().addListener((obs, oldVal, newVal) -> {
	            if (newVal) {
	            	combatB.setStyle(styleButton + hoverStyle);
	            } else {
	            	combatB.setStyle(styleButton);
	            }
	        });
    		combatB.setOnAction(e->{
    			if(!notificationCombat.get())
    			{
					clientPrincipal.setInMenuEchange(false);
    				MenuCombat menuCombat = new MenuCombat(primaryStage,clientPrincipal,0);
    				primaryStage.setScene(menuCombat.getSceneMenuCombat());
    			}else 
    			{
					clientPrincipal.setInMenuEchange(false);
    				MenuCombat menuCombat = new MenuCombat(primaryStage,clientPrincipal,1);
    				primaryStage.setScene(menuCombat.getSceneMenuCombat());
    			}
        	});
    	}
    	
    	
    	Image echange = new Image(getClass().getResourceAsStream("logos/echange.png"));
    	ImageView echangeV = new ImageView(echange);
    	echangeV.fitWidthProperty().bind(scene.widthProperty().multiply(40).divide(900)); 
    	echangeV.fitHeightProperty().bind(echangeV.fitWidthProperty());
    	echangeB = new Button();

		if(!verifierSiJoueurPossedeCartePourDisableCombatEchange())
		{
			echangeB.setDisable(true);
		}else if(clientPrincipal.getCollection().size()>99)
		{
			echangeB.setDisable(true);
		}

    	echangeB.setGraphic(echangeV);
    	
    	if(numeroPage==3)
    	{
    		echangeB.setStyle(styleButtonPage);
    		echangeB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	echangeB.setStyle(styleButtonPage + hoverStyle);
                } else {
                	echangeB.setStyle(styleButtonPage);
                }
            });
    	}else
    	{
    		echangeB.setStyle(styleButton);
    		echangeB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	echangeB.setStyle(styleButton + hoverStyle);
                } else {
                	echangeB.setStyle(styleButton);
                }
            });
        	echangeB.setOnAction(e->{
        		if(!notificationEchange.get())
        		{
					clientPrincipal.setInMenuCombat(false);
        			MenuEchange menuEchange = new MenuEchange(primaryStage,clientPrincipal,0);
            		primaryStage.setScene(menuEchange.getSceneMenuEchange());
        		}else
        		{
					clientPrincipal.setInMenuCombat(false);
        			MenuEchange menuEchange = new MenuEchange(primaryStage,clientPrincipal,1);
            		primaryStage.setScene(menuEchange.getSceneMenuEchange());
        		}
        		
        	});
    	}

    	
    	Image historique = new Image(getClass().getResourceAsStream("logos/historique.png"));
    	ImageView historiqueV = new ImageView(historique);
    	historiqueV.fitWidthProperty().bind(scene.widthProperty().multiply(40).divide(900)); 
    	historiqueV.fitHeightProperty().bind(historiqueV.fitWidthProperty());
    	Button historiqueB = new Button();
    	historiqueB.setGraphic(historiqueV);
    	if(numeroPage==4)
    	{
    		historiqueB.setStyle(styleButtonPage);
    		historiqueB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	historiqueB.setStyle(styleButtonPage + hoverStyle);
                } else {
                	historiqueB.setStyle(styleButtonPage);
                }
            });
    	}else
    	{
    		historiqueB.setStyle(styleButton);
    		historiqueB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	historiqueB.setStyle(styleButton + hoverStyle);
                } else {
                	historiqueB.setStyle(styleButton);
                }
            });
    		historiqueB.setOnAction(e->{
				clientPrincipal.setInMenuCombat(false);
				clientPrincipal.setInMenuEchange(false);
        		Historique historiqueS = new Historique(primaryStage,clientPrincipal);
        		primaryStage.setScene(historiqueS.getSceneHistorique());
        	});
    	}
    	
    	Image parametre = new Image(getClass().getResourceAsStream("logos/parametre.png"));
    	ImageView parametreV = new ImageView(parametre);
    	parametreV.fitWidthProperty().bind(scene.widthProperty().multiply(40).divide(900)); 
    	parametreV.fitHeightProperty().bind(parametreV.fitWidthProperty());
    	Button parametreB = new Button();
    	parametreB.setGraphic(parametreV);
    	if(numeroPage==5)
    	{
    		parametreB.setStyle(styleButtonPage);
    		parametreB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	parametreB.setStyle(styleButtonPage + hoverStyle);
                } else {
                	parametreB.setStyle(styleButtonPage);
                }
            });
    	}else
    	{
        	parametreB.setStyle(styleButton);
    		parametreB.hoverProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                	parametreB.setStyle(styleButton + hoverStyle);
                } else {
                	parametreB.setStyle(styleButton);
                }
            });
        	parametreB.setOnAction(e->{
				clientPrincipal.setInMenuCombat(false);
				clientPrincipal.setInMenuEchange(false);
        		Parametre parametreS = new Parametre(primaryStage,clientPrincipal);
        		primaryStage.setScene(parametreS.getSceneParametre());
        	});
    	}
    	

		bottomNavBarre.getChildren().addAll(accueilB,createButtonWithBadge(combatB,"combat"),createButtonWithBadge(echangeB,"echange"),historiqueB,parametreB);
	}
	
	/**
	 * Creates a button wrapper with a notification badge.
	 * Adds a red notification dot with a counter if needed.
	 * @param button The JavaFX button to wrap.
	 * @param quelBouton String identifier for the button type ("combat" or "echange").
	 * @return A StackPane containing the button and its badge.
	 */
	private StackPane createButtonWithBadge(Button button,String quelBouton) 
	{
	    StackPane container = new StackPane();

	    // button
	    container.getChildren().add(button);

	    // badge
	    Circle badge = new Circle(9);
	    badge.setStyle("-fx-fill: #FF3B30; -fx-stroke: white; -fx-stroke-width: 2;");
	    
	 	Label badgeLabel = new Label();
	    if(quelBouton.equals("combat"))
	    {
	 	    badgeLabel.textProperty().bind(compteurCombat.asString());
	    }else {
	 	    badgeLabel.textProperty().bind(compteurEchange.asString());
	    }
	   
	    
	    badgeLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11;");
	    StackPane badgePane = new StackPane(badge, badgeLabel);

	    if(quelBouton.equals("combat"))
	    {
		    	badgePane.setVisible(notificationCombat.get());
		    container.getChildren().add(badgePane);
		    notificationCombat.addListener((obs, oldV, newV) -> {
		    		badgePane.setVisible(newV);
		    });
	    
	    }else
	    {
	    		badgePane.setVisible(notificationEchange.get());
		    container.getChildren().add(badgePane);
		    notificationEchange.addListener((obs, oldV, newV) -> {
		    		badgePane.setVisible(newV);
		    });
	    }
	    
	    badgePane.setMouseTransparent(true);
	    StackPane.setMargin(badgePane, new Insets(0, 0, 60, 60));

	    return container;
	}

	/**
	 * Updates the notification counters for combat and exchange proposals.
	 * Uses Platform.runLater to ensure UI thread safety.
	 */
	public void mettreAJourNotification() {
		Platform.runLater(() -> {
			compteurCombat.set(clientPrincipal.getPropositionCombat().size());
			compteurEchange.set(clientPrincipal.getPropositionEchange().size());
		});
	}
	

	/**
	 * Checks if the player has any valid cards to participate in combat or exchange.
	 * @return True if the player has at least one card with a rarity other than AUCUNE, false otherwise.
	 */
	public boolean verifierSiJoueurPossedeCartePourDisableCombatEchange ()
	{
		for(Carte c : clientPrincipal.getMainJoueur())
		{
			if(c.getRarete() != Rarete.AUCUNE)
			{
				return true;
			}
		}
		return false;
	}



	// --- Reactivate the combat button ---
	/**
	 * Enables the combat button in the navigation bar.
	 */
	public void activerBoutonCombat() {
		combatB.setDisable(false);
	}

	// --- Reactivate the exchange button ---
	/**
	 * Enables the exchange button in the navigation bar.
	 */
	public void activerBoutonEchange() {
			echangeB.setDisable(false);
	}

	// --- Manually deactivate if necessary ---
	/**
	 * Disables the combat button in the navigation bar.
	 */
	public void desactiverBoutonCombat() {
		combatB.setDisable(true);
	}

	/**
	 * Disables the exchange button in the navigation bar.
	 */
	public void desactiverBoutonEchange() {
		echangeB.setDisable(true);
	}
	
	
	// --- Getters ---
	/**
	 * Retrieves the container HBox of the bottom navigation bar.
	 * @return The HBox containing the navigation buttons.
	 */
	public HBox getBottomNavBarre() {
		return bottomNavBarre;
	}

}