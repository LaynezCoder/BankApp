package com.bankapp.helpers;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public final class ViewNavigator {

    private static StackPane mainContainer;

    private ViewNavigator() {
    }

    public static void setMainContainer(StackPane container) {
        mainContainer = container;
    }

    /**
     * Carga un FXML dentro del mainContainer y retorna su controller.
     */
    public static <T> T loadIntoMain(String fxmlPath) throws Exception {
        if (mainContainer == null) {
            throw new IllegalStateException("mainContainer no inicializado en ViewNavigator");
        }
        FXMLLoader loader = new FXMLLoader(ViewNavigator.class.getResource(fxmlPath));
        Parent root = loader.load();

        
        Platform.runLater(() -> {
            mainContainer.getChildren().setAll(root);
        });
        return loader.getController();
    }
}
