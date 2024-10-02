package controls;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import simu.framework.*;
import simu.model.*;
import view.*;

import java.text.DecimalFormat;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private ISimuUI ui;
	private final Finance finance;

	public Controller(ISimuUI ui) {
		this.finance = new Finance();
		this.ui = ui;
	}


	private IVisualization screen;
	private IVisualization screen2;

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
	private TextField time;

	@FXML
	private TextField tableAmount;

	@FXML
	private TextField waiterAmount;

	@FXML
	private TextField chefAmount;

	@FXML
	private Label result;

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
	private AnchorPane root;

	@FXML
	private Label resultLabel;

	@FXML
	private Label readyCustomersLabel;

	@FXML
	private void initialize(){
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

		// label to display errors
//            errorLabel = new Label();
//            errorLabel.getStyleClass().add("error");

		double pizzaQueueWidth = pizzaQueue.getPrefWidth();
		double pizzaQueueHeight = pizzaQueue.getPrefHeight();

		screen = new Visualization3((int) pizzaQueueWidth, (int) pizzaQueueHeight);
		screen2 = new Visualization3((int) pizzaQueueWidth, (int) pizzaQueueHeight);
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
		ui.getVisu().emptyScreen();
		((Thread) engine).start();
		((Thread) engine).start();
	}
	
	@Override
	public void slowDown() { // hidastetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*1.10));
	}

	@Override
	public void addSpeed() { // nopeutetaan moottorisäiettä
		engine.setDelay((long)(engine.getDelay()*0.9));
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
	public void showEndTime(double time) {
		Platform.runLater(() -> setEndTime(time));
	}

	
	@Override
	public void visualizeCustomer() {
		Platform.runLater(() -> ui.getVisu().newCustomer());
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
