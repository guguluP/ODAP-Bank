package com.odap.util;

import javafx.animation.*;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.util.Duration;

public class AnimationUtils {

    public static void animateMoneyCounter(Label label, double startValue, double endValue, int durationMs) {
        DoubleProperty value = new SimpleDoubleProperty(startValue);
        value.addListener((obs, oldVal, newVal) ->
            label.setText(CurrencyUtil.format(newVal.doubleValue()))
        );

        Timeline timeline = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(value, startValue)),
            new KeyFrame(Duration.millis(durationMs), new KeyValue(value, endValue, Interpolator.EASE_OUT))
        );
        timeline.play();
    }

    public static void pulseSuccess(Node node) {
        ScaleTransition st1 = new ScaleTransition(Duration.millis(110), node);
        st1.setToX(1.12);
        st1.setToY(1.12);
        ScaleTransition st2 = new ScaleTransition(Duration.millis(260), node);
        st2.setToX(1.0);
        st2.setToY(1.0);
        SequentialTransition seq = new SequentialTransition(st1, st2);
        seq.play();
    }

    public static void fadeInStaggered(javafx.scene.layout.Pane container, double delayStepMs) {
        int i = 0;
        for (Node child : container.getChildren()) {
            child.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(380), child);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(i * delayStepMs));
            ft.play();
            i++;
        }
    }

    public static void fadeInStaggeredWithSlide(javafx.scene.layout.Pane container, double delayStepMs) {
        int i = 0;
        for (Node child : container.getChildren()) {
            child.setOpacity(0);
            child.setTranslateY(20);
            
            FadeTransition ft = new FadeTransition(Duration.millis(400), child);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.setDelay(Duration.millis(i * delayStepMs));
            
            TranslateTransition tt = new TranslateTransition(Duration.millis(400), child);
            tt.setFromY(20);
            tt.setToY(0);
            tt.setDelay(Duration.millis(i * delayStepMs));
            
            new ParallelTransition(ft, tt).play();
            i++;
        }
    }

    public static void cardEntranceAnimation(javafx.scene.layout.Pane container) {
        fadeInStaggeredWithSlide(container, 70);
    }

    public static void buttonPressEffect(Node button) {
        ScaleTransition st = new ScaleTransition(Duration.millis(80), button);
        st.setFromX(1.0);
        st.setToX(0.95);
        st.setFromY(1.0);
        st.setToY(0.95);
        st.play();
    }

    public static void buttonReleaseEffect(Node button) {
        ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
        st.setFromX(0.95);
        st.setToX(1.0);
        st.setFromY(0.95);
        st.setToY(1.0);
        st.play();
    }
}
