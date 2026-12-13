package app.ui;

import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

/** Adds a small scale response to hoverable cards and buttons. */
public final class HoverAnimator {
    private HoverAnimator() { }

    public static void install(Node node, double hoverScale) {
        node.addEventHandler(MouseEvent.MOUSE_ENTERED, event -> animate(node, hoverScale));
        node.addEventHandler(MouseEvent.MOUSE_EXITED, event -> animate(node, 1.0));
    }

    private static void animate(Node node, double targetScale) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(130), node);
        transition.setToX(targetScale);
        transition.setToY(targetScale);
        transition.setInterpolator(Interpolator.EASE_BOTH);
        transition.play();
    }
}
