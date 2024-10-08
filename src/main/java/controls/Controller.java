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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;

import javafx.stage.Stage;
import simu.framework.*;
import simu.model.*;
import simu.model.customerTypes.Customer;
import simu.model.customerTypes.TakeAway;
import view.*;

import java.text.DecimalFormat;
import java.util.HashMap;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private Finance finance;
    private ISimuUI ui;
    private final Clock clock = Clock.getInstance();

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

	// --------- initialization ------------

	@FXML
	private void initialize() {
		screen = new Visualization3(500,100);
		screen2 = new Visualization4(500,100);
		customerArrival.getChildren().add((Canvas) screen);
		pizzaQueue.getChildren().add((Canvas) screen2);

		// pizza charger
		pizzaImageView = new ImageView();
		pizzaCharger.getChildren().add(pizzaImageView);

		initLayout();
	}

	// method to initialize the layout elements
	private void initLayout() {
		setVisibility(false, true); // hide the result pane and show the pizza charger
        screen.emptyScreen(); // clear the customer visualization
        screen2.emptyScreen(); // clear the order visualization
		errorLabel.setText(""); // clear the error label
		setButtons(false, true, true, true); // set the button states
	}

	// --------- engine control methods ------------

	// starts the simulation
	@Override
	public void startSimu() {
		((Thread) engine).start();
	}

	// initializes the engine and sets the parameters for the simulation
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
			initializeEngine();
			setVisibility(false, true);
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
			updateFinance(revenueAmount, finance.getTotalRevenue());
			updateFinance(expensesAmount, finance.getTotalExpenses());
			updateFinance(netProfitAmount, finance.getNetProfit());
			});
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
	public void updateUI(double time, int readyCustomers) {
		Platform.runLater(() -> {
			setEndTime(time);
			setReadyCustomers(readyCustomers);
            ui.updateTime(clock.getTime());
            ui.updateCustomersArrived(Customer.getCustomerAmount());
            ui.updateCustomersServed(Customer.getCustomersServed());
            ui.updateTakeAwaysServed(TakeAway.getTakeAwaysServed());
            ui.updateTakeAwaysArrived(TakeAway.getTakeAwayAmount());
            ui.updateCustomerThroughput(Customer.getAverageThroughputTime());
            ui.updateTakeAwayThroughput(TakeAway.getAverageThroughputTime());
            ui.updateBusyTime(ServicePoint.getTotalBusyTime());
		});
	}

	@Override
	public void visualizeCustomer() {
		Platform.runLater(() -> getVisu().newCustomerImage());}

    @Override
    public void visualizeOrder() {
        Platform.runLater(() -> getVisu2().newOrderImage());
    }

	@Override
    public void deleteOrderImage() {
        Platform.runLater(() -> getVisu2().deleteOrderImage());
    }

	@Override
	public void updatePizzaCharger(int quarter) {
		//load and display the appropriate pizza image based on how long the simu has been running
		String imagePath = "";
		switch (quarter) {
			case 0:
				imagePath = "";
				break;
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

	// display the results of the simulation when it ends
	@Override
	public void showEndResults() {
		Platform.runLater(() -> {
			setVisibility(true, false);
			setButtons(true, true, true, false);
		});
	}

	// --------- setters ------------

	public void setEndTime(double time) {
		DecimalFormat formatter = new DecimalFormat("#0.00");
		totalTimeAmount.setText(formatter.format(time));
	}

	public void setReadyCustomers(int counter) {
		readyCustomersAmount.setText(String.valueOf(counter));
	}

	// --------- ongoing result update methods ------------

	public void updateFinance(Label label, double value) {
		label.setText(String.format("%.2f", value));
	}

	// --------- helpers ------------

	public void setButtons(boolean start, boolean addSpeed, boolean slowDown, boolean reset) {
		startButton.setDisable(start);
		addSpeedButton.setDisable(addSpeed);
		slowDownButton.setDisable(slowDown);
		resetButton.setDisable(reset);
	}

	public void setVisibility(boolean resultVisibility, boolean chargerVisibility) {
		resultPane.setVisible(resultVisibility);
		pizzaCharger.setVisible(chargerVisibility);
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

	public IVisualization getVisu2() {
		return screen2;
	}

	public void resetLayout() {
		getVisu().emptyScreen(); // clear the customer visualization
		getVisu2().emptyScreen(); // clear the order visualization
		getVisu().resetCustomerCount(); // reset the customer count
		getVisu2().resetCustomerCount(); // reset the order count
		setVisibility(false, true);
		updatePizzaCharger(0);
		updateFinance(revenueAmount, 0);
		updateFinance(expensesAmount, 0);
		updateFinance(netProfitAmount, 0);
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
