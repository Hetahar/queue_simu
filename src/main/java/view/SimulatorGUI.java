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
    private TextField time;
    private TextField delay;
    private TextField tableAmount;
    private TextField waiterAmount;
    private TextField chefAmount;
    private TextField customersArrived;
    private TextField takeAwaysArrived;
    private TextField customersServed;
    private TextField takeAwaysServed;
    private TextField customerThroughput;
    private TextField takeAwayThroughput;
    private TextField busyTime;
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

    private Button startButton;
    private Button slowDownButton;
    private Button addSpeedButton;
    private Button resetButton;

    private IVisualization screen;
    private boolean simuActive = false;

    @Override
    public void init() {
        Trace.setTraceLevel(Level.INFO);
        controller = new Controller(this);
        //redirectConsoleOutput();
    }

    @Override
    public void start(Stage primaryStage) {
        // Käyttöliittymän rakentaminen
        try {
            primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });

            primaryStage.setTitle("Simulator");

            startButton = new Button();
            startButton.setText("Start Simulation");

            // button event handler
            startButton.setOnAction(event -> {
                errorLabel.setText("");
                try {
                    if (!simuActive) {
                        simuActive = true;
                        controller.startSimu();
                        controller.updateFinanceUI();
                        startButton.setDisable(true);
                        slowDownButton.setDisable(false);
                        addSpeedButton.setDisable(false);
                        //addEventToLog("Simulation started.");
                    }
                } catch (Exception e) {
                    errorLabel.setText(e.getMessage());
                }
            });

            slowDownButton = new Button();
            slowDownButton.setText("Slow Down");
            slowDownButton.setOnAction(e -> {
                controller.slowDown();
                //addEventToLog("Simulation slowed down.");
            });

            addSpeedButton = new Button();
            addSpeedButton.setText("Add Speed");
            addSpeedButton.setOnAction(e -> {
                controller.addSpeed();
                //addEventToLog("Simulation speed increased.");
            });

            resetButton = new Button();
            resetButton.setText("Reset");
            resetButton.setOnAction(e -> {
                controller.resetSimu();
                simuActive = false;
                startButton.setDisable(false);
                //addEventToLog("Simulation reset.");
            });

            timeLabel = new Label("Simulation Time (in days):");
            time = new TextField();
            time.setPromptText("Give Time");
            time.setPrefWidth(150);

            delayLabel = new Label("Delay:");
            delay = new TextField();
            delay.setPromptText("Give Delay");
            delay.setPrefWidth(150);

            // inputs for table, waiter and chef numbers

            tableLabel = new Label("Tables:");
            tableAmount = new TextField();
            tableAmount.setPromptText("Table Amount");
            tableAmount.setPrefWidth(150);

            waiterLabel = new Label("Waiters:");
            waiterAmount = new TextField();
            waiterAmount.setPromptText("Waiter Amount");
            waiterAmount.setPrefWidth(150);

            chefLabel = new Label("Chefs:");
            chefAmount = new TextField();
            chefAmount.setPromptText("Chef Amount");
            chefAmount.setPrefWidth(150);

            // label to display errors
            errorLabel = new Label();
            errorLabel.getStyleClass().add("error");

            // result label to display total time

            resultLabel = new Label("Total Time (minutes):");
            result = new Label();
            result.setPrefWidth(150);

            // labels to display financial information
            revenueLabel = new Label("Revenue: 0.00€");

            expensesLabel = new Label("Expenses: 0.00€");

            netProfitLabel = new Label("Net Profit: 0.00€");

            /*
            // event Log area with scroll
            eventLog = new TextArea();
            eventLog.setEditable(false);
            eventLog.setWrapText(true);
            eventLog.setPrefHeight(200);
            eventLog.setScrollTop(Double.MAX_VALUE);
             */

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
            grid.add(resetButton, 2, 7);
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
        revenueLabel.setText("Revenue: $" + String.format("%.2f", revenue));
        //addEventToLog("Revenue updated: $" + String.format("%.2f", revenue));
    }

    @Override
    public void updateExpenses(double expenses) {
        expensesLabel.setText("Expenses: $" + String.format("%.2f", expenses));
        //addEventToLog("Expenses updated: $" + String.format("%.2f", expenses));
    }

    @Override
    public void updateNetProfit(double netProfit) {
        netProfitLabel.setText("Net Profit: $" + String.format("%.2f", netProfit));
        //addEventToLog("Net profit updated: $" + String.format("%.2f", netProfit));
    }

    @Override
    public void updateTime(double time) {
        DecimalFormat formatter = new DecimalFormat("#0.00");
        this.result.setText(formatter.format(time));
    }

    @Override
    public void updateCustomersArrived(int amount) {
        customersArrived.setText(Integer.toString(amount));
    }

    @Override
    public void updateTakeAwaysArrived(int amount) {
        takeAwaysArrived.setText(Integer.toString(amount));
    }

    @Override
    public void updateCustomersServed(int amount) {
        customersServed.setText(Integer.toString(amount));
    }

    @Override
    public void updateTakeAwaysServed(int amount) {
        takeAwaysServed.setText(Integer.toString(amount));
    }

    @Override
    public void updateCustomerThroughput(double throughput) {
        customerThroughput.setText(Double.toString(throughput));
    }

    @Override
    public void updateTakeAwayThroughput(double throughput) {
        takeAwayThroughput.setText(Double.toString(throughput));
    }

    @Override
    public void updateBusyTime(double busyTime) {
        this.busyTime.setText(Double.toString(busyTime));
    }
}
