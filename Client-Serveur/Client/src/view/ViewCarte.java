package view;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class ViewCarte {

    public Carte carteAffichee;
    private Scene mainScene;         // scene passed as parameter (the one displayed by the Stage)
    private Parent ancienContener;   // previous root (Parent)


    /**
     * Constructor for the Card View.
     * Initializes the view to display a specific card, saving the previous scene state to allow returning later.
     * @param scene The main application scene.
     * @param c The card to display.
     */
    public ViewCarte(Scene scene, Carte c) {
        this.mainScene = scene;

        // --> Important: retrieve the current root (Parent)
        this.ancienContener = scene.getRoot();

        // Create the new root to display the card (BorderPane)
        BorderPane contener = new BorderPane();

        this.carteAffichee = c;
        c.getSPCarte().setTranslateX(0);
        addHoverScale(c.getSPCarte(), 1.20, 150);

        // Bind size if needed (watch out for bindings depending on scene)
        carteAffichee.tailleCarteProperty().bind(
            mainScene.widthProperty().multiply(180.0 / 640.0)
        );

        contener.setStyle("""
            -fx-background-color: linear-gradient(to right, #D4F7E6 0%, #FFFFFF 10%, #FFFFFF 90%, #D4F7E6 100%);
        """);

        // bottom bar (keep your code if you want)
        HBox bottomNavBarre = new HBox();
        bottomNavBarre.setStyle("""
            -fx-background-color: linear-gradient(to bottom, #FFFFFF 0%, #FFFFFF 1%, #A8E6CF 3%, #A8E6CF 100%);
        """);
        bottomNavBarre.setPrefSize(900, 100);
        bottomNavBarre.spacingProperty().bind(mainScene.widthProperty().multiply(140).divide(900));
        bottomNavBarre.minWidthProperty().bind(mainScene.widthProperty().multiply(900).divide(900));
        bottomNavBarre.minHeightProperty().bind(mainScene.heightProperty().multiply(100).divide(640));
        contener.setBottom(bottomNavBarre);

        // center: the card
        StackPane centre = new StackPane();
        centre.getChildren().add(c.getSPCarte());
        centre.setAlignment(Pos.CENTER);
        contener.setCenter(centre);

        // top label
        Label labelCarteDuJour = new Label("La carte \"" + c.getTitre() + "\" n'est-elle pas magnifique ?");
        labelCarteDuJour.styleProperty().bind(
            mainScene.widthProperty()
                     .multiply(20.0).divide(900)
                     .asString("-fx-font-size: %.2fpx; -fx-font-family: 'Arial'; -fx-font-weight: bold; -fx-text-fill: #36454F; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 3, 0.0, 1, 1);")
        );
        contener.setTop(labelCarteDuJour);
        BorderPane.setAlignment(labelCarteDuJour, Pos.CENTER);
        BorderPane.setMargin(labelCarteDuJour, new Insets(20, 0, 0, 0));

        // --- left arrow
        Image fleche = new Image(getClass().getResourceAsStream("logos/revenirFleche.png"));
        ImageView flecheView = new ImageView(fleche);
        flecheView.setPickOnBounds(true);
        flecheView.fitWidthProperty().bind(mainScene.widthProperty().multiply(60.0).divide(900));
        flecheView.fitHeightProperty().bind(flecheView.fitWidthProperty());
        addHoverScale(flecheView, 1.20, 150);

        HBox revenirFleche = new HBox(flecheView);
        HBox.setMargin(flecheView, new Insets(0,0,0,40));

        // --- right arrow (same image, right alignment)
        ImageView flecheView2 = new ImageView(fleche);
        flecheView2.fitWidthProperty().bind(mainScene.widthProperty().multiply(60.0).divide(900));
        flecheView2.fitHeightProperty().bind(flecheView2.fitWidthProperty());
        flecheView2.setVisible(false);
        addHoverScale(flecheView2, 1.20, 150);

        HBox revenirFleche2 = new HBox(flecheView2);
        HBox.setMargin(flecheView2, new Insets(0,40,0,0));
        revenirFleche2.setAlignment(Pos.CENTER_RIGHT);

        contener.setLeft(revenirFleche);
        contener.setRight(revenirFleche2);

        // --- return behavior (brings back the old container)
        // WARNING: here we manipulate the same Scene (mainScene). This is the key.
        flecheView.setOnMouseClicked(event -> {
            // reset the old root
            mainScene.setRoot(ancienContener);
        });
        flecheView2.setOnMouseClicked(event -> {
            mainScene.setRoot(ancienContener);
        });
        // if you want clicking outside the center to reset as well
        contener.setOnMouseClicked(event -> {
            mainScene.setRoot(ancienContener);
        });
        c.getSPCarte().setOnMouseClicked(event -> event.consume());

        mainScene.setRoot(contener);
    }

    /**
     * Adds a hover scale effect to a node.
     * Creates a grow/shrink animation when the mouse enters or exits the specified node.
     * @param node The UI element to apply the effect to.
     * @param scaleFactor The target scale size (e.g., 1.2 for 20% larger).
     * @param durationMillis The duration of the transition in milliseconds.
     */
    public void addHoverScale(Node node, double scaleFactor, double durationMillis) {
        ScaleTransition grow = new ScaleTransition(Duration.millis(durationMillis), node);
        grow.setToX(scaleFactor);
        grow.setToY(scaleFactor);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(durationMillis), node);
        shrink.setToX(1.0);
        shrink.setToY(1.0);

        node.setOnMouseEntered(e -> {
            shrink.stop();
            grow.playFromStart();
        });

        node.setOnMouseExited(e -> {
            grow.stop();
            shrink.playFromStart();
        });
    }

    /**
     * Retrieves the current scene.
     * Helper method to access the modified main scene.
     * @return The current Scene object.
     */
    // if you want to expose the created scene (optional)
    public Scene getSceneViewCarte() {
        return this.mainScene;
    }
}