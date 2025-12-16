package sae301_Groupe_k;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.Client;
import view.BottomNavBarre;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class Parametre {
    private Scene parametre;
    private Client clientPrincipal;
  //https://www.youtube.com/watch?v=Se_BWFCTmw8&list=PLRF8PpF4RYheZ7yt2WqRN3vA3g-vZ0mqj&index=14

    public Parametre(Stage primaryStage, Client cp)
    {
    	clientPrincipal=cp;
        primaryStage.setTitle("K-CARTES - Paramètres");
        BorderPane contener = new BorderPane();
        parametre = new Scene(contener, primaryStage.getScene().getWidth(), primaryStage.getScene().getHeight());

        // ======== FOND DÉGRADÉ ========
        contener.setStyle("""
                -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
            """);

        // ======== STYLE DES BLOCS ========
        String styleBloc = """
            -fx-background-color: #f8fdfb;
            -fx-border-color: #b4e6d4;
            -fx-border-radius: 15;
            -fx-background-radius: 15;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 3);
            -fx-padding: 20;
        """;

        // ======== TITRE PRINCIPAL ========
        Label titre = new Label("Paramètres");
        titre.setFont(Font.font("Segoe UI", FontWeight.BOLD, 32));
        titre.setStyle("-fx-text-fill: #2c3e50;");
        titre.setAlignment(Pos.CENTER);

        VBox headerBox = new VBox(titre);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(30, 0, 20, 0));
        contener.setTop(headerBox);

        // ======== CONTENU PRINCIPAL ========
        VBox contenuPrincipal = new VBox(30);
        contenuPrincipal.setAlignment(Pos.CENTER);
        contenuPrincipal.setPadding(new Insets(20, 0, 40, 0));

        // --- SECTION AUDIO ---
        VBox audioBox = new VBox(15);
        audioBox.setAlignment(Pos.CENTER_LEFT);
        audioBox.setStyle(styleBloc);
        Label audioLabel = new Label("Audio");
        audioLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        HBox musiqueBox = new HBox(15);
        musiqueBox.setAlignment(Pos.CENTER_LEFT);
        Label musiqueLabel = new Label("Musique");
        Slider musiqueSlider = new Slider(0, 100, 50);
        ToggleButton musiqueToggle = new ToggleButton("On/Off");
        musiqueBox.getChildren().addAll(musiqueLabel, musiqueSlider, musiqueToggle);

        // INITIALISATION DES ELEMENTS DE L'UI SELON L'ETAT DU CLIENT

        // Volume
        double volumeClient = clientPrincipal.getMusiqueVolume(); // 0.0 → 1.0
        musiqueSlider.setValue(volumeClient * 100);

        // Bouton ON/OFF
        boolean active = clientPrincipal.isMusiqueActive();
        musiqueToggle.setSelected(active);
        musiqueToggle.setText(active ? "On" : "Off");

        HBox effetsBox = new HBox(15);
        effetsBox.setAlignment(Pos.CENTER_LEFT);
        Label effetsLabel = new Label("Effets sonores");
        Slider effetsSlider = new Slider(0, 100, 50);
        ToggleButton effetsToggle = new ToggleButton("On/Off");
        effetsBox.getChildren().addAll(effetsLabel, effetsSlider, effetsToggle);

        audioBox.getChildren().addAll(audioLabel, musiqueBox, effetsBox);

        // === CONTRÔLE DE LA MUSIQUE ===

        // Slider : volume (0 → 100)
        musiqueSlider.valueProperty().addListener((obs, oldV, newV) -> {
            if (clientPrincipal.getMediaPlayer() != null) {
                double vol = newV.doubleValue() / 100.0;
                clientPrincipal.getMediaPlayer().setVolume(vol);
                clientPrincipal.setMusiqueVolume(vol); // <-- mémorisation
            }
        });

        musiqueToggle.selectedProperty().addListener((obs, oldV, newV) -> {
            if (clientPrincipal.getMediaPlayer() == null) return;

            clientPrincipal.setMusiqueActive(newV); // <-- mémorisation

            if (newV) {
                musiqueToggle.setText("On");
                clientPrincipal.getMediaPlayer().play();
            } else {
                musiqueToggle.setText("Off");
                clientPrincipal.getMediaPlayer().pause();
            }
        });

        // --- SECTION THÈME ---
        VBox themeBox = new VBox(10);
        themeBox.setAlignment(Pos.CENTER_LEFT);
        themeBox.setStyle(styleBloc);
        Label themeLabel = new Label("Thème");
        themeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        ToggleGroup themeGroup = new ToggleGroup();
        RadioButton clair = new RadioButton("Mode clair");
        clair.setToggleGroup(themeGroup);
        clair.setSelected(true);
        RadioButton sombre = new RadioButton("Mode sombre");
        sombre.setToggleGroup(themeGroup);

        themeBox.getChildren().addAll(themeLabel, clair, sombre);
        
     // Couleur normale (ton styleBloc)
        String themeBoxNormal = styleBloc;

        // On va animer de #f8fdfb → #0a0a0a
        ObjectProperty<Color> bgColor = new SimpleObjectProperty<>(Color.web("#f8fdfb"));

        // Mise à jour du style en fonction de la couleur interpolée
        bgColor.addListener((obs, oldC, newC) -> {
            String rgb = String.format("#%02x%02x%02x",
                    (int) (newC.getRed() * 255),
                    (int) (newC.getGreen() * 255),
                    (int) (newC.getBlue() * 255)
            );

            themeBox.setStyle(
                "-fx-background-color: " + rgb + ";" +
                "-fx-border-color: #b4e6d4;" +
                "-fx-border-radius: 15;" +
                "-fx-background-radius: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 3);" +
                "-fx-padding: 20;"
            );
        });

        // Timeline vers sombre (presque noir)
        Timeline versSombre = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(bgColor, Color.web("#f8fdfb"))
            ),
            new KeyFrame(Duration.seconds(1.0),
                new KeyValue(bgColor, Color.web("#0a0a0a"))
            )
        );

        // Timeline vers clair
        Timeline versClair = new Timeline(
            new KeyFrame(Duration.ZERO,
                new KeyValue(bgColor, Color.web("#0a0a0a"))
            ),
            new KeyFrame(Duration.seconds(1.0),
                new KeyValue(bgColor, Color.web("#f8fdfb"))
            )
        );

        // Quand on active le mode sombre
        sombre.selectedProperty().addListener((obs, oldV, newV) -> {
            if (newV) {
                versClair.stop();
                versSombre.play();
            }
        });

        // Quand on active le mode clair
        clair.selectedProperty().addListener((obs, oldV, newV) -> {
            if (newV) {
                versSombre.stop();
                versClair.play();
            }
        });

        // --- SECTION COMMENT JOUER ---
        VBox jouerBox = new VBox(10);
        jouerBox.setStyle(styleBloc);
        Label jouerLabel = new Label("Comment jouer");
        jouerLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        TextArea jouerArea = new TextArea("""
			Bienvenue dans K-CARTES !
			
			K-Cartes est un jeu de cartes stratégique en tour par tour.
			Chaque joueur dispose de 5 cartes dans sa main. 
			Chaque carte possède des points d’attaque, de défense et de vie.
			
			Le but du jeu est simple : 
			réduire à zéro les points de vie de toutes les cartes adverses 
			et être le dernier à posséder une carte encore en vie !
			
			À chaque tour, un joueur peut attaquer ou se défendre.
			Les dégâts dépendent de la puissance d’attaque et de défense des cartes.
			La stratégie et la gestion de la main sont la clé de la victoire !
			""");
        jouerArea.setEditable(false);
        jouerArea.setWrapText(true);
        jouerArea.setPrefHeight(200);

        jouerBox.getChildren().addAll(jouerLabel, jouerArea);

        // --- SECTION CONDITIONS D’UTILISATION ---
        VBox conditionBox = new VBox(10);
        conditionBox.setStyle(styleBloc);
        Label conditionLabel = new Label("Conditions d’utilisation");
        conditionLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        TextArea conditionArea = new TextArea("""
			Conditions d’utilisation – K-Cartes
			
			1. En jouant à K-Cartes, vous acceptez de respecter le fair-play 
			   et les autres joueurs.
			2. Les données de jeu sont sauvegardées localement 
			   et ne doivent pas être altérées manuellement.
			3. Le jeu est destiné à un usage récréatif et non commercial.
			4. Les développeurs se réservent le droit d’apporter 
			   des modifications ou mises à jour sans préavis.
			5. Toute tentative de triche ou de modification non autorisée
			   peut entraîner une suspension du compte joueur.
			
			Amusez-vous et que le meilleur stratège gagne !
			""");
        conditionArea.setEditable(false);
        conditionArea.setWrapText(true);
        conditionArea.setPrefHeight(180);

        conditionBox.getChildren().addAll(conditionLabel, conditionArea);

        // ======== STRUCTURE CENTRÉE ========
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(40);
        grid.setAlignment(Pos.CENTER);

        grid.add(audioBox, 0, 0);
        grid.add(jouerBox, 1, 0);
        grid.add(themeBox, 0, 1);
        grid.add(conditionBox, 1, 1);

        contenuPrincipal.getChildren().add(grid);
        contener.setCenter(contenuPrincipal);

        // ======== BARRE DE NAVIGATION EN BAS ========
        BottomNavBarre bottom = new BottomNavBarre(parametre, primaryStage, clientPrincipal,5);
		contener.setBottom(bottom.getBottomNavBarre());
    }

    public Scene getSceneParametre() {
        return this.parametre;
    }
}
