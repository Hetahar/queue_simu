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

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private final Finance finance;

	public Controller() {
		this.finance = new Finance();
	}

	//visualization mid operation
	private IVisualization screen;
	private IVisualization screen2;
	private ImageView pizzaImageView;

	//fxml elements
	@FXML
	private Label errorLabel;

	@FXML
	public Button startButton;

	@FXML
	public Button addSpeedButton;

	@FXML
	public Button slowDownButton;

	@FXML
	public TextField simuTime;

	@FXML
	private TextField delay;

	@FXML
	private TextField tableAmount;

	@FXML
	private TextField waiterAmount;

	@FXML
	private TextField chefAmount;

	@FXML
	private Label revenueAmount;

	@FXML
	private Label expensesAmount;

	@FXML
	private Label netProfitAmount;

	@FXML
	private Pane customerArrival;

	@FXML
	private Pane pizzaQueue;

	@FXML
	private Label resultLabel;

	@FXML
	private Label readyCustomersLabel;

	@FXML
	private Pane pizzaCharger;

	@FXML Button resetButton;

	@FXML
	private void initialize() {
		screen = new Visualization3(500, 100); //customerArrival pane size
		screen2 = new Visualization4(500, 100); //pizzaQueue pane size
		customerArrival.getChildren().add((Canvas) screen);
		pizzaQueue.getChildren().add((Canvas) screen2);
		screen.emptyScreen();
		screen2.emptyScreen();
		pizzaImageView = new ImageView();
		pizzaCharger.getChildren().add(pizzaImageView);

		startButton.setOnAction(event -> {
			errorLabel.setText("");
			try {
				startSimu();
				startButton.setDisable(true);
				//addEventToLog("Simulation started.");
			} catch (Exception e) {
				errorLabel.setText(e.getMessage());
			}
		});

		slowDownButton.setOnAction(e -> {
			slowDown();
			//addEventToLog("Simulation slowed down.");
		});

		addSpeedButton.setOnAction(e -> {
			addSpeed();
			//addEventToLog("Simulation speed increased.");
		});

		resetButton.setOnAction(e -> {
			resetSimu();
			startButton.setDisable(false);
		});

		// label to display errors
//            errorLabel = new Label();
//            errorLabel.getStyleClass().add("error");
	}


	// Moottorin ohjausta:

	@Override
	public void startSimu() {
		engine = new MyEngine(this);
		try {
			engine.setSimuTime(getTime());
			engine.setDelay(getDelay());
			engine.setTableAmount(getTableAmount());
			engine.setWaiterAmount(getWaiterAmount());
			engine.setChefAmount(getChefAmount());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Input must be a number");
		}
		((Thread) engine).start();
		((Thread) engine).start();
	}

	@Override
	public void slowDown() { // hidastetaan moottorisäiettä
		engine.setDelay((long) (engine.getDelay() * 1.10));
	}

	@Override
	public void addSpeed() { // nopeutetaan moottorisäiettä
		engine.setDelay((long) (engine.getDelay() * 0.9));
	}

	public void handleOrderCompletion(Order order) {
		// calculate revenue and expenses for the order
		finance.addOrderRev(order);
		finance.addOrderExp(order);

		// update the UI with the finance data
		updateFinanceUI();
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

	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> setEndTime(time));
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
	public void resetSimu() {
		if (engine != null && engine instanceof Thread) {
			((Thread) engine).interrupt();
			engine.resetEngine();
		}
		finance.reset();
		getVisu().resetCustomerCount();
		getVisu2().resetCustomerCount();
		Platform.runLater(() -> {
			getVisu().emptyScreen();
			getVisu2().emptyScreen();
			updateRevenue(0);
			updateExpenses(0);
			updateNetProfit(0);
			setEndTime(0);
			showReadyCustomers(0);
			addSpeedButton.setDisable(false);
			slowDownButton.setDisable(false);
			pizzaImageView.setImage(new Image(getClass().getResourceAsStream(""), 0, 0, true, true));
		});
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
		//addEventToLog("Simulation ended.");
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

	public IVisualization getVisu2() {
		return screen2;
	}

	// methods to update the financial display
	public void updateRevenue(double revenue) {
		revenueAmount.setText(String.format("%.2f", revenue));
		//addEventToLog("Revenue updated: $" + String.format("%.2f", revenue));
	}

	public void updateExpenses(double expenses) {
		expensesAmount.setText(String.format("%.2f", expenses));
		//addEventToLog("Expenses updated: $" + String.format("%.2f", expenses));
	}

	public void updateNetProfit(double netProfit) {
		netProfitAmount.setText(String.format("%.2f", netProfit));
		//addEventToLog("Net profit updated: $" + String.format("%.2f", netProfit));
	}
}
