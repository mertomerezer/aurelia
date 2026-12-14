package app.ui;

import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.Objects;

public final class EscapeBackHandler {
    private EscapeBackHandler() {
    }

    public static void install(Node screen, Runnable onBack) {
        Objects.requireNonNull(screen, "screen");
        Objects.requireNonNull(onBack, "onBack");
        screen.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                onBack.run();
                event.consume();
            }
        });
    }
}
