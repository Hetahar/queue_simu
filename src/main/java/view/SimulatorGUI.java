package view;

import java.io.IOException;

import javafx.application.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import simu.framework.Trace;
import simu.framework.Trace.Level;
import javafx.scene.*;

public class SimulatorGUI extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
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
        ImageCursor pizzaCursor = new ImageCursor(pizzaImage);
        scene.setCursor(pizzaCursor);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
