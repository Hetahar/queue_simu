package controls;

import simu.model.Order;

public interface IControllerForView {

    // interface for the ui
    void updateFinanceUI();
    void updateUI();
    void showEndResults();
    void visualizeCustomer();
    void visualizeOrder();
    void deleteOrderImage();
    void updatePizzaCharger(int quarter);
    void openSpecWindow();
}
