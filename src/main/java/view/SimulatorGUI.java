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

    private TextField time;
    private TextField delay;
    private Label result;
    private Label timeLabel;
    private Label delayLabel;
    private Label resultLabel;
    private Label revenueLabel;
    private Label expensesLabel;
    private Label netProfitLabel;
    private TextArea eventLog;

    private Button startButton;
    private Button slowDownButton;
    private Button addSpeedButton;

    private IVisualization screen;

    @Override
    public void init() {
        Trace.setTraceLevel(Level.INFO);
        controller = new Controller(this);
        redirectConsoleOutput();
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                @Override
                public void handle(WindowEvent t) {
                    Platform.exit();
                    System.exit(0);
                }
            });

            primaryStage.setTitle("Simulator");

            startButton = new Button();
            startButton.setText("Start Simulation");
            startButton.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    controller.startSimu();
                    startButton.setDisable(true);
                    addEventToLog("Simulation started.");
                }
            });

            slowDownButton = new Button();
            slowDownButton.setText("Slow Down");
            slowDownButton.setOnAction(e -> {
                controller.slowDown();
                addEventToLog("Simulation slowed down.");
            });

            addSpeedButton = new Button();
            addSpeedButton.setText("Add Speed");
            addSpeedButton.setOnAction(e -> {
                controller.addSpeed();
                addEventToLog("Simulation speed increased.");
            });

            timeLabel = new Label("Simulation Time:");
            timeLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            time = new TextField("Give Time");
            time.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            time.setPrefWidth(150);

            delayLabel = new Label("Delay:");
            delayLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            delay = new TextField("Give Delay");
            delay.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            delay.setPrefWidth(150);

            resultLabel = new Label("Total Time:");
            resultLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            result = new Label();
            result.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));
            result.setPrefWidth(150);

            // labels to display financial information
            revenueLabel = new Label("Revenue: $0.00");
            revenueLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

            expensesLabel = new Label("Expenses: $0.00");
            expensesLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

            netProfitLabel = new Label("Net Profit: $0.00");
            netProfitLabel.setFont(Font.font("Tahoma", FontWeight.NORMAL, 20));

            // event Log area with scroll
            eventLog = new TextArea();
            eventLog.setEditable(false);
            eventLog.setWrapText(true);
            eventLog.setPrefHeight(200);
            eventLog.setScrollTop(Double.MAX_VALUE);

            HBox hBox = new HBox();
            hBox.setPadding(new Insets(15, 12, 15, 12));
            hBox.setSpacing(10);

            GridPane grid = new GridPane();
            grid.setAlignment(Pos.CENTER);
            grid.setVgap(10);
            grid.setHgap(5);

            grid.add(timeLabel, 0, 0);
            grid.add(time, 1, 0);
            grid.add(delayLabel, 0, 1);
            grid.add(delay, 1, 1);
            grid.add(resultLabel, 0, 2);
            grid.add(result, 1, 2);
            grid.add(startButton, 0, 3);
            grid.add(addSpeedButton, 0, 4);
            grid.add(slowDownButton, 1, 4);
            grid.add(revenueLabel, 0, 5);
            grid.add(expensesLabel, 0, 6);
            grid.add(netProfitLabel, 0, 7);

            screen = new Visualization(400, 200);

            // adding event log to layout
            VBox logBox = new VBox(eventLog);
            logBox.setPadding(new Insets(10, 10, 10, 10));
            hBox.getChildren().addAll(grid, (Canvas) screen, logBox);

            Scene scene = new Scene(hBox);
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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

    // method to add events to the event log
    private void addEventToLog(String message) {
        Platform.runLater(() -> {
            eventLog.appendText(message + "\n");
            eventLog.setScrollTop(Double.MAX_VALUE); // keep scroll at the bottom when new text is added
        });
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
    public void setEndTime(double time) {
        DecimalFormat formatter = new DecimalFormat("#0.00");
        this.result.setText(formatter.format(time));
        addEventToLog("Simulation ended.");
    }

    @Override
    public IVisualization getVisu() {
        return screen;
    }

    // methods to update the financial display
    @Override
    public void updateRevenue(double revenue) {
        revenueLabel.setText("Revenue: $" + String.format("%.2f", revenue));
        addEventToLog("Revenue updated: $" + String.format("%.2f", revenue));
    }

    @Override
    public void updateExpenses(double expenses) {
        expensesLabel.setText("Expenses: $" + String.format("%.2f", expenses));
        addEventToLog("Expenses updated: $" + String.format("%.2f", expenses));
    }

    @Override
    public void updateNetProfit(double netProfit) {
        netProfitLabel.setText("Net Profit: $" + String.format("%.2f", netProfit));
        addEventToLog("Net profit updated: $" + String.format("%.2f", netProfit));
    }
}
