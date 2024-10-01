package controls;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import simu.framework.*;
import simu.model.*;
import view.*;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private ISimuUI ui;
	private final Finance finance;

	public Controller(ISimuUI ui) {
		this.ui = ui;
		this.finance = new Finance();
	}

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
	private TextField result;

	@FXML
	private TextField revenueAmount;

	@FXML
	private TextField expensesAmount;

	@FXML
	private TextField netProfitAmount;

	@FXML
	private Pane customerArrival;

	@FXML
	private Pane pizzaQueue;

	@FXML
	private AnchorPane base;

	
	// Moottorin ohjausta:
		
	@Override
	public void startSimu() {
		engine = new MyEngine(this);
		try {
			engine.setSimuTime(ui.getTime());
			engine.setDelay(ui.getDelay());
			engine.setTableAmount(ui.getTableAmount());
			engine.setWaiterAmount(ui.getWaiterAmount());
			engine.setChefAmount(ui.getChefAmount());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("Input must be a number");
		}
		ui.getVisu().emptyScreen();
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
			ui.updateRevenue(finance.getTotalRevenue());
			ui.updateExpenses(finance.getTotalExpenses());
			ui.updateNetProfit(finance.getNetProfit());
		});
	}

	@Override
	public void showEndTime(double time) {
		Platform.runLater(() -> ui.setEndTime(time));
	}

	
	@Override
	public void visualizeCustomer() {
		Platform.runLater(() -> ui.getVisu().newCustomer());
	}



}
