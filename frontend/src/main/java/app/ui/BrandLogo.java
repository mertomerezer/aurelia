package app.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;

/** Shared Aurelia mark for the application screens. */
public final class BrandLogo {
    private static final Image EMBLEM = loadEmblem();

    private BrandLogo() { }

    public static ImageView createEmblem(double size) {
        ImageView emblem = createView(EMBLEM, size);
        emblem.setClip(new Circle(size / 2.0, size / 2.0, size / 2.0));
        return emblem;
    }

    private static ImageView createView(Image image, double size) {
        ImageView logo = new ImageView(image);
        logo.setFitWidth(size);
        logo.setFitHeight(size);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        logo.setAccessibleText("Aurelia Roastery altın kadın amblemi");
        return logo;
    }

    private static Image loadEmblem() {
        return load("/images/aurelia-emblem.png");
    }

    private static Image load(String resourcePath) {
        var resource = BrandLogo.class.getResource(resourcePath);
        if (resource == null) {
            throw new IllegalStateException("Aurelia görseli bulunamadı: " + resourcePath);
        }
        return new Image(resource.toExternalForm(), 512, 512, true, true, true);
    }
}
