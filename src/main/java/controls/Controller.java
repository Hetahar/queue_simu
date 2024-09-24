package controls;

import javafx.application.Platform;
import simu.framework.*;
import simu.model.*;
import view.*;

public class Controller implements IControllerForModel, IControllerForView {

	private IEngine engine;
	private ISimuUI ui;
	private Finance finance;
	private static final int MINUTES_IN_DAY = 720;

	public Controller(ISimuUI ui) {
		this.ui = ui;
		this.finance = new Finance();
	}

	@Override
	public void startSimu() {
		engine = new MyEngine(this);
		engine.setSimuTime(convertTime(ui.getTime())); // converts time to minutes
		engine.setDelay(ui.getDelay());
		engine.setTableAmount(ui.getTableAmount());
		engine.setWaiterAmount(ui.getWaiterAmount());
		engine.setChefAmount(ui.getChefAmount());
		ui.getVisu().emptyScreen();
		((Thread) engine).start();
	}

	@Override
	public double convertTime(double time) {
        return time * MINUTES_IN_DAY;
	}

	@Override
	public void slowDown() {
		engine.setDelay((long) (engine.getDelay() * 1.10));
	}

	@Override
	public void addSpeed() {
		engine.setDelay((long) (engine.getDelay() * 0.9));
	}

	public void handleOrderCompletion(Order order) {
		// calculate revenue and expenses for the order
		finance.getOrderRev(order);
		finance.addOrderExp(order);

		// update the UI with the finance data
		updateFinanceUI();
	}

	// updates the finance display in the UI
	private void updateFinanceUI() {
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
