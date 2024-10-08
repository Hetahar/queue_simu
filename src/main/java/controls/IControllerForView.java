package controls;

import simu.model.Order;

public interface IControllerForView {

    // interface for the ui
    void handleStartSimu();
    void startSimu();
    void resetSimu();
    void addSpeed();
    void slowDown();
    void handleOrderCompletion(Order order);
    void updateFinanceUI();
    void updateUI();
    void displayResults();
}
