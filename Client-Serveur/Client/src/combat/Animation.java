package combat;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.util.Duration;
import javafx.scene.shape.Circle;


public class Animation {
	private Combat combat;
	
	/**
	 * Constructor for the Animation class.
	 * Initializes the animation controller with a reference to the main Combat logic.
	 * @param c The Combat instance associated with these animations.
	 */
	public Animation(Combat c)
	{
		combat = c;
	}
	
	
	/**
	 * Retrieves the color corresponding to a specific rarity.
	 * Returns a JavaFX Color object based on the string representation of the rarity.
	 * @param rarete The rarity name (e.g., "commune", "legendaire").
	 * @return The Color associated with the rarity, or White by default.
	 */
	private Color getCouleurRarete(String rarete) {
	    return switch (rarete.toLowerCase()) {
	        case "commune" -> Color.GREEN;
	        case "rare" -> Color.BLUE;
	        case "epique" -> Color.PURPLE;
	        case "mythique" -> Color.RED;
	        case "createur" -> Color.ORANGE;
	        case "legendaire" -> Color.GOLD;
	        default -> Color.WHITE;
	    };
	}

	/**
	 * Triggers a stylized laser animation between two cards.
	 * Creates a laser line effect traveling from the source card to the target card, followed by an explosion.
	 * @param carteMain The node representing the attacking card.
	 * @param carteCible The node representing the target card.
	 * @param rarete The rarity of the attacking card (determines laser color).
	 * @param ajouterLabel The VBox container used for damage labels.
	 */
	public void tirerLaserStylé(Node carteMain, Node carteCible, String rarete, VBox ajouterLabel) {

		Color couleur = getCouleurRarete(rarete);

		var p1 = carteMain.localToScene(carteMain.getBoundsInLocal());
		var p2 = carteCible.localToScene(carteCible.getBoundsInLocal());

		double startX = p1.getMinX() + p1.getWidth() / 2;
		double startY = p1.getMinY() + p1.getHeight() / 2;
		double endX   = p2.getMinX() + p2.getWidth() / 2;
		double endY   = p2.getMinY() + p2.getHeight() / 2;

		var rootScene = combat.getcontener().localToScene(
				combat.getcontener().getBoundsInLocal()
		);

		startX -= rootScene.getMinX();
		startY -= rootScene.getMinY();
		endX   -= rootScene.getMinX();
		endY   -= rootScene.getMinY();

		Line laser = new Line(startX, startY, startX, startY);
		laser.setStroke(couleur);
		laser.setStrokeWidth(4);     // ↓ thinner
		laser.setOpacity(0.9);

		// Lightened glow (VERY important)
		DropShadow glow = new DropShadow();
		glow.setColor(couleur);
		glow.setRadius(15);          // ↓ 40 → 15
		glow.setSpread(0.3);         // ↓ 0.95 → 0.3
		laser.setEffect(glow);

		combat.getcontener().getChildren().add(laser);

		Timeline tl = new Timeline(

			// Quick appearance
			new KeyFrame(Duration.ZERO,
					new KeyValue(laser.opacityProperty(), 0)
			),
			new KeyFrame(Duration.seconds(0.2),
					new KeyValue(laser.opacityProperty(), 1)
			),

			// Laser shot (main movement)
			new KeyFrame(Duration.seconds(0.2),
					new KeyValue(laser.endXProperty(), startX),
					new KeyValue(laser.endYProperty(), startY)
			),
			new KeyFrame(Duration.seconds(1.2),
					new KeyValue(laser.endXProperty(), endX),
					new KeyValue(laser.endYProperty(), endY)
			),

			// Clean disappearance
			new KeyFrame(Duration.seconds(1.6),
					new KeyValue(laser.opacityProperty(), 0)
			)
		);

		tl.setOnFinished(e -> {
			combat.getcontener().getChildren().remove(laser);
			explosionUltimate(carteCible, couleur, ajouterLabel);
		});

		tl.play();
	}

	/**
	 * Creates an explosion visual effect on a card.
	 * Generates a central explosion and light particles around the target card.
	 * @param carte The node where the explosion occurs.
	 * @param couleur The color of the explosion.
	 * @param ajouterLabel The VBox container used for updating game state after animation.
	 */
	public void explosionUltimate(Node carte, Color couleur, VBox ajouterLabel) {

		var bounds = carte.localToScene(carte.getBoundsInLocal());
		var rootBounds = combat.getcontener()
				.localToScene(combat.getcontener().getBoundsInLocal());

		double centerX = bounds.getMinX() + bounds.getWidth() / 2 - rootBounds.getMinX();
		double centerY = bounds.getMinY() + bounds.getHeight() / 2 - rootBounds.getMinY();

		// Lightened glow (VERY important)
		DropShadow glow = new DropShadow();
		glow.setColor(couleur);
		glow.setRadius(25);     // ↓ 80 → 25
		glow.setSpread(0.3);    // ↓ 0.9 → 0.3

		/* =========================
		💥 CENTRAL EXPLOSION
		========================= */
		for (int i = 0; i < 2; i++) {   // ↓ 3 → 2
			final int index = i;

			Circle cercle = new Circle(centerX, centerY, 12, couleur);
			cercle.setOpacity(0.85);
			cercle.setEffect(glow);

			combat.getcontener().getChildren().add(cercle);

			double targetRadius = 35 + Math.random() * 30; // ↓ smaller
			double randomX = (Math.random() - 0.5) * 250; // ↓ 600 → 250
			double randomY = (Math.random() - 0.5) * 250;

			Timeline tl = new Timeline(
					new KeyFrame(Duration.ZERO,
							new KeyValue(cercle.radiusProperty(), 12),
							new KeyValue(cercle.opacityProperty(), 0.85)
					),
					new KeyFrame(Duration.seconds(0.8),
							new KeyValue(cercle.radiusProperty(), targetRadius),
							new KeyValue(cercle.translateXProperty(), randomX),
							new KeyValue(cercle.translateYProperty(), randomY),
							new KeyValue(cercle.opacityProperty(), 0)
					)
			);

			tl.setOnFinished(ev -> {
				combat.getcontener().getChildren().remove(cercle);

				// Only once at the end
				if (index == 1) {
					animationDegatsEtPV(ajouterLabel);

					if (combat.getQuelJoueurAttaque() == 2) {
						combat.mettreAJourCarteJoueur1();
					} else {
						combat.mettreAJourCarteJoueur2();
					}
				}
			});

			tl.play();
		}

		/* =========================
		✨ LIGHT PARTICLES
		========================= */
		for (int i = 0; i < 4; i++) {   // ↓ 5 → 4
			Circle particle = new Circle(centerX, centerY, 4, couleur.brighter());
			particle.setOpacity(0.8);

			combat.getcontener().getChildren().add(particle);

			double angle = Math.random() * Math.PI * 2;
			double distance = 200 + Math.random() * 150; // ↓ 800 → 350 max
			double dx = Math.cos(angle) * distance;
			double dy = Math.sin(angle) * distance;

			Timeline tl = new Timeline(
					new KeyFrame(Duration.ZERO,
							new KeyValue(particle.opacityProperty(), 0.8)
					),
					new KeyFrame(Duration.seconds(0.9),
							new KeyValue(particle.translateXProperty(), dx),
							new KeyValue(particle.translateYProperty(), dy),
							new KeyValue(particle.opacityProperty(), 0)
					)
			);

			tl.setOnFinished(ev ->
					combat.getcontener().getChildren().remove(particle)
			);

			tl.play();
		}
	}
	
	/**
	 * Animates the damage and health points labels.
	 * Displays floating text indicating damage taken and updates the health display.
	 * @param vboxCarte The VBox container holding the card and its labels.
	 */
	private void animationDegatsEtPV(VBox vboxCarte) {

	    int quelJoueurAttaque = combat.getQuelJoueurAttaque();

	    Label labelDegats;
	    Label labelPV;

	    // Selecting the right labels depending on the card
	    if (quelJoueurAttaque == 1) {
	        // You attack -> labels in positions [1] and [2]
	        labelDegats = (Label) vboxCarte.getChildren().get(1);
	        labelPV     = (Label) vboxCarte.getChildren().get(2);
	    } else {
	        // You are attacked -> labels in positions [0] and [1]
	        labelDegats = (Label) vboxCarte.getChildren().get(0);
	        labelPV     = (Label) vboxCarte.getChildren().get(1);
	    }

	    // Labels start as before
	    labelDegats.setVisible(true);
	    labelDegats.setOpacity(0);
	    labelPV.setVisible(false);
	    labelPV.setOpacity(0);

	    double baseYdegats = labelDegats.getTranslateY();
	    double baseYPV     = labelPV.getTranslateY();
	    
	    int direction = (quelJoueurAttaque == 1) ? +1 : -1;
	    // +1 = goes down, -1 = goes up

	    Timeline tl = new Timeline();

	    // Damage animation
	    tl.getKeyFrames().addAll(
	        new KeyFrame(Duration.seconds(0),
	            new KeyValue(labelDegats.opacityProperty(), 0),
	            new KeyValue(labelDegats.translateYProperty(), baseYdegats)
	        ),

	        new KeyFrame(Duration.seconds(0.6),
	            new KeyValue(labelDegats.opacityProperty(), 1),
	            new KeyValue(labelDegats.translateYProperty(), baseYdegats + (15 * direction))
	        ),

	        new KeyFrame(Duration.seconds(1.5),
	            new KeyValue(labelDegats.opacityProperty(), 0),
	            new KeyValue(labelDegats.translateYProperty(), baseYdegats + (25 * direction))
	        ),

	        new KeyFrame(Duration.seconds(1.5), e -> labelDegats.setVisible(false))
	    );

	    // HP animation
	    tl.getKeyFrames().addAll(
	        new KeyFrame(Duration.seconds(1.5), e -> labelPV.setVisible(true)),

	        new KeyFrame(Duration.seconds(2.0),
	            new KeyValue(labelPV.opacityProperty(), 1),
	            new KeyValue(labelPV.translateYProperty(), baseYPV + (25 * direction))
	        ),

	        new KeyFrame(Duration.seconds(2.8),
	            new KeyValue(labelPV.opacityProperty(), 0),
	            new KeyValue(labelPV.translateYProperty(), baseYPV + (35 * direction))
	        ),

	        new KeyFrame(Duration.seconds(3.0), e -> labelPV.setVisible(false))
	    );

	    // End
	    tl.setOnFinished(e -> {
	        vboxCarte.getChildren().remove(labelDegats);
	        vboxCarte.getChildren().remove(labelPV);
	        StackPane tmp = (StackPane) vboxCarte.getChildren().get(0);
	        combat.verifierCarteMorteClient(tmp);
	    });

	    tl.play();
	}

	
	/**
	 * Triggers the death explosion animation for a card.
	 * Creates a red flash and particle effects to signify the destruction of a card.
	 * @param carte The StackPane representing the dying card.
	 */
	public void explosionMort(StackPane carte) {

	    // --- Center of the card (coordinates relative to the container) ---
	    var bounds = carte.localToScene(carte.getBoundsInLocal());
	    var root = combat.getcontener().localToScene(combat.getcontener().getBoundsInLocal());

	    double centerX = bounds.getMinX() + bounds.getWidth() / 2 - root.getMinX();
	    double centerY = bounds.getMinY() + bounds.getHeight() / 2 - root.getMinY();

	    // --- MAIN EXPLOSION (big red flash) ---
	    javafx.scene.shape.Circle flash = new javafx.scene.shape.Circle(centerX, centerY, 10, Color.RED);
	    flash.setOpacity(0.8);

	    combat.getcontener().getChildren().add(flash);

	    Timeline animFlash = new Timeline(
	        new KeyFrame(Duration.ZERO,
	            new KeyValue(flash.radiusProperty(), 10),
	            new KeyValue(flash.opacityProperty(), 0.8)
	        ),
	        new KeyFrame(Duration.seconds(0.35),
	            new KeyValue(flash.radiusProperty(), 140),
	            new KeyValue(flash.opacityProperty(), 0)
	        )
	    );
	    animFlash.setOnFinished(e -> combat.getcontener().getChildren().remove(flash));
	    animFlash.play();


	    // --- PARTICLES ---
	    for (int i = 0; i < 40; i++) {
	    	final int index = i;

	        javafx.scene.shape.Circle particle =
	                new javafx.scene.shape.Circle(centerX, centerY, 4 + Math.random()*3, Color.RED);

	        particle.setOpacity(0.9);
	        combat.getcontener().getChildren().add(particle);

	        double angle = Math.random()*2*Math.PI;
	        double dist = 150 + Math.random()*150;

	        double dx = Math.cos(angle) * dist;
	        double dy = Math.sin(angle) * dist;

	        Timeline animPart = new Timeline(
	            new KeyFrame(Duration.ZERO,
	                new KeyValue(particle.translateXProperty(), 0),
	                new KeyValue(particle.translateYProperty(), 0),
	                new KeyValue(particle.opacityProperty(), 1)
	            ),
	            new KeyFrame(Duration.seconds(0.7),
	                new KeyValue(particle.translateXProperty(), dx),
	                new KeyValue(particle.translateYProperty(), dy),
	                new KeyValue(particle.opacityProperty(), 0)
	            )
	        );

	        animPart.setOnFinished(ev ->
	        {
	        	combat.getcontener().getChildren().remove(particle);
	        	if(index == 39)
	        	{
	        		combat.relancerAttaque();
	        	}
	        });
	        animPart.play();
	    }

	}


}