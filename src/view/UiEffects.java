package view;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;

public final class UiEffects {

    private UiEffects() {
    }

    public static void playEntrance(Node node, double delayMillis) {
        node.setOpacity(0);
        node.setTranslateY(18);

        FadeTransition fade = new FadeTransition(Duration.millis(380), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setDelay(Duration.millis(delayMillis));

        TranslateTransition slide = new TranslateTransition(Duration.millis(460), node);
        slide.setFromY(18);
        slide.setToY(0);
        slide.setDelay(Duration.millis(delayMillis));
        slide.setInterpolator(Interpolator.EASE_BOTH);

        new ParallelTransition(fade, slide).play();
    }

    public static void addHoverLift(Node node, double liftY) {
        TranslateTransition hoverIn = new TranslateTransition(Duration.millis(180), node);
        hoverIn.setToY(liftY);
        hoverIn.setInterpolator(Interpolator.EASE_BOTH);

        TranslateTransition hoverOut = new TranslateTransition(Duration.millis(220), node);
        hoverOut.setToY(0);
        hoverOut.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(180), node);
        scaleIn.setToX(1.015);
        scaleIn.setToY(1.015);
        scaleIn.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(220), node);
        scaleOut.setToX(1);
        scaleOut.setToY(1);
        scaleOut.setInterpolator(Interpolator.EASE_BOTH);

        node.setOnMouseEntered(event -> {
            hoverOut.stop();
            scaleOut.stop();
            hoverIn.playFromStart();
            scaleIn.playFromStart();
        });
        node.setOnMouseExited(event -> {
            hoverIn.stop();
            scaleIn.stop();
            hoverOut.playFromStart();
            scaleOut.playFromStart();
        });
    }
}
