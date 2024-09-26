package view;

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



public class SimulatorGUI extends Application implements ISimuUI {

    //Kontrollerin esittely (tarvitaan käyttöliittymässä)
    private IControllerForView controller;

    // Käyttöliittymäkomponentit:
    private Label result;
    private Label timeLabel;
    private Label delayLabel;
    private Label errorLabel;
    private Label resultLabel;
    private Label tableLabel;
    private Label waiterLabel;
    private Label chefLabel;
    private Label revenueLabel;
    private Label expensesLabel;
    private Label netProfitLabel;
    //private TextArea eventLog;

    private IVisualization screen;

    @Override
    public void init() {
        Trace.setTraceLevel(Level.INFO);
        controller = new Controller(this);
        //redirectConsoleOutput();
    }

    @FXML
    public Button startButton;

    @FXML
    public Button addSpeedButton;

    @FXML
    public Button slowDownButton;

    @FXML
    private TextField delay;

    @FXML
    private TextField time;

    @FXML
    private TextField tableAmount;

    @FXML
    private TextField waiterAmount;

    @FXML
    private TextField chefAmount;

    @FXML
    private TextField result;

    @FXML
    private TextField revenueAmount;

    @FXML
    private TextField expensesAmount;

    @FXML
    private TextField netProfitAmount;

    @Override
    public void start(Stage primaryStage) {
        // Käyttöliittymän rakentaminen
        try {
            primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });

            primaryStage.setTitle("Simulator");

            startButton.setText("Start Simulation");

            // button event handler
            startButton.setOnAction(event -> {
                errorLabel.setText("");
                try {
                controller.startSimu();
                startButton.setDisable(true);
                //addEventToLog("Simulation started.");
                } catch (Exception e) {
                    errorLabel.setText(e.getMessage());
                }
            });

            slowDownButton.setOnAction(e -> {
                controller.slowDown();
                //addEventToLog("Simulation slowed down.");
            });

            addSpeedButton.setOnAction(e -> {
                controller.addSpeed();
                //addEventToLog("Simulation speed increased.");
            });

            // label to display errors
            errorLabel = new Label();
            errorLabel.getStyleClass().add("error");


            HBox hBox = new HBox();
            hBox.setPadding(new Insets(15, 12, 15, 12)); // marginaalit ylÃ¤, oikea, ala, vasen
            hBox.setSpacing(10);   // noodien välimatka 10 pikseliä

            GridPane grid = new GridPane();
            grid.setAlignment(Pos.CENTER);
            grid.setVgap(10);
            grid.setHgap(5);

            grid.add(timeLabel, 0, 0);
            grid.add(time, 1, 0);
            grid.add(delayLabel, 0, 1);
            grid.add(delay, 1, 1);
            grid.add(tableLabel, 0, 2);
            grid.add(tableAmount, 1, 2);
            grid.add(waiterLabel, 0, 3);
            grid.add(waiterAmount, 1, 3);
            grid.add(chefLabel, 0, 4);
            grid.add(chefAmount, 1, 4);
            grid.add(resultLabel, 0, 5);
            grid.add(result, 1, 5);
            grid.add(startButton, 0, 6);
            grid.add(errorLabel, 1, 6);
            grid.add(addSpeedButton, 0, 7);
            grid.add(slowDownButton, 1, 7);
            grid.add(revenueLabel, 0, 8);
            grid.add(expensesLabel, 0, 9);
            grid.add(netProfitLabel, 0, 10);

            screen = new Visualization(400, 200);

            /*
            // adding event log to layout
            VBox logBox = new VBox(eventLog);
            logBox.setPrefWidth(400);
            logBox.setPadding(new Insets(10, 10, 10, 10));
             */

            hBox.getChildren().addAll(grid, (Canvas) screen); // logbox removed

            Scene scene = new Scene(hBox);

            Image pizzaImage = new Image(getClass().getResourceAsStream("/cursor.png"));
            ImageCursor pizzaCursor = new ImageCursor(pizzaImage);
            scene.setCursor(pizzaCursor);

            scene.getStylesheets().add(this.getClass().getResource("/style.css").toExternalForm());

            primaryStage.setScene(scene);
            primaryStage.show();


        } catch (Exception e) {
            e.printStackTrace();
        }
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

    // controller methods to update the View
    @Override
    public double getTime() {
        return Double.parseDouble(time.getText());
    }

    @Override
    public long getDelay() {
        return Long.parseLong(delay.getText());
    }

    @Override
    public int getTableAmount() {
        return Integer.parseInt(tableAmount.getText());
    }

    @Override
    public int getWaiterAmount() {
        return Integer.parseInt(waiterAmount.getText());
    }

    @Override
    public int getChefAmount() {
        return Integer.parseInt(chefAmount.getText());
    }

    @Override
    public void setEndTime(double time) {
        DecimalFormat formatter = new DecimalFormat("#0.00");
        this.result.setText(formatter.format(time));
        disableSpeedButtons();
        //addEventToLog("Simulation ended.");
    }

    public void disableSpeedButtons() {
        addSpeedButton.setDisable(true);
        slowDownButton.setDisable(true);
    }

    @Override
    public IVisualization getVisu() {
        return screen;
    }

    // methods to update the financial display
    @Override
    public void updateRevenue(double revenue) {
        revenueAmount.setText(String.format("%.2f", revenue));
        //addEventToLog("Revenue updated: $" + String.format("%.2f", revenue));
    }

    @Override
    public void updateExpenses(double expenses) {
        expensesAmount.setText(String.format("%.2f", expenses));
        //addEventToLog("Expenses updated: $" + String.format("%.2f", expenses));
    }

    @Override
    public void updateNetProfit(double netProfit) {
        netProfitAmount.setText(String.format("%.2f", netProfit));
        //addEventToLog("Net profit updated: $" + String.format("%.2f", netProfit));
    }
}
