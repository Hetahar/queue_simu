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

    private Button startButton;
    private Button slowDownButton;
    private Button addSpeedButton;
    private CheckBox discountDayCheckBox;

    private IVisualization screen;

    @Override
    public void init() {
        Trace.setTraceLevel(Level.INFO);
        controller = new Controller(this);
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
                    controller.startSimu();
                    startButton.setDisable(true);
                    discountDayCheckBox.setDisable(true);
                } catch (Exception e) {
                    errorLabel.setText(e.getMessage());
                }
            });

            slowDownButton = new Button();
            slowDownButton.setText("Slow Down");
            slowDownButton.setOnAction(e -> {
                controller.slowDown();
            });

            addSpeedButton = new Button();
            addSpeedButton.setText("Add Speed");
            addSpeedButton.setOnAction(e -> {
                controller.addSpeed();
            });

            discountDayCheckBox = new CheckBox("Discount Day");
            discountDayCheckBox.setOnAction(e -> {
                controller.toggleDiscountDay(discountDayCheckBox.isSelected());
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
            resultLabel = new Label("Total Time:");
            result = new Label();
            result.setPrefWidth(150);

            // labels to display financial information
            revenueLabel = new Label("Revenue: 0.00€");
            expensesLabel = new Label("Expenses: 0.00€");
            netProfitLabel = new Label("Net Profit: 0.00€");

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
            grid.add(discountDayCheckBox, 0, 8);
            grid.add(revenueLabel, 0, 9);
            grid.add(expensesLabel, 0, 10);
            grid.add(netProfitLabel, 0, 11);

            screen = new Visualization(400, 200);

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
    }

    public void disableSpeedButtons() {
        addSpeedButton.setDisable(true);
        slowDownButton.setDisable(true);
    }

    @Override
    public IVisualization getVisu() {
        return screen;
    }

    @Override
    public void updateRevenue(double revenue) {
        revenueLabel.setText("Revenue: $" + String.format("%.2f", revenue));
    }

    @Override
    public void updateExpenses(double expenses) {
        expensesLabel.setText("Expenses: $" + String.format("%.2f", expenses));
    }

    @Override
    public void updateNetProfit(double netProfit) {
        netProfitLabel.setText("Net Profit: $" + String.format("%.2f", netProfit));
    }
}