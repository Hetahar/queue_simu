package view;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.text.DecimalFormat;
import controls.Controller;
import controls.IControllerForView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import javafx.scene.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;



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

            primaryStage.setTitle("Simulator");
            Scene scene = new Scene(root);

        Image pizzaImage = new Image(getClass().getResourceAsStream("/cursor.png"));
        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/pizza-shop.png")));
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