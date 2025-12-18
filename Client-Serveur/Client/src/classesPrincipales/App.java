package classesPrincipales;

import java.util.ArrayList;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import logic.Client;
import logic.Serveur;
import logic.RetourServeur;

public class App extends Application {
    private Client clientPrincipal;
    private String ipServeur;
    private int portServeur;

    private RetourServeur retourServeur;
    private Serveur serveur;

    @Override
    public void start(Stage primaryStage) {

        retourServeur = new RetourServeur();
		serveur = new Serveur(retourServeur,primaryStage,new Client());

         primaryStage.setOnCloseRequest(event -> {

            try {
                if(serveur.connectedToServeur)
                {
                    serveur.seDeconnecter();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        

        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(400);

        clientPrincipal = new Client();

        // --- Écran initial ---
        BorderPane contenerInitial = new BorderPane();
        Scene sceneInitial = new Scene(contenerInitial, 1200, 800);

        // Titre
        Label titre = new Label("Bienvenue sur le jeu de K-CARTES !");
        titre.setStyle("-fx-font-family: 'Impact'; -fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #36454F;");
        BorderPane.setAlignment(titre, Pos.CENTER);
        BorderPane.setMargin(titre, new Insets(30, 0, 0, 0));
        contenerInitial.setTop(titre);

        // Formulaire
        VBox formulaire = new VBox(15);

        formulaire.maxWidthProperty().bind(sceneInitial.widthProperty().multiply(500.0).divide(900));
		formulaire.maxHeightProperty().bind(sceneInitial.heightProperty().multiply(350.0).divide(640));

        formulaire.setAlignment(Pos.CENTER);
        formulaire.setPadding(new Insets(30));
        formulaire.setStyle("""
                -fx-background-color: rgba(255,255,255,0.9);
                -fx-border-color: #A8E6CF;
                -fx-border-width: 1.5px;
                -fx-border-radius: 15px;
                -fx-background-radius: 15px;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);
                """);

        Label seConnecter = new Label("Se connecter au serveur");
        // Label "Se connecter" - Police Arial Bold 20px
		seConnecter.styleProperty().bind(
            sceneInitial.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
    	
        // Barre 1 (350px)
    	Line barre = new Line(0, 0, 350, 0); 
        barre.endXProperty().bind(sceneInitial.widthProperty().multiply(350.0).divide(900));

        // Champ IP
        TextField ipField = new TextField();
        ipField.setPromptText("Adresse IP");
        ipField.setMaxWidth(200);
        ipField.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-padding: 6 10 6 10; -fx-background-color: white; -fx-border-color: #cccccc; -fx-border-width: 1.5px;");

        // Champ Port (5 chiffres max)
        TextField portField = new TextField();
        portField.setPromptText("Port");
        portField.setMaxWidth(200);
        portField.setStyle("-fx-background-radius: 15px; -fx-border-radius: 15px; -fx-padding: 6 10 6 10; -fx-background-color: white; -fx-border-color: #cccccc; -fx-border-width: 1.5px;");
        portField.setTextFormatter(new TextFormatter<String>(change -> {
            if (change.getControlNewText().matches("\\d{0,5}")) {
                return change;
            } else {
                return null;
            }
        }));

        Label erreurConnexion = new Label("La connexion au serveur n'a pas fonctionné !");
        erreurConnexion.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-font-weight: bold;");
        erreurConnexion.setVisible(false); // caché par défaut

        // Ligne de séparation
        Line ligne = new Line(0, 0, 300, 0);
        ligne.endXProperty().bind(sceneInitial.widthProperty().multiply(300.0 / 900));

        // Bouton Suivant
        Button suivant = new Button("Suivant");
        suivant.setStyle("-fx-font-size: 14px; -fx-background-color: #77cfafff; -fx-text-fill: black; -fx-background-radius: 15px; -fx-padding: 6 20 6 20;");
        suivant.setOnAction(e -> {
            ipServeur = ipField.getText();
            portServeur = portField.getText().isEmpty() ? 0 : Integer.parseInt(portField.getText());

            boolean connecteAuServeur = true;
            if(!serveur.seConnecter("134.59.28.7",65432,false))
            {
                erreurConnexion.setVisible(true);
            }else{
                Connexion connexion = new Connexion(primaryStage, clientPrincipal,serveur);
                primaryStage.setScene(connexion.getSceneConnexion());
            }
            
            
        });
        /*
        suivant.disableProperty().bind(
            ipField.textProperty().isEmpty()
            .or(portField.textProperty().isEmpty())
        );*/


        formulaire.getChildren().addAll(seConnecter,barre,ipField, portField, ligne, suivant,erreurConnexion);
        contenerInitial.setCenter(formulaire);

        // Style fond
        contenerInitial.setStyle("-fx-background-color: linear-gradient(to bottom, #A8E6CF 0%, #A8E6CF 60%, #FFFFFF 65%, #FFFFFF 100%);");

        primaryStage.setScene(sceneInitial);
        sceneInitial.getRoot().requestFocus();
        primaryStage.setTitle("K-CARTES - Connexion au serveur");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
