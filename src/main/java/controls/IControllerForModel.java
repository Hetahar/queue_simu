package controls;

public interface IControllerForModel {

    // interface for the model
    void showEndResults();
    void visualizeCustomer();
    void visualizeOrder();
    void initializeEngine();
    void updateFinanceUI();
    void updatePizzaCharger(int quarter);
    void deleteOrderImage();
    void updateUI(double time, int customerCounter);
}
