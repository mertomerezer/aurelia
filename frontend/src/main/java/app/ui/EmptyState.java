package app.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

/** Compact, consistent empty-state panel for cafe screens. */
public final class EmptyState {
    private EmptyState() { }

    public static VBox create(String title, String description) {
        SVGPath cup = new SVGPath();
        cup.setContent("M7 15 H19 L18 22 H8 Z M19 16 H21 C25 16 25 21 21 21 H18 "
                + "M10 6 C8 8 12 9 10 12 M15 6 C13 8 17 9 15 12");
        cup.getStyleClass().add("empty-state-icon");

        StackPane icon = new StackPane(cup);
        icon.getStyleClass().add("empty-state-icon-frame");
        icon.setMinSize(44, 44);
        icon.setPrefSize(44, 44);
        icon.setMaxSize(44, 44);

        Label heading = new Label(title);
        heading.getStyleClass().add("empty-state-title");
        Label detail = new Label(description);
        detail.getStyleClass().add("empty-state-description");
        detail.setWrapText(true);
        detail.setMaxWidth(300);

        VBox state = new VBox(6, icon, heading, detail);
        state.setAlignment(Pos.CENTER);
        state.setMaxWidth(360);
        state.getStyleClass().add("empty-state");
        return state;
    }
}
