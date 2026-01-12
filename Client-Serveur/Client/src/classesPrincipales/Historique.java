package classesPrincipales;

import java.util.ArrayList;

import block.Block;
import block.BlockCombat;
import block.BlockCreationCarte;
import block.BlockDebloquageCarte;
import block.BlockEchange;
import block.BlockSuppressionCarte;
import javafx.beans.binding.Bindings;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import logic.Client;
import logic.RequetesBaseDeDonnees;
import view.BottomNavBarre;
import logic.Serveur;

public class Historique {
	private Scene historique;
	private Client clientPrincipal;
	private ObservableList<Block> historiqueJoueur = FXCollections.observableArrayList();
	private ArrayList<Block> currentHistorique = new ArrayList<>();
	private ObservableList<Boolean> boutonsActive;
	
	private ToggleButton combatsGagnesBoutton;
	private ToggleButton combatsPerdusBoutton;
	private ToggleButton echangesBoutton;
	private ToggleButton creationCarteBoutton;
	private ToggleButton debloquageCarteBouton;
	private ToggleButton suppressionCarteBouton;
	
	 String BUTTON_STYLE = "-fx-border-radius: 10; -fx-border-width: 2; -fx-border-color: transparent; "
		            + " -fx-background-radius: 10; -fx-padding: 10 20; "
		            + "-fx-font-size: 16px; -fx-text-fill: #37966F;";
	
	
	/**
	 * Constructor for the Historique class.
	 * Initializes the history scene, sets up the layout, creates the bottom navigation bar,
	 * and configures the event listeners for the filter buttons.
	 *
	 * @param primaryStage The primary stage of the application.
	 * @param cp The main client instance containing user data.
	 */
	public Historique(Stage primaryStage,Client cp)
	{
		this.clientPrincipal=cp;
		primaryStage.setTitle("K-CARTES - Historique");
		BorderPane contener = new BorderPane();
		historique = new Scene(contener,primaryStage.getScene().getWidth(),primaryStage.getScene().getHeight());
		
		contener.setStyle("""
			    -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
			""");
		BottomNavBarre bottom = new BottomNavBarre(historique, primaryStage, this.clientPrincipal,4);
		contener.setBottom(bottom.getBottomNavBarre());
		
		boutonsActive = FXCollections.observableArrayList(false,false,false,false,false,false);
		
		Label titre = new Label("Voici votre Historique "+clientPrincipal.getNomUtilisateur()+" !"); 
		titre.styleProperty().bind( historique.widthProperty() 
				.multiply(20.0).divide(900) .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial';"
							+ " -fx-font-weight: bold; -fx-text-fill: #36454F;"
							+ " -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);") ); 
			Separator separator = new Separator();
			separator.setStyle("-fx-background-color: #37966F; -fx-border-color: #37966F;");

		    ScrollPane scrollPane = recupScrollPane();
		    
			VBox hitoriqueLabelPlusScrollPane = new VBox(20,titre,separator,scrollPane);
			hitoriqueLabelPlusScrollPane.setAlignment(Pos.CENTER);
			hitoriqueLabelPlusScrollPane.setStyle("""
				    -fx-background-color: #D4F7E6; 
				    -fx-padding: 10 10; 
				    -fx-font-size: 16px;
				    -fx-background-radius: 10 10 0 0; 
				""");
			hitoriqueLabelPlusScrollPane.setEffect(creerOmbre());
			
			HBox historiquePlusBoutons = new HBox(50,hitoriqueLabelPlusScrollPane,creationBouttonsToggle());
			historiquePlusBoutons.setAlignment(Pos.CENTER);
	
			// Global container
			VBox navBarrePlusHistoriqueBox = new VBox(10, historiquePlusBoutons, bottom.getBottomNavBarre());
			navBarrePlusHistoriqueBox.setAlignment(Pos.CENTER);
			
			contener.setBottom(navBarrePlusHistoriqueBox);
			
			boutonsActive.addListener((ListChangeListener<Boolean>) change -> {
			    while (change.next()) {
			        if (change.wasUpdated() || change.wasReplaced() || change.wasAdded() || change.wasRemoved()) {      		 
			        	hitoriqueLabelPlusScrollPane.getChildren().set(2, recupScrollPane());
			        }
			    }
			});
	
		}
		
		/**
		 * Generates the ScrollPane containing the history blocks.
		 * Fetches the client's action history, filters it based on the active toggles,
		 * and wraps it in a responsive ScrollPane.
		 *
		 * @return A ScrollPane containing the filtered history items.
		 */
		public ScrollPane recupScrollPane()
		{
			VBox collectionVBox = new VBox();
			collectionVBox.setStyle("""
			    -fx-background-color: #D4F7E6; 
			    -fx-padding: 10 10; 
			    -fx-font-size: 16px;
			""");
			collectionVBox.setSpacing(10);
			collectionVBox.setPadding(new Insets(10));

			ArrayList<Block> tmpArrayServeur = clientPrincipal.getServeur().recupererActionClient(""+clientPrincipal.getId());
			ObservableList<Block> historiqueTmp = FXCollections.observableArrayList();

			for(Block b : tmpArrayServeur)
			{
				historiqueTmp.add(0, b);
			}
	
			historiqueJoueur = historiqueTmp;
			resetCurrentHistorique();
			

			HBox baseHistorique = new HBox();
	        
			Label debutHistorique = new Label("      Voici le début de votre historique magnifique ! "
					+ "\nSi vous voulez le visualiser, utilisez les filtres a droite ! ");
			
			debutHistorique.setTextFill(Color.web("#36454F"));
			debutHistorique.setEffect(new DropShadow(3, 1, 1, Color.rgb(0, 0, 0, 0.2)));
			
			
			debutHistorique.fontProperty().bind(
	    		    Bindings.createObjectBinding(
	    		        () -> Font.font("Arial", FontWeight.BOLD, baseHistorique.getWidth() * 20 / 700),
	    		        baseHistorique.widthProperty()
	    		    )
	    		);
			
			baseHistorique.setMinHeight(100);
	        baseHistorique.setPrefWidth(700);
	        baseHistorique.setEffect(creerOmbre());
		    
	        baseHistorique.setAlignment(Pos.CENTER);
	        baseHistorique.setStyle("-fx-background-radius: 10;-fx-background-color: white;");
	        baseHistorique.getChildren().addAll(debutHistorique);
			
			for(Block k : currentHistorique)
			{
				collectionVBox.getChildren().add(k.getContenerBlock());
			}
			
			collectionVBox.getChildren().addAll(baseHistorique);
			
			// --- ScrollPane that adapts exactly to the expected size ---
			ScrollPane scrollPane = new ScrollPane(collectionVBox);
			scrollPane.setFitToWidth(true);
			scrollPane.setFitToHeight(true);
			scrollPane.setStyle("-fx-background-color: transparent;");
	
			// Responsive bindings
			scrollPane.minWidthProperty().bind(historique.widthProperty().multiply(800).divide(1200));
			scrollPane.maxWidthProperty().bind(historique.widthProperty().multiply(800).divide(1200));
			scrollPane.minHeightProperty().bind(historique.heightProperty().multiply(600).divide(900));
			scrollPane.maxHeightProperty().bind(historique.heightProperty().multiply(600).divide(900));
			
			scrollPane.setStyle("""
				    -fx-background-color: #D4F7E6; 
				    -fx-background-radius: 10 10 0 0; 
				    -fx-padding: 10 10; 
				    -fx-font-size: 16px;
				""");
			
			DropShadow shadow = creerOmbre();
			scrollPane.setEffect(shadow);
			
			return scrollPane;
		}
		
		/**
		 * Resets and filters the current history list.
		 * Clears the currently displayed history and repopulates it based on the
		 * state of the filter toggle buttons (wins, losses, exchanges, etc.).
		 */
		public void resetCurrentHistorique()
		{
			currentHistorique.clear();
			for(Block k : historiqueJoueur)
			{
				if(k instanceof BlockCombat)
				{
					if(((BlockCombat) k).getGagnant() && boutonsActive.get(0))
					{
						currentHistorique.add(k);
					}
					if(!((BlockCombat) k).getGagnant() && boutonsActive.get(1))
					{
						currentHistorique.add(k);
					}
				}
				if(k instanceof BlockEchange && boutonsActive.get(2))
				{
					currentHistorique.add(k);
				}
				if(k instanceof BlockCreationCarte && boutonsActive.get(3))
				{
					currentHistorique.add(k);
				}
				if(k instanceof BlockDebloquageCarte && boutonsActive.get(4))
				{
					currentHistorique.add(k);
				}
				if(k instanceof BlockSuppressionCarte && boutonsActive.get(5))
				{
					currentHistorique.add(k);
				}
			}
		}
		
		
		/**
		 * Creates the vertical box containing the filter buttons.
		 * Initializes all toggle buttons for filtering history events and assigns
		 * their listeners to update the `boutonsActive` list.
		 *
		 * @return A VBox containing all the filter toggle buttons.
		 */
		public VBox creationBouttonsToggle()
		{
			VBox les6Boutons = new VBox(30);
			les6Boutons.setAlignment(Pos.CENTER);		
			combatsGagnesBoutton = creerButton("Combats gagnés","#82F3A0","#70D78C");
			combatsGagnesBoutton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(0, newVal);
			});
			
			combatsPerdusBoutton = creerButton("Combats perdus","#FF8484","#E27A7A");
			combatsPerdusBoutton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(1, newVal);
			});
			
			echangesBoutton = creerButton("Echanges","#FFC684","#DFB07A");
			echangesBoutton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(2, newVal);
			});
			
			creationCarteBoutton = creerButton("Cartes créées","#FFA2E7","#E595D0");
			creationCarteBoutton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(3, newVal);
			});
			
			debloquageCarteBouton = creerButton("Cartes débloquées","#F2FF79","#D7E46A");
			debloquageCarteBouton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(4, newVal);
			});
			
			suppressionCarteBouton = creerButton("Cartes supprimées","#E0E0E0","#CBCBCB");
			suppressionCarteBouton.selectedProperty().addListener((obs, oldVal, newVal) -> {
			    boutonsActive.set(5, newVal);
			});
			
			les6Boutons.getChildren().addAll(
					combatsGagnesBoutton,
					combatsPerdusBoutton,
					echangesBoutton,
					creationCarteBoutton,
					debloquageCarteBouton,
					suppressionCarteBouton
					);
	
			return les6Boutons;
		}
		
		/**
		 * Creates a standard drop shadow effect.
		 * The shadow is offset to the right and bottom, with a specific opacity to be clearly visible.
		 *
		 * @return A configured DropShadow object.
		 */
		public static DropShadow creerOmbre() {
		    DropShadow shadow = new DropShadow();
		    shadow.setRadius(10);
		    shadow.setOffsetX(6);  // offset to the right
		    shadow.setOffsetY(6);  // offset downwards
		    shadow.setColor(Color.rgb(0, 0, 0, 0.5)); // denser to be clearly visible
		    return shadow;
		}
		
		/**
		 * Helper method to create a styled ToggleButton.
		 * Configures the button's font, size, colors, and initial state.
		 *
		 * @param nomBouton The text to display on the button.
		 * @param color The base background color of the button.
		 * @param colorHover The background color when the mouse hovers over the button.
		 * @return A fully styled and configured ToggleButton.
		 */
		private ToggleButton creerButton(String nomBouton, String color, String colorHover)
		{
			
			Label nomBtn = new Label(nomBouton);
			
			nomBtn.fontProperty().bind(
				Bindings.createObjectBinding(
					() -> Font.font("Arial", FontWeight.BOLD, historique.getWidth() * 7 / 700),
					historique.widthProperty()
				)
			);
			
			ToggleButton newButton = new ToggleButton();
			newButton.setGraphic(nomBtn);
	
			newButton.prefWidthProperty().bind(
		        historique.widthProperty().multiply(175.0 / 1200.0)
		    );
			newButton.prefHeightProperty().bind(
		    		historique.heightProperty().multiply(40.0 / 900.0)
		    );
			
			String newStyle = BUTTON_STYLE+"-fx-background-color:" +color+";";
			
			newButton.setStyle(newStyle);
			
			newButton.hoverProperty().addListener((obs, oldVal, newVal) -> updateButtonStyle(newButton, color, colorHover));
			newButton.selectedProperty().addListener((obs, oldVal, newVal) -> updateButtonStyle(newButton, color, colorHover));
			updateButtonStyle(newButton, color, colorHover); // initial state
	
			newButton.setEffect(creerOmbre());
			
			return newButton;
		}
		
		/**
		 * Updates the visual style of a button based on its state.
		 * Adjusts the background color and shadow effect depending on whether the button
		 * is hovered or selected.
		 *
		 * @param button The ToggleButton to update.
		 * @param color The base color of the button.
		 * @param colorHover The hover color of the button.
		 */
		private void updateButtonStyle(ToggleButton button, String color, String colorHover) {
		    boolean hovered = button.isHover();
		    boolean selected = button.isSelected();
	
		    String base = BUTTON_STYLE + "-fx-background-color:" + color + ";";
	
		    if (hovered) {
		        base = BUTTON_STYLE + "-fx-background-color:" + colorHover + ";";
		    }
	
		    if (selected) {
		        InnerShadow innerShadow = new InnerShadow();
		        innerShadow.setOffsetX(2);
		        innerShadow.setOffsetY(2);
		        innerShadow.setRadius(8);
		        innerShadow.setColor(Color.rgb(0, 0, 0, 0.5));
	
		        button.setEffect(innerShadow);
		        button.setTranslateX(6);
		        button.setTranslateY(6);
		    } else {
		        button.setEffect(creerOmbre());
		        button.setTranslateX(0);
		        button.setTranslateY(0);
		    }
	
		    button.setStyle(base);
		}
		
		
		/**
		 * Gets the history scene.
		 *
		 * @return The Scene object representing the history view.
		 */
		public Scene getSceneHistorique()
		{
			return this.historique;
		}
	
	}