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

    private IControllerForView controller;
    private TextField time, delay, tableAmount, waiterAmount, chefAmount;
    private Label result, errorLabel, revenueLabel, expensesLabel, netProfitLabel, timeLabel;
    //private TextArea eventLog;

    private Button startButton, slowDownButton, addSpeedButton, resetButton;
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
        try {
            primaryStage.setOnCloseRequest(t -> {
                Platform.exit();
                System.exit(0);
            });

            primaryStage.setTitle("Simulator");
            setupUI(primaryStage);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void setupUI(Stage primaryStage) {
        // labels that change
        errorLabel = new Label();
        result = new Label();
        revenueLabel = new Label("Revenue: 0.00€");
        expensesLabel = new Label("Expenses: 0.00€");
        netProfitLabel = new Label("Net Profit: 0.00€");

        setupInputFields();

        startButton = new Button("Start Simulation");
        startButton.setOnAction(event -> startSimulation());

        slowDownButton = new Button("Slow Down");
        slowDownButton.setOnAction(e -> {
            controller.slowDown();
            //addEventToLog("Simulation slowed down.");
        });

        addSpeedButton = new Button("Add Speed");
        addSpeedButton.setOnAction(e -> {
            controller.addSpeed();
            //addEventToLog("Simulation speed increased.");
        });

        resetButton = new Button("Reset");
        resetButton.setOnAction(e -> {
            controller.resetSimu();
            simuActive = false;
            startButton.setDisable(false);
            //addEventToLog("Simulation reset.");
        });

        /*
        // event Log area with scroll
        eventLog = new TextArea();
        eventLog.setEditable(false);
        eventLog.setWrapText(true);
        eventLog.setPrefHeight(200);
        eventLog.setScrollTop(Double.MAX_VALUE);
         */

        /*
        // adding event log to layout
        VBox logBox = new VBox(eventLog);
        logBox.setPrefWidth(400);
        logBox.setPadding(new Insets(10, 10, 10, 10));
         */

        screen = new Visualization(400, 200);

        // layout for the whole UI
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(15));

        // hbox for input fields
        HBox inputBox = new HBox();
        inputBox.setPadding(new Insets(15, 12, 15, 12));
        inputBox.setSpacing(10);
        inputBox.getChildren().add(setupGridPane());

        // hbox for layout and visualization
        HBox mainLayout = new HBox(10);
        mainLayout.getChildren().addAll(inputBox, (Canvas) screen);

        // adding all elements to the layout
        layout.getChildren().addAll(mainLayout, errorLabel, startButton, slowDownButton, addSpeedButton, resetButton, revenueLabel, expensesLabel, netProfitLabel, result);

        Scene scene = new Scene(layout);

        // pizza cursor
        Image pizzaImage = new Image(getClass().getResourceAsStream("/cursor.png"));
        ImageCursor pizzaCursor = new ImageCursor(pizzaImage);
        scene.setCursor(pizzaCursor);
        scene.getStylesheets().add(this.getClass().getResource("/style.css").toExternalForm());

        primaryStage.setScene(scene);
    }

    private void setupInputFields() {
        time = createTextField("Give Time");
        delay = createTextField("Give Delay");
        tableAmount = createTextField("Table Amount");
        waiterAmount = createTextField("Waiter Amount");
        chefAmount = createTextField("Chef Amount");
    }

    private TextField createTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setPrefWidth(150);
        return textField;
    }

    private HBox setupGridPane() {
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setVgap(10);
        grid.setHgap(5);

        grid.add(new Label("Simulation Time (in days):"), 0, 0);
        grid.add(time, 1, 0);
        grid.add(new Label("Delay:"), 0, 1);
        grid.add(delay, 1, 1);
        grid.add(new Label("Tables:"), 0, 2);
        grid.add(tableAmount, 1, 2);
        grid.add(new Label("Waiters:"), 0, 3);
        grid.add(waiterAmount, 1, 3);
        grid.add(new Label("Chefs:"), 0, 4);
        grid.add(chefAmount, 1, 4);
        grid.add(new Label("Total Time:"), 0, 5);
        grid.add(result, 1, 5);

        return new HBox(grid);
    }

    private void startSimulation() {
        errorLabel.setText("");
        try {
            if (!simuActive) {
                simuActive = true;
                controller.startSimu();
                controller.updateFinanceUI();
                startButton.setDisable(true);
                //addEventToLog("Simulation started.");
            }
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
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

    private void resetSimulation() {
        controller.resetSimu();
        simuActive = false;
        startButton.setDisable(false);
    }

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
}
