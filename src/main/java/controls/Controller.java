package controls;

import javafx.application.Platform;
import simu.framework.*;
import simu.model.*;
import simu.model.customerTypes.Customer;
import simu.model.customerTypes.TakeAway;
import view.*;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private ISimuUI ui;
	private final Finance finance;
	private final Clock clock = Clock.getInstance();

	public Controller(ISimuUI ui) {
		this.ui = ui;
		this.finance = new Finance();
	}

	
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
	public void updateUI() { // Tätä pitää muuttaa. Getterit Customer, takeaway, finance, clock, ja servicepoint luokissa.
		Platform.runLater(() -> {
			ui.updateRevenue(finance.getTotalRevenue());
			ui.updateExpenses(finance.getTotalExpenses());
			ui.updateNetProfit(finance.getNetProfit());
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
	public void displayResults() {
		Platform.runLater(() -> {
			// getterit on myEnginen lopussa.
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

	@Override
	public void resetSimu() {
		if (engine != null && engine instanceof Thread) {
			((Thread) engine).interrupt();
			engine.resetEngine();
		}
		finance.reset();
		ui.getVisu().resetCustomerCount();
		Platform.runLater(() -> {
			ui.getVisu().emptyScreen();
			ui.updateRevenue(0);
			ui.updateExpenses(0);
			ui.updateNetProfit(0);
			ui.setEndTime(0);
		});
	}



}
