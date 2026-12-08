package com.reeves.finalprojectveyerus;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * JavaFX App
 */

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) {
        
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/main.fxml"));
            scene = new Scene(root);
            stage.setTitle("VeyeRus - Evolution Simulator");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Couldnt load interface: "+ e.getMessage()).showAndWait();
            Platform.exit();
        }
    }
    

    public static void main(String[] args) {
        launch(args);
    }

}