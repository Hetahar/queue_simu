package controls;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import javafx.stage.Stage;
import simu.framework.*;
import simu.model.*;
import view.*;

import java.text.DecimalFormat;
import java.util.HashMap;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private Finance finance;

	//visualization mid operation
	private IVisualization screen;
	private IVisualization screen2;
	private ImageView pizzaImageView;

	//fxml elements
	@FXML
	private Button startButton, addSpeedButton, slowDownButton, resetButton;
	@FXML
	private TextField simuTime, delay, tableAmount, waiterAmount, chefAmount;
	@FXML
	private Label revenueAmount, expensesAmount, netProfitAmount, totalTimeAmount, readyCustomersAmount, errorLabel;
	@FXML
	private Pane customerArrival, pizzaQueue, pizzaCharger;
	@FXML
	private GridPane resultPane;

	private boolean specsGiven = false;
	private HashMap<String, Double> specs;

	// constructor
	public Controller() {
	}

	// --------- initialization ------------

	@FXML
	private void initialize() {
		screen = new Visualization3();
		screen2 = new Visualization4(500, 100); //pizzaQueue pane size
		customerArrival.getChildren().add((Canvas) screen);
		pizzaQueue.getChildren().add((Canvas) screen2);

		// pizza charger
		pizzaImageView = new ImageView();
		pizzaCharger.getChildren().add(pizzaImageView);

		initLayout();
	}

	private void initLayout() {
		resultPane.setVisible(false);
        screen.emptyScreen();
        screen2.emptyScreen();
		errorLabel.setText("");
		setButtons(false, true, true, true);
	}

	// --------- engine control methods ------------

	// starts the simulation
	@Override
	public void startSimu() {
		((Thread) engine).start();
	}

	// sets the parameters for the engine
	@Override
	public void initializeEngine() {
		try {
			if (specsGiven) {
				engine = new MyEngine(this, specs);
				this.finance = new Finance(specs);
			} else {
				engine = new MyEngine(this);
				this.finance = new Finance();
			}
			engine.setSimuTime(getTime());
			engine.setDelay(getDelay());
			engine.setTableAmount(getIntFromField(tableAmount));
			engine.setWaiterAmount(getIntFromField(waiterAmount));
			engine.setChefAmount(getIntFromField(chefAmount));
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Input must be a number");
		}
	}

	// handle the start button press
	@FXML
	@Override
	public void handleStartSimu() {
		try {
			setEngineParameters();
			setButtons(true, false, false, false);
			startSimu();
		} catch (Exception e) {
			errorLabel.setText(e.getMessage());
		}
	}

	// handle the reset button press
	@FXML
	@Override
	public void resetSimu() {
		if (engine != null && engine instanceof Thread) {
			((Thread) engine).interrupt();
			engine.resetEngine();
		}
		finance.reset();
		resetLayout();
	}

	// --------- speed control methods ------------

	// adjust delay to slow down the simulation
	@FXML
	@Override
	public void slowDown() { // hidastetaan moottorisäiettä
		adjustDelay(1.1);
	}

	// adjust delay to speed up the simulation
	@FXML
	@Override
	public void addSpeed() { // nopeutetaan moottorisäiettä
		adjustDelay(0.9);
	}

	// method to adjust the delay by a factor
	public void adjustDelay(double factor) {
		engine.setDelay((long) (engine.getDelay() * factor));
	}

	// --------- UI update methods ------------

	// updates the finance values in the UI
	@Override
	public void updateFinanceUI() {
		Platform.runLater(() -> {
			updateRevenue(finance.getTotalRevenue());
			updateExpenses(finance.getTotalExpenses());
			updateNetProfit(finance.getNetProfit());
		});
	}

	// calculate revenue and expenses for the order
	@Override
	public void handleOrderCompletion(Order order) {
		finance.addOrderRev(order);
		finance.addOrderExp(order);
		updateFinanceUI(); // update the UI with the finance data
	}

	@Override
	public void visualizeCustomer() {
		Platform.runLater(() -> getVisu().newCustomerImage());
	}

    @Override
    public void visualizeOrder() {
        Platform.runLater(() -> getVisu2().newOrderImage());
    }

    public void deleteOrderImage() {
        Platform.runLater(() -> getVisu2().deleteOrderImage());
    }

	@Override
	public void updatePizzaCharger(int quarter) {
		//load and display the appropriate pizza image based on how long the simu has been running
		String imagePath = "";
		switch (quarter) {
			case 1:
				imagePath = "/1of4.png";
				break;
			case 2:
				imagePath = "/1of2.png";
				break;
			case 3:
				imagePath = "/3of4.png";
				break;
			case 4:
				imagePath = "/fullPizzaCharger.png";
				break;
		}

		//set the new image for the pizza charger
		int imageWidth = 100;
		int imageHeight = 100;

		Image pizzaImage = new Image(getClass().getResourceAsStream(imagePath), imageWidth, imageHeight, true, true);
		pizzaImageView.setImage(pizzaImage);
	}

	// --------- simulation end methods ------------

	// display the results of the simulation
	@Override
	public void showResults(double time, int counter) {
		Platform.runLater(() -> {
			resultPane.setVisible(true);
			setEndTime(time);
			setReadyCustomers(counter);
			setButtons(true, true, true, false);
		});
	}

	public void setEndTime(double time) {
		DecimalFormat formatter = new DecimalFormat("#0.00");
		totalTimeAmount.setText(formatter.format(time));
	}

	public void setReadyCustomers(int counter) {
		readyCustomersAmount.setText(String.valueOf(counter));
	}

	public IVisualization getVisu2() {
		return screen2;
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

	// --------- helpers ------------

	public void setButtons(boolean start, boolean addSpeed, boolean slowDown, boolean reset) {
		startButton.setDisable(start);
		addSpeedButton.setDisable(addSpeed);
		slowDownButton.setDisable(slowDown);
		resetButton.setDisable(reset);
	}

	public double getTime() throws NumberFormatException {
		return Double.parseDouble(simuTime.getText());
	}

	public long getDelay() throws NumberFormatException {
		return Long.parseLong(delay.getText());
	}

	public int getIntFromField(TextField field) throws NumberFormatException {
		return Integer.parseInt(field.getText());
	}

	public IVisualization getVisu() {
		return screen;
	}

	public void resetLayout() {
		getVisu().emptyScreen();
		getVisu().resetCustomerCount();
		resultPane.setVisible(false);
		updateExpenses(0);
		updateRevenue(0);
		updateNetProfit(0);
		setButtons(false, true, true, true);
	}

	// --------- order specifications ------------

	// opens the order specifications window when the specification button is pressed
	@FXML
	public void openSpecWindow() {
		try {
			FXMLLoader loader = new FXMLLoader(getClass().getResource("/order_specifications.fxml"));
			Parent root = loader.load();

			Stage newStage = new Stage();
			newStage.setTitle("Order Specifications");
			newStage.setScene(new Scene(root));
			newStage.showAndWait();

			SpecsController specsController = loader.getController();
			specs = specsController.handleSave();
			specsGiven = true;

		} catch (Exception e) {
			System.err.println(e.getMessage());
			errorLabel.setText("Error opening order specifications");
		}
	}
}
