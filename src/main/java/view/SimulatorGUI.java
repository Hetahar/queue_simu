package view;

import java.io.IOException;

import controls.IControllerForView;
import simu.framework.Trace;
import simu.framework.Trace.Level;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.scene.*;

public class SimulatorGUI extends Application {

    //Kontrollerin esittely (tarvitaan käyttöliittymässä)
    private IControllerForView controller;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Käyttöliittymän rakentaminen
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/pizza_rex_visualization.fxml"));
            Parent root = fxmlLoader.load();
            Trace.setTraceLevel(Level.INFO);

            primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });
            primaryStage.setResizable(false);

            primaryStage.setTitle("Pizza Rex Simulator");
            Scene scene = new Scene(root);

            Image pizzaImage = new Image(getClass().getResourceAsStream("/cursor.png"));
            ImageCursor pizzaCursor = new ImageCursor(pizzaImage);
            scene.setCursor(pizzaCursor);

            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}