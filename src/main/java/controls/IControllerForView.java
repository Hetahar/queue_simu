package controls;

import simu.model.Order;

public interface IControllerForView {

    // Rajapinta, joka tarjotaan  käyttöliittymälle:

    void startSimu();
    void addSpeed();
    void slowDown();
    void handleOrderCompletion(Order order);
    void updateFinanceUI();
    void toggleDiscountDay(boolean selected);
}
