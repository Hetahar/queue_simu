package controls;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

import simu.framework.*;
import simu.model.*;
import view.*;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private final Finance finance;

	//visualization mid operation
	private IVisualization screen;
	private IVisualization screen2;
	private ImageView pizzaImageView;

	//fxml elements
	@FXML
	private Label errorLabel;
	@FXML
	public Button startButton, addSpeedButton, slowDownButton;
	@FXML
	public TextField simuTime, delay, tableAmount, waiterAmount, chefAmount;
	@FXML
	private Label revenueAmount, expensesAmount, netProfitAmount, resultLabel, readyCustomersLabel;
	@FXML
	private Pane customerArrival, pizzaQueue, pizzaCharger;

	// constructor
	public Controller() {
		this.finance = new Finance();
	}

	@FXML
	private void initialize() {
		screen = new Visualization3(500, 100); //customerArrival pane size
		screen2 = new Visualization3(500, 100); //pizzaQueue pane size

		customerArrival.getChildren().add((Canvas) screen);
		pizzaQueue.getChildren().add((Canvas) screen2);
		screen.emptyScreen();

		pizzaImageView = new ImageView();
		pizzaCharger.getChildren().add(pizzaImageView);
	}

	@Override
	public void startSimu() {
		engine = new MyEngine(this);
		setEngineParameters();
		((Thread) engine).start();
	}

	// sets the parameters for the engine
	@Override
	public void setEngineParameters() {
		try {
			engine.setSimuTime(getTime());
			engine.setDelay(getDelay());
			engine.setTableAmount(getTableAmount());
			engine.setWaiterAmount(getWaiterAmount());
			engine.setChefAmount(getChefAmount());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Input must be a number");
		}
	}

	// method to handle simulation start when the start button is pressed
	@FXML
	@Override
	public void handleStartSimu() {
		errorLabel.setText("");
		try {
			startSimu();
			startButton.setDisable(true);
		} catch (Exception e) {
			errorLabel.setText(e.getMessage());
		}
	}

	// method to slow down the simulation
	@FXML
	@Override
	public void slowDown() { // hidastetaan moottorisäiettä
		adjustDelay(1.1);
	}

	// method to speed up the simulation
	@FXML
	@Override
	public void addSpeed() { // nopeutetaan moottorisäiettä
		adjustDelay(0.9);
	}

	// method to adjust the delay of the engine
	public void adjustDelay(double factor) {
		engine.setDelay((long) (engine.getDelay() * factor));
	}

	// calculate revenue and expenses for the order
	@Override
	public void handleOrderCompletion(Order order) {
		finance.addOrderRev(order);
		finance.addOrderExp(order);
		updateFinanceUI(); // update the UI with the finance data
	}

	// updates the finance display in the UI
	@Override
	public void updateFinanceUI() {
		Platform.runLater(() -> {
			updateRevenue(finance.getTotalRevenue());
			updateExpenses(finance.getTotalExpenses());
			updateNetProfit(finance.getNetProfit());
		});
	}

	@Override
	public void showReadyCustomers(int counter) {
		Platform.runLater(() -> setReadyCustomers(counter));
	}

	/*
	@Override
	public void updatePizzaCharger(int quarter) {
		//load and display the appropriate pizza image based on how long the simu has been running
		String imagePath = "";
		switch (quarter) {
			case 1:
				imagePath = "/QuarterPizza.png";
				break;
			case 2:
				imagePath = "/HalfPizza.png";
				break;
			case 3:
				imagePath = "/ThreeQuarters.png";
				break;
			case 4:
				imagePath = "/FullPizza.png";
				break;
		}

		//set the new image for the pizza charger
		int imageWidth = 100;
		int imageHeight = 100;

		Image pizzaImage = new Image(getClass().getResourceAsStream(imagePath), imageWidth, imageHeight, true, true);
		pizzaImageView.setImage(pizzaImage);
	} */

	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> setEndTime(time));
	}

	@Override
	public void visualizeCustomer() {
		Platform.runLater(() -> getVisu().newCustomerImage());
	}

	public double getTime() {
		return Double.parseDouble(simuTime.getText());
	}

	public long getDelay() {
		return Long.parseLong(delay.getText());
	}


	public int getTableAmount() {
		return Integer.parseInt(tableAmount.getText());
	}

	public int getWaiterAmount() {
		return Integer.parseInt(waiterAmount.getText());
	}

	public int getChefAmount() {
		return Integer.parseInt(chefAmount.getText());
	}

	public void setEndTime(double time) {
		DecimalFormat formatter = new DecimalFormat("#0.00");
		this.resultLabel.setText("Total time: " + formatter.format(time));
		disableSpeedButtons();
	}

	public void setReadyCustomers(int counter) {
		this.readyCustomersLabel.setText("Ready customers: " + counter);
	}

	public void disableSpeedButtons() {
		addSpeedButton.setDisable(true);
		slowDownButton.setDisable(true);
	}

	public IVisualization getVisu() {
		return screen;
	}

	// methods to update the financial display
	public void updateRevenue(double revenue) {
		revenueAmount.setText(String.format("%.2f", revenue));
	}

	public void updateExpenses(double expenses) {
		expensesAmount.setText(String.format("%.2f", expenses));
	}

	public void updateNetProfit(double netProfit) {
		netProfitAmount.setText(String.format("%.2f", netProfit));
	}

	@FXML
    @Override
    public void resetSimu() {
        if (engine != null && engine instanceof Thread) {
            ((Thread) engine).interrupt();
            engine.resetEngine();
        }
        finance.reset();
        getVisu().resetCustomerCount();
        Platform.runLater(() -> {
            getVisu().emptyScreen();
			getVisu().resetCustomerCount();
            updateRevenue(0);
            updateExpenses(0);
            updateNetProfit(0);
			setReadyCustomers(0);
            setEndTime(0);
        });
    }
	// method to toggle discount day
	@Override
	public void toggleDiscountDay() {
		Pizza.setDiscountDay(!Pizza.isDiscountDay());
		ArrivalProcess.setDiscountDay(!ArrivalProcess.isDiscountDay());
		//errorLabel.setText("Discount day: " + Pizza.isDiscountDay());
	}
}
