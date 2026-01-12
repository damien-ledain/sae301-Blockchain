package classesPrincipales;

import java.util.ArrayList;

import echange.ProposerEchange;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import logic.Client;
import view.BottomNavBarre;
import logic.Serveur;
import view.Carte;

public class JoueurChangeSaMain {
	private Scene joueurChangement;
	private Client clientPrincipal;
	
	private ObservableList<Boolean> cartePourEchanger = FXCollections.observableArrayList();
	
	
	
	/**
	 * Default constructor for the JoueurChangeSaMain class.
	 */
	public JoueurChangeSaMain() {
	}

	
	/**
	 * Constructor that initializes the scene allowing the player to change their hand.
	 * Sets up the layout, the bottom navigation bar, the collection view, and the current hand display.
	 *
	 * @param primaryStage The primary stage of the application.
	 * @param cp The main client object containing user data.
	 */
	public JoueurChangeSaMain(Stage primaryStage,Client cp)
	{
		
		clientPrincipal = cp;
		primaryStage.setTitle("K-CARTES - Changer votre main");
		BorderPane contener = new BorderPane();
		joueurChangement = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		
		BottomNavBarre bottom = new BottomNavBarre(joueurChangement, primaryStage, clientPrincipal,0);

		HBox bottomNode = bottom.getBottomNavBarre();
		bottomNode.setDisable(true);

		contener.setBottom(bottomNode);
		
		
		for(int kk = 0; kk<5;kk++)
		{
			cartePourEchanger.add(false);
		}
		
		HBox centerJoueurChangeSaMain = new HBox(50,Collection.genererCollection("joueurChangement", 
				joueurChangement, 
				primaryStage,
				cp,
				this,
				contener,
				new ProposerEchange(),
				new Client()
				),creerLesCartesAChanger());
		centerJoueurChangeSaMain.setAlignment(Pos.CENTER);
		
		contener.setCenter(centerJoueurChangeSaMain);
		
		
		refresh(primaryStage, cp, contener);
		
		
		
		HBox top = new HBox(50);
        top.setAlignment(Pos.CENTER_LEFT);
		
		Label titreCreerCarte = new Label("Configurez Votre nouvelle main ici "+ clientPrincipal.getNomUtilisateur()+" !");
		titreCreerCarte.styleProperty().bind(
				joueurChangement.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
		
		HBox revenirFleche = new HBox();
		    
	    Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
	    	ImageView flecheView = new ImageView(fleche);
	    	flecheView.setPickOnBounds(true);
	    	
	    	flecheView.fitWidthProperty().bind(joueurChangement.widthProperty().multiply(40.0).divide(900));
	    	flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
	    	EcranAccueil.addHoverScale(flecheView, 1.15, 200);
	
	    	revenirFleche.getChildren().add(flecheView);
	    	
	    	HBox.setMargin(revenirFleche, new Insets(20,0,0,20));
	    	HBox.setMargin(titreCreerCarte, new Insets(20,0,0,0));
	    	
	    	revenirFleche.setOnMouseClicked(event -> {
	    		EcranAccueil ecranAccueil = new EcranAccueil(primaryStage, clientPrincipal);
		        primaryStage.setScene(ecranAccueil.getSceneEcranAccueil());
	        });
	    	
	    	top.getChildren().addAll(revenirFleche,titreCreerCarte);
	    	
	    	contener.setTop(top);

	}
	
	
	/**
	 * Creates the visual representation of the cards the player wants to change.
	 * Generates a VBox containing the player's current hand, allowing selection/deselection of cards.
	 *
	 * @return A VBox containing the interactive card elements.
	 */
	public VBox creerLesCartesAChanger()
	{
		VBox lesCinqCartes = new VBox(20);
		lesCinqCartes.setAlignment(Pos.CENTER);
		int tabOrdre[]= {2,3,1,4,0};
		
		ObservableList<Carte> cartes = FXCollections.observableArrayList();
		for(int kk =0;kk<5;kk++)
		{
			if(clientPrincipal.getMainJoueur().get(tabOrdre[kk]).getRarete()!=Rarete.AUCUNE)
			{
				cartes.add(EcranAccueil.copieCarte(clientPrincipal.getMainJoueur().get(tabOrdre[kk]),clientPrincipal));
				cartes.get(kk).setTailleCarte(120);
			}else
			{
				cartes.add(new Carte(120, false));
			}
			
		}
		
		ArrayList<StackPane> lesCartesDansStackPane = new ArrayList<StackPane>();
		
		for (int kk = 0; kk < 5; kk++) {
		    final int index = kk;
		    if (cartes.get(kk).getRarete() != Rarete.AUCUNE) {
		        StackPane tmp = new StackPane(cartes.get(index).getSPCarte());

		        String baseStyle = "-fx-border-radius: 17;" +
		                           "-fx-background-radius: 17;" +
		                           "-fx-border-width: 5;";

		        // Style based on selection
		        tmp.styleProperty().bind(
		            Bindings.createStringBinding(() -> {
		                boolean estSelectionnee = cartePourEchanger.get(index);
		                String couleur = estSelectionnee ? "red" : "blue";
		                return String.format(
		                    "-fx-background-color: %s;" +
		                    "-fx-border-color: %s;" +
		                    "%s", couleur, couleur, baseStyle
		                );
		            }, cartePourEchanger)
		        );

		        // Animated scale for hover (only if not selected)
		        tmp.setOnMouseEntered(event -> {
		            if (!cartePourEchanger.get(index)) {
		                EcranAccueil.playScaleTransition(tmp, 1.10, 200);
		            }
		        });

		        tmp.setOnMouseExited(event -> {
		            if (!cartePourEchanger.get(index)) {
		                EcranAccueil.playScaleTransition(tmp, 1.0, 200);
		            }
		        });

		        // Selection on click
		        tmp.setOnMouseClicked(event -> {
		            resetArrayCartePourEchanger();
		            cartePourEchanger.set(index, true);

		            // Reset all cards to scale 1.0
		            lesCartesDansStackPane.forEach(sp -> 
		                EcranAccueil.playScaleTransition(sp, 1.0, 150)
		            );

		            // Enlarge the selected card
		            EcranAccueil.playScaleTransition(tmp, 1.10, 200);
		        });

		        lesCartesDansStackPane.add(tmp);

		    } else {
		        StackPane tmp = new StackPane(cartes.get(index).getSPCarte());
		        tmp.setStyle("-fx-border-radius: 17;" +
		                     "-fx-background-radius: 17;" +
		                     "-fx-border-width: 5; -fx-border-color: transparent;");
		        cartes.get(kk).tailleCarteProperty().bind(
		            joueurChangement.widthProperty().multiply(120).divide(1200)
		        );
		        lesCartesDansStackPane.add(tmp);
		    }
		}
		
		HBox carteUne = new HBox(lesCartesDansStackPane.get(0));
		carteUne.setAlignment(Pos.CENTER);
		HBox carteDeuxEtTrois = new HBox(20,lesCartesDansStackPane.get(2),lesCartesDansStackPane.get(1));
		HBox carteQuatreEtCinq = new HBox(20,lesCartesDansStackPane.get(4),lesCartesDansStackPane.get(3));

		lesCinqCartes.getChildren().addAll(carteUne,carteDeuxEtTrois,carteQuatreEtCinq);
		
		return lesCinqCartes;
	}
	
	
	/**
	 * Refreshes the view by resetting selections and recreating the main components.
	 *
	 * @param primaryStage The primary stage.
	 * @param cp The client object.
	 * @param contener The BorderPane container to update.
	 */
	public void refresh(Stage primaryStage, Client cp, BorderPane contener) {
	    resetArrayCartePourEchanger();

	    HBox nouveauCenter = new HBox(
	        50,
	        Collection.genererCollection("joueurChangement", 
	        		joueurChangement,
	        		primaryStage, 
	        		cp,
	        		this,
	        		contener,
	        		new ProposerEchange(),
	        		new Client()),
	        creerLesCartesAChanger()
	    );
	    nouveauCenter.setAlignment(Pos.CENTER);

	    contener.setCenter(nouveauCenter);
	}
	
	
	
	/**
	 * Resets the list of selected cards for exchange.
	 * Sets all boolean values in the list to false.
	 */
	private void resetArrayCartePourEchanger() {
	    for (int i = 0; i < cartePourEchanger.size(); i++) {
	        cartePourEchanger.set(i, false);
	    }
	}
	
	/**
	 * Retrieves the list of booleans indicating which cards are selected for exchange.
	 *
	 * @return An ObservableList of booleans representing the selection state of each card.
	 */
	public ObservableList<Boolean> getCartePourEchanger()
	{
		return cartePourEchanger;
	}
	
	/**
	 * Gets the current scene of this view.
	 *
	 * @return The Scene object.
	 */
	public Scene getScene()
	{
		return this.joueurChangement;
	}

}