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


//    @Override
//    public void init() {
//        Trace.setTraceLevel(Level.INFO);
//        controller = new Controller(this);
//    }

    @FXML
    private Pane customerArrival;

    private IVisualization screen;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Käyttöliittymän rakentaminen

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/PizzaRexVisu.fxml"));
            Parent root = fxmlLoader.load();
            Trace.setTraceLevel(Level.INFO);

            primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });

            screen = new Visualization3((int)customerArrival.getWidth(), (int)customerArrival.getHeight());

            primaryStage.setTitle("Simulator");
            Scene scene = new Scene(root);
//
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

    IVisualization getVisu() {
        return screen;
    }
    /*
    // system.out prints to the event log
    private void redirectConsoleOutput() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                Platform.runLater(() -> eventLog.appendText(String.valueOf((char) b)));
            }
        };
        System.setOut(new PrintStream(out, true));
    }

     */

    /*
    // method to add events to the event log
    private void addEventToLog(String message) {
        Platform.runLater(() -> {
            eventLog.appendText(message + "\n");
            eventLog.setScrollTop(Double.MAX_VALUE); // keep scroll at the bottom when new text is added
        });
    }
     */
}
