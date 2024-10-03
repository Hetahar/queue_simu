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
    public void start(Stage primaryStage) throws IOException {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/PizzaRexVisu.fxml"));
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
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }
    public static void main(String[] args) {
        launch(args);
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
