package view;
	
import java.io.File;

import javafx.animation.RotateTransition;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;
import logic.Client;
import classesPrincipales.Rarete;
	
	public class Carte {
	    private StackPane contenerCarte;
	    private int id;
	    private String titre;
	    private int pv;
	    private int atk;
	    private String cheminImage;
	    private Rarete rarete;
	    private String description;
	    private boolean estDansMain;
	
	    private DoubleProperty tailleCarteProperty;
	    private String couleurStyleCarte;
	    private String couleurStyleTxt;
	    private String couleurLogo;
	    private String couleurAutourLogo;
	    private boolean estRetournee;
	
	    private BorderPane faceVisible;
	    private BorderPane faceRetournee;
	   
	
	    /**
	     * Constructor for a generic or placeholder card.
	     * Initializes the card with a basic style and default logo.
	     * * @param taille The size factor of the card.
	     * @param estDansMain Indicates if the card is currently in the player's hand.
	     */
	    public Carte(double taille,boolean estDansMain)
	    {
		    	this.rarete = Rarete.AUCUNE;
		    	
		    	this.tailleCarteProperty = new SimpleDoubleProperty(taille);
		    	contenerCarte = new StackPane();
	        contenerCarte.setPadding(new Insets(8,10,6,10));
	        contenerCarte.setStyle("-fx-background-color:#F3F3F3 ;-fx-background-radius: 13;");
	
	        
	        contenerCarte.minWidthProperty().bind(tailleCarteProperty.add(40));
	        contenerCarte.maxWidthProperty().bind(tailleCarteProperty.add(40));
	        contenerCarte.minHeightProperty().bind(contenerCarte.minWidthProperty().add(5));
	        contenerCarte.maxHeightProperty().bind(contenerCarte.minWidthProperty().add(5));
	        
			Image logoPrincipal = new Image(getClass().getResourceAsStream("logos/gris.png"));
	    	ImageView logoPrincipalView = new ImageView(logoPrincipal);
	    	contenerCarte.getChildren().add(logoPrincipalView);
	    	
	    	logoPrincipalView.fitHeightProperty().bind(tailleCarteProperty);
	    	logoPrincipalView.fitWidthProperty().bind(tailleCarteProperty);
	    	
	    	
	        contenerCarte.setBorder(new Border(new BorderStroke(
	                Color.DARKGRAY, // outline color
	                BorderStrokeStyle.DASHED, // dashed style
	                new CornerRadii(10), // rounded corners (optional)
	                new BorderWidths(2), // stroke width
	                new Insets(2) // inner margin of the border
	        )));
	    	this.id = -1;
    	
	    }
	    
	    /**
	     * Main constructor to initialize a fully detailed card.
	     * Sets up properties, styles based on rarity, and builds the visual faces.
	     * * @param titre The title of the card.
	     * @param pv The health points of the card.
	     * @param atk The attack points of the card.
	     * @param cheminImage The file path or name of the card's image.
	     * @param rarete The rarity level of the card (determines colors).
	     * @param description The description text of the card.
	     * @param taille The size factor of the card.
	     * @param estRetournee Indicates if the card starts face down (flipped).
	     * @param estDansMain Indicates if the card is in the player's hand.
	     * @param id The unique identifier of the card.
	     * @param clientPrincipal The client instance managing resources (images).
	     */	
	    public Carte(String titre, int pv, int atk, String cheminImage, Rarete rarete, String description, double taille, boolean estRetournee,boolean estDansMain,int id,Client clientPrincipal) {
	
	        this.tailleCarteProperty = new SimpleDoubleProperty(taille);
	        this.titre = titre;
	        this.pv = pv;
	        this.atk = atk;
	        this.cheminImage = cheminImage;
	        this.rarete = rarete;
	        this.description = description;
	        this.estRetournee = estRetournee;
	        this.estDansMain = estDansMain;
	        this.id = id;

	        switch (rarete) {
	             case COMMUNE:
	                 couleurStyleCarte = "#A8E27B";
	                 couleurStyleTxt = "#6FC031";
	                 couleurLogo = "vert";
	                 couleurAutourLogo = "#CCFFCC";
	                 break;
	             case RARE:
	                 couleurStyleCarte = "#98E8FF";
	                 couleurStyleTxt = "#66B2FF";
	                 couleurLogo = "bleu";
	                 couleurAutourLogo = "#CCE5FF";
	                 break;
	             case EPIQUE:
	                 couleurStyleCarte = "#FF99FF";
	                 couleurStyleTxt = "#E5CCFF";
	                 couleurLogo = "violet";
	                 couleurAutourLogo = "#FCDCFF";
	                 break;
	             case MYTHIQUE:
	                 couleurStyleCarte = "#FF8686";
	                 couleurStyleTxt = "#FFBABA";
	                 couleurLogo = "rouge";
	                 couleurAutourLogo = "#FFCCCC";
	                 break;
	             case CREATEUR:
	                 couleurStyleCarte = "#FF9933";
	                 couleurStyleTxt = "#FFE095";
	                 couleurLogo = "orange";
	                 couleurAutourLogo = "#FFE5CC";
	                 break;
	             case LEGENDAIRE:
	                 couleurStyleCarte = "#FFFF66";
	                 couleurStyleTxt = "#FFE095";
	                 couleurLogo = "jaune";
	                 couleurAutourLogo = "#FFFF99";
	                 break;
			default:
				break;
	         }
	
	        contenerCarte = new StackPane();
	        contenerCarte.setPadding(new Insets(8,10,6,10));
	
	        contenerCarte.maxHeightProperty().bind(tailleCarteProperty);
	        contenerCarte.maxWidthProperty().bind(tailleCarteProperty);
	        contenerCarte.setRotationAxis(Rotate.Y_AXIS);
       
	        appliquerStylesCarte(contenerCarte);
	
	        construireFaces(clientPrincipal);
	        mettreAJourAffichage();
	        
	    }
	    
	    /**
	     * Gets the property representing the card size.
	     * * @return The DoubleProperty associated with the card size.
	     */
	    public DoubleProperty getTailleCarteProperty() {
	        return tailleCarteProperty;
	    }
	
	    /**
	     * Applies dynamic CSS styles to the card container.
	     * The style binds to the flipped state and the size property.
	     * * @param carte The StackPane representing the card container.
	     */
	    private void appliquerStylesCarte(StackPane carte) {
	        carte.styleProperty().bind(
	            Bindings.createStringBinding(() -> {
	                String couleurFond = estRetournee ? couleurAutourLogo : couleurStyleCarte;
	                return "-fx-background-color: " + couleurFond + ";" +
	                       "-fx-border-radius: 12;" +
	                       "-fx-background-radius: 15;" +
	                       "-fx-border-color: "+couleurStyleTxt+" ;" +
	                       "-fx-border-width: 3;";
	            }, tailleCarteProperty, new SimpleBooleanProperty(estRetournee))
	        );
	    }

	    
	    /**
	     * Utility method to generate text style using bindings.
	     * Adjusts border, radius, and padding based on the card size.
	     * * @param label The Label to apply the style to.
	     */
	    private void appliquerStylesTxt(Label label) {
	        DoubleBinding ratio = tailleCarteProperty.divide(200);
	        
	        var styleBinding = Bindings.createStringBinding(() -> {
	            double radius = Math.max(0, ratio.multiply(5).get());
	            double padding = Math.max(0, ratio.multiply(5).get());
	            return "-fx-background-color: " + couleurStyleTxt + ";" +
	                   "-fx-background-radius: " + radius + ";" +
	                   "-fx-border-color: black;" +
	                   "-fx-border-radius: " + radius + ";" +
	                   "-fx-padding: " + padding + ";";
	        }, ratio);

	        label.styleProperty().bind(styleBinding);
	    }
	    
	    /**
	     * Builds the visual components for both faces of the card.
	     * Constructs the visible face (front) and the ghost/flipped face (back).
	     * * @param clientPrincipal The client instance used to retrieve or cache images.
	     */
	    private void construireFaces(Client clientPrincipal) {
	        DoubleBinding ratio = tailleCarteProperty.divide(200);
	
	        // VISIBLE FACE
	        faceVisible = new BorderPane();
	        faceVisible.setPadding(new Insets(3,6,3,6));
	        faceVisible.maxHeightProperty().bind(tailleCarteProperty);
	        faceVisible.maxWidthProperty().bind(tailleCarteProperty);
	
	        // DropShadow effect linked to size
	        faceVisible.setEffect(new DropShadow(ratio.multiply(10).get(), Color.GRAY));
	
	        // --- Card Name ---
	        Label nomCarte = new Label(titre);
	        nomCarte.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(15).get()),
	                ratio
	            )
	        );
	        BorderPane.setAlignment(nomCarte, Pos.CENTER);
	        appliquerStylesTxt(nomCarte);
	        faceVisible.setTop(nomCarte);
	
	        // --- HP and ATK ---
	        Label pvCarte = new Label("PV : " + pv);
	        pvCarte.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	                ratio
	            )
	        );
	        appliquerStylesTxt(pvCarte);
	
	        Label atkCarte = new Label("ATQ : " + atk);
	        atkCarte.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	                ratio
	            )
	        );
	        appliquerStylesTxt(atkCarte);
	
	        VBox stats = new VBox(8, pvCarte, atkCarte);
	        stats.setAlignment(Pos.CENTER_LEFT);
	        stats.paddingProperty().bind(
	            Bindings.createObjectBinding(
	                () -> new Insets(0, 0, 0, ratio.multiply(5).get()),
	                ratio
	            )
	        );
	        faceVisible.setLeft(stats);
	
	        // --- Description ---
	        VBox desc = new VBox();
	        desc.paddingProperty().bind(
	            Bindings.createObjectBinding(
	                () -> new Insets(0, 0, 0, ratio.multiply(5).get()),
	                ratio
	            )
	        );
	
	        Label des = new Label("Description : \n");
	        des.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(10).get()),
	                ratio
	            )
	        );
	
	        Label descriptionCarte = new Label(description);
	        descriptionCarte.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Arial", FontPosture.ITALIC, ratio.multiply(10).get()),
	                ratio
	            )
	        );
	        descriptionCarte.setWrapText(true);
	        descriptionCarte.maxWidthProperty().bind(ratio.multiply(160));
	        
	        Label numeroCarte = new Label("Numéro carte : "+ id+"/50");
	        numeroCarte.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Arial", FontWeight.BOLD, ratio.multiply(7).get()),
	                ratio
	            )
	        );
	        numeroCarte.setMaxWidth(Double.MAX_VALUE);
	        numeroCarte.setAlignment(Pos.BOTTOM_RIGHT);
	
	        Line barre = new Line(0, 0, 0, 0);
	        barre.endXProperty().bind(ratio.multiply(195));
	        barre.setStroke(Color.BLACK);
	        barre.setStrokeWidth(2);
	
	        Region espaceur = new Region();
	        VBox.setVgrow(espaceur, Priority.ALWAYS);
	        
	        desc.getChildren().addAll(barre, des, descriptionCarte,espaceur,numeroCarte);
	        desc.setFillWidth(true);
	        desc.minHeightProperty().bind(ratio.multiply(80));
	        
	        faceVisible.setBottom(desc);
	
	        
	        // --- Main Image ---
			Image image;
			File imgChoisi;

			try {
				String nomFichier = cheminImage.replace(".png", "");
				int numeroC = Integer.parseInt(nomFichier);

				if (numeroC >= 1 && numeroC <= 50) {
					// Looks in images_cartes
					imgChoisi = new File("images_cartes/" + cheminImage);
				} else if (numeroC > 50) {
					// Looks in images_personnalisees
					imgChoisi = new File("images_personnalisees/" + cheminImage);
				} else {
					// Unlikely case, fallback
					imgChoisi = new File(cheminImage);
				}
			} catch (NumberFormatException ex) {
				// Not a number -> consider as absolute path
				if (cheminImage.contains(File.separator) || cheminImage.startsWith("C:") || cheminImage.startsWith("/")) {
					imgChoisi = new File(cheminImage);
				} else {
					// If it's a simple name that doesn't match rules, fallback to images_cartes
					imgChoisi = new File("images_cartes/" + cheminImage);
				}
			}

			// Loads the image and caches it
			if (clientPrincipal.getListeImages().containsKey(cheminImage)) {
				image = clientPrincipal.getListeImages().get(cheminImage);
			} else {
				image = new Image(imgChoisi.toURI().toString());
				clientPrincipal.getListeImages().put(cheminImage, image);
			}

			ImageView imageView = new ImageView(image);
			imageView.fitWidthProperty().bind(ratio.multiply(120));
			imageView.fitHeightProperty().bind(ratio.multiply(120));
			faceVisible.setRight(imageView);
	
	     // --- FLIPPED FACE (Ghost Structure + Logo) ---

	     // 1. Create the main container for the flipped face
	     faceRetournee = new BorderPane();
	     faceRetournee.prefWidthProperty().bind(faceVisible.maxWidthProperty());
	     faceRetournee.prefHeightProperty().bind(faceVisible.maxHeightProperty());
	     faceRetournee.setRotationAxis(Rotate.Y_AXIS);

	     // 2. Create a Ghost structure identical to the visible face
	     BorderPane faceFantome = new BorderPane();
	     // Copy padding to guarantee spacing
	     faceFantome.setPadding(faceVisible.getPadding()); 

	     // --- Recreation of VISIBLE FACE elements, but invisible ---

	     // Card Name
	     Label nomCarteFantome = new Label(titre);
	     nomCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     BorderPane.setAlignment(nomCarteFantome, Pos.CENTER);
	     appliquerStylesTxt(nomCarteFantome);
	     nomCarteFantome.setVisible(false); // 💡 Make invisible
	     faceFantome.setTop(nomCarteFantome);

	     // HP and ATK
	     Label pvCarteFantome = new Label("PV : " + pv);
	     pvCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     appliquerStylesTxt(pvCarteFantome);
	     pvCarteFantome.setVisible(false); // 💡 Make invisible

	     Label atkCarteFantome = new Label("ATQ : " + atk);
	     atkCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     appliquerStylesTxt(atkCarteFantome);
	     atkCarteFantome.setVisible(false); // 💡 Make invisible

	     VBox statsFantome = new VBox(8, pvCarteFantome, atkCarteFantome);
	     statsFantome.setAlignment(Pos.CENTER_LEFT);
	     statsFantome.paddingProperty().bind(
	         Bindings.createObjectBinding(
	             () -> new Insets(0, 0, 0, ratio.multiply(5).get()),
	             ratio
	         )
	     );
	     faceFantome.setLeft(statsFantome);

	     // Description
	     VBox descFantome = new VBox();
	     descFantome.paddingProperty().bind(
	         Bindings.createObjectBinding(
	             () -> new Insets(0, 0, 0, ratio.multiply(5).get()),
	             ratio
	         )
	     );

	     Label desFantome = new Label("Description : \n");
	     desFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(10).get()),
	             ratio
	         )
	     );
	     desFantome.setVisible(false); // 💡 Make invisible

	     Label descriptionCarteFantome = new Label(description);
	     descriptionCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Arial", FontPosture.ITALIC, ratio.multiply(10).get()),
	             ratio
	         )
	     );
	     
	     Label numeroCarteFantome = new Label("Numéro carte : "+ id+1+"/50");
	        numeroCarteFantome.fontProperty().bind(
	            Bindings.createObjectBinding(
	                () -> Font.font("Arial", FontWeight.BOLD, ratio.multiply(7).get()),
	                ratio
	            )
	        );
	     numeroCarteFantome.setMaxWidth(Double.MAX_VALUE);
	     numeroCarteFantome.setAlignment(Pos.CENTER_RIGHT);
	     numeroCarteFantome.setVisible(false);
	        
	     descriptionCarteFantome.setWrapText(true);
	     descriptionCarteFantome.setVisible(false); // 💡 Make invisible
	     descriptionCarteFantome.maxWidthProperty().bind(ratio.multiply(180));

	     Line barreFantome = new Line(0, 0, 0, 0);
	     barreFantome.endXProperty().bind(ratio.multiply(195));
	     barreFantome.setStroke(Color.BLACK);
	     barreFantome.setStrokeWidth(2);
	     barreFantome.setVisible(false); // 💡 Make invisible

	     descFantome.getChildren().addAll(barreFantome, desFantome, descriptionCarteFantome,numeroCarteFantome);
	     descFantome.minHeightProperty().bind(ratio.multiply(80));
	     faceFantome.setBottom(descFantome);

	     // Main Image (ghost)
	     ImageView imageViewFantome = new ImageView();
	     imageViewFantome.fitWidthProperty().bind(ratio.multiply(120));
	     imageViewFantome.fitHeightProperty().bind(ratio.multiply(120));
	     imageViewFantome.setVisible(false); // 💡 Make invisible
	     faceFantome.setRight(imageViewFantome);

	     // 3. Prepare the Logo
	     Image logoPrincipal;

		try {
			logoPrincipal = new Image(
				getClass().getResource("logos/" + couleurLogo + ".png").toExternalForm()
			);
		} catch (Exception e) {
			// 1x1 Transparent Image (placeholder)
			logoPrincipal = new Image(
				"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGNgYAAAAAMAASsJTYQAAAAASUVORK5CYII="
			);
		}
		ImageView logoPrincipalView = new ImageView(logoPrincipal);
		logoPrincipalView.fitHeightProperty().bind(ratio.multiply(175));
		logoPrincipalView.fitWidthProperty().bind(ratio.multiply(175));

	     // 4. Use a StackPane to layer the ghost structure and the logo
	     StackPane contenuRetourne = new StackPane();
	     contenuRetourne.getChildren().addAll(faceFantome, logoPrincipalView);

	     // 5. Place the StackPane in the BorderPane of the flipped face
	     faceRetournee.setCenter(contenuRetourne);
	    }
	
	    /**
	     * Updates the card display based on its state (flipped or visible).
	     * Clears the current content and adds the appropriate face.
	     */
	    private void mettreAJourAffichage() {
	        contenerCarte.getChildren().clear();
	        if (estRetournee) {
	            contenerCarte.getChildren().addAll(faceRetournee);
	            // Keep the style for the flipped face
	            appliquerStylesCarte(contenerCarte);
	        } else {
	            contenerCarte.getChildren().add(faceVisible);
	            appliquerStylesCarte(contenerCarte);
	        }
	    }

	    /**
	     * Performs the flip animation for the card.
	     * Animates the rotation and switches the content halfway through.
	     */
	    public void retournerCarte() {
	    	if(estRetournee)
	    	{
	    		
		        Duration dureeTotale = Duration.millis(600);
		        Duration dureeDemiRotation = dureeTotale.divide(2);
		
		        RotateTransition rotation1 = new RotateTransition(dureeDemiRotation, contenerCarte);
		        rotation1.setAxis(Rotate.Y_AXIS);
		        rotation1.setByAngle(90);
		
		        rotation1.setOnFinished(event -> {
		           
		        	this.estRetournee = !this.estRetournee;
		            mettreAJourAffichage();
		
		            RotateTransition rotation2 = new RotateTransition(dureeDemiRotation, contenerCarte);
		            rotation2.setAxis(Rotate.Y_AXIS);
		
		            rotation2.setFromAngle(-90);
		            rotation2.setToAngle(0);
		
		            contenerCarte.setRotate(-90);
		
		            rotation2.play();
		
		            rotation2.setOnFinished(e -> {
		                contenerCarte.setRotate(0);
		            });
		        });
		
		        rotation1.play();
	    	}
	    }
	
	    /**
	     * Returns the StackPane containing the card.
	     * * @return The main StackPane of the card.
	     */
	    public StackPane getSPCarte() {
	        return this.contenerCarte;
	    }

	    /**
	     * Returns the title of the card.
	     * * @return The card title.
	     */
	    public String getTitre() {
	        return titre;
	    }

	    /**
	     * Returns the health points (PV) of the card.
	     * * @return The health points.
	     */
	    public int getPv() {
	        return pv;
	    }

	    /**
	     * Returns the attack points (ATK) of the card.
	     * * @return The attack points.
	     */
	    public int getAtk() {
	        return atk;
	    }

	    /**
	     * Returns the image path of the card.
	     * * @return The image path string.
	     */
	    public String getCheminImage() {
	        return cheminImage;
	    }

	    /**
	     * Returns the description of the card.
	     * * @return The card description.
	     */
	    public String getDescription() {
	        return description;
	    }
	
	    /**
	     * Checks if the card is currently flipped (face down).
	     * * @return True if flipped, false otherwise.
	     */
	    public boolean getEstRetournee() {
	        return estRetournee;
	    }
	    
	    /**
	     * Checks if the card is in the player's hand.
	     * * @return True if in hand, false otherwise.
	     */
	    public boolean getEstDansMain() {
	        return estDansMain;
	    }

	    /**
	     * Sets whether the card is in the player's hand.
	     * * @param estDansMain True if in hand, false otherwise.
	     */
	    public void setEstDansMain(boolean estDansMain)
	    {
	    	this.estDansMain=estDansMain;
	    }

	    /**
	     * Returns the rarity of the card.
	     * * @return The rarity enum.
	     */
	    public Rarete getRarete()
	    {
	    	return this.rarete;
	    }
	    
	    /**
	     * Sets the flipped state of the card.
	     * * @param estRetournee True to set face down, false for face up.
	     */
	    public void setEstRetournee(boolean estRetournee)
	    {
	    	this.estRetournee = estRetournee;
	    }
	    
	    /**
	     * Returns the current size of the card.
	     * * @return The size value.
	     */
	    public double getTailleCarte() 
	    { 
	    	return tailleCarteProperty.get(); 
	    }

	    /**
	     * Sets the size of the card.
	     * * @param taille The new size value.
	     */
	    public void setTailleCarte(double taille)
	    {
	    	this.tailleCarteProperty.set(taille); 
	    }

	    /**
	     * Returns the size property for binding.
	     * * @return The DoubleProperty for size.
	     */
	    public DoubleProperty tailleCarteProperty() 
	    { 
	    	return tailleCarteProperty;
	    }
	    
	    /**
	     * Sets new health points for the card.
	     * * @param newPv The new health points.
	     */
	    public void setPv(int newPv)
	    {
	    	 	pv = newPv;
	    }

	    /**
	     * Sets a new image path for the card.
	     * * @param chemin The new image path.
	     */
		public void setCheminImage(String chemin) 
		{
    		this.cheminImage = chemin;
		}

		/**
		 * Returns the ID of the card.
		 * * @return The card ID.
		 */
		public int getId() {
			return id;
		}
	    
		/**
		 * Sets the ID of the card.
		 * * @param newId The new ID.
		 */
		public void setId(int newId) {
			id = newId;
		}
	    
	    
	}