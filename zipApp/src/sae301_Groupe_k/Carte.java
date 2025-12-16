	package sae301_Groupe_k;
	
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
	                Color.DARKGRAY, // couleur du contour
	                BorderStrokeStyle.DASHED, // style pointillé
	                new CornerRadii(10), // coins arrondis (facultatif)
	                new BorderWidths(2), // épaisseur du trait
	                new Insets(2) // marge intérieure du contour
	        )));
	    	this.id = -1;
    	
	    }
	    
	    	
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
	    
	
	    public DoubleProperty getTailleCarteProperty() {
	        return tailleCarteProperty;
	    }
	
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

	    
	    // Méthode utilitaire pour générer le style du texte avec bindings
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
	    
	    
	    private void construireFaces(Client clientPrincipal) {
	        DoubleBinding ratio = tailleCarteProperty.divide(200);
	
	        // FACE VISIBLE
	        faceVisible = new BorderPane();
	        faceVisible.setPadding(new Insets(3,6,3,6));
	        faceVisible.maxHeightProperty().bind(tailleCarteProperty);
	        faceVisible.maxWidthProperty().bind(tailleCarteProperty);
	
	        // Effet DropShadow lié à la taille
	        faceVisible.setEffect(new DropShadow(ratio.multiply(10).get(), Color.GRAY));
	
	        // --- Nom de la carte ---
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
	
	        // --- PV et ATK ---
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
	
	        
	        // --- Image principale ---
			Image image;
			File imgChoisi;

			try {
				String nomFichier = cheminImage.replace(".png", "");
				int numeroC = Integer.parseInt(nomFichier);

				if (numeroC >= 1 && numeroC <= 50) {
					// Cherche dans images_cartes
					imgChoisi = new File("images_cartes/" + cheminImage);
				} else if (numeroC > 50) {
					// Cherche dans images_personnalisee
					imgChoisi = new File("images_personnalisee/" + cheminImage);
				} else {
					// Cas improbable, fallback
					imgChoisi = new File(cheminImage);
				}
			} catch (NumberFormatException ex) {
				// Pas un nombre → considérer comme chemin absolu
				if (cheminImage.contains(File.separator) || cheminImage.startsWith("C:") || cheminImage.startsWith("/")) {
					imgChoisi = new File(cheminImage);
				} else {
					// Si jamais c’est un nom simple qui ne correspond pas aux règles, fallback sur images_cartes
					imgChoisi = new File("images_cartes/" + cheminImage);
				}
			}

			// Charge l’image et met en cache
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
	
	     // --- FACE RETOURNÉE (Structure Fantôme + Logo) ---

	     // 1. Créer le conteneur principal de la face retournée
	     faceRetournee = new BorderPane();
	     faceRetournee.prefWidthProperty().bind(faceVisible.maxWidthProperty());
	     faceRetournee.prefHeightProperty().bind(faceVisible.maxHeightProperty());
	     faceRetournee.setRotationAxis(Rotate.Y_AXIS);

	     // 2. Créer une structure Fantôme identique à la face visible
	     BorderPane faceFantome = new BorderPane();
	     // Copie du padding pour garantir l'espacement
	     faceFantome.setPadding(faceVisible.getPadding()); 

	     // --- Recréation des éléments de la FACE VISIBLE, mais invisibles ---

	     // Nom de la carte
	     Label nomCarteFantome = new Label(titre);
	     nomCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     BorderPane.setAlignment(nomCarteFantome, Pos.CENTER);
	     appliquerStylesTxt(nomCarteFantome);
	     nomCarteFantome.setVisible(false); // 💡 Rendre invisible
	     faceFantome.setTop(nomCarteFantome);

	     // PV et ATK
	     Label pvCarteFantome = new Label("PV : " + pv);
	     pvCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     appliquerStylesTxt(pvCarteFantome);
	     pvCarteFantome.setVisible(false); // 💡 Rendre invisible

	     Label atkCarteFantome = new Label("ATQ : " + atk);
	     atkCarteFantome.fontProperty().bind(
	         Bindings.createObjectBinding(
	             () -> Font.font("Impact", FontWeight.BOLD, ratio.multiply(17).get()),
	             ratio
	         )
	     );
	     appliquerStylesTxt(atkCarteFantome);
	     atkCarteFantome.setVisible(false); // 💡 Rendre invisible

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
	     desFantome.setVisible(false); // 💡 Rendre invisible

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
	     descriptionCarteFantome.setVisible(false); // 💡 Rendre invisible
	     descriptionCarteFantome.maxWidthProperty().bind(ratio.multiply(180));

	     Line barreFantome = new Line(0, 0, 0, 0);
	     barreFantome.endXProperty().bind(ratio.multiply(195));
	     barreFantome.setStroke(Color.BLACK);
	     barreFantome.setStrokeWidth(2);
	     barreFantome.setVisible(false); // 💡 Rendre invisible

	     descFantome.getChildren().addAll(barreFantome, desFantome, descriptionCarteFantome,numeroCarteFantome);
	     descFantome.minHeightProperty().bind(ratio.multiply(80));
	     faceFantome.setBottom(descFantome);

	     // Image principale (fantôme)
	     ImageView imageViewFantome = new ImageView();
	     imageViewFantome.fitWidthProperty().bind(ratio.multiply(120));
	     imageViewFantome.fitHeightProperty().bind(ratio.multiply(120));
	     imageViewFantome.setVisible(false); // 💡 Rendre invisible
	     faceFantome.setRight(imageViewFantome);

	     // 3. Préparer le Logo
	     Image logoPrincipal;

		try {
			logoPrincipal = new Image(
				getClass().getResource("logos/" + couleurLogo + ".png").toExternalForm()
			);
		} catch (Exception e) {
			// Image transparente 1x1 (placeholder)
			logoPrincipal = new Image(
				"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR4nGNgYAAAAAMAASsJTYQAAAAASUVORK5CYII="
			);
		}
		ImageView logoPrincipalView = new ImageView(logoPrincipal);
		logoPrincipalView.fitHeightProperty().bind(ratio.multiply(175));
		logoPrincipalView.fitWidthProperty().bind(ratio.multiply(175));

	     // 4. Utiliser un StackPane pour superposer la structure fantôme et le logo
	     StackPane contenuRetourne = new StackPane();
	     contenuRetourne.getChildren().addAll(faceFantome, logoPrincipalView);

	     // 5. Placer le StackPane dans le BorderPane de la face retournée
	     faceRetournee.setCenter(contenuRetourne);
	    }
	
	    private void mettreAJourAffichage() {
	        contenerCarte.getChildren().clear();
	        if (estRetournee) {
	            contenerCarte.getChildren().addAll(faceRetournee);
	            // On conserve le style pour la face retournée
	            appliquerStylesCarte(contenerCarte);
	        } else {
	            contenerCarte.getChildren().add(faceVisible);
	            appliquerStylesCarte(contenerCarte);
	        }
	    }

	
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
	
	    public StackPane getSPCarte() {
	        return this.contenerCarte;
	    }
	    public String getTitre() {
	        return titre;
	    }

	    public int getPv() {
	        return pv;
	    }

	    public int getAtk() {
	        return atk;
	    }

	    public String getCheminImage() {
	        return cheminImage;
	    }

	    public String getDescription() {
	        return description;
	    }
	
	    public boolean getEstRetournee() {
	        return estRetournee;
	    }
	    
	    public boolean getEstDansMain() {
	        return estDansMain;
	    }
	    public void setEstDansMain(boolean estDansMain)
	    {
	    	this.estDansMain=estDansMain;
	    }
	    public Rarete getRarete()
	    {
	    	return this.rarete;
	    }
	    
	
	    public void setEstRetournee(boolean estRetournee)
	    {
	    	this.estRetournee = estRetournee;
	    }
	    
	    public double getTailleCarte() 
	    { 
	    	return tailleCarteProperty.get(); 
	    }
	    public void setTailleCarte(double taille)
	    {
	    	this.tailleCarteProperty.set(taille); 
	    }
	    public DoubleProperty tailleCarteProperty() 
	    { 
	    	return tailleCarteProperty;
	    }
	    
	    public void setPv(int newPv)
	    {
	    	 	pv = newPv;
	    }

		public void setCheminImage(String chemin) 
		{
    		this.cheminImage = chemin;
		}

		public int getId() {
			return id;
		}
	    
		public void setId(int newId) {
			id = newId;
		}
	    
	    
	}
	
	
	
	
	
	
	
	
	
	