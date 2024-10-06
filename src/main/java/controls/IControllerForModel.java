package controls;

public interface IControllerForModel {

    // Rajapinta, joka tarjotaan moottorille:

    public void showEndTime(double time);
    public void visualizeCustomer();
    public void visualizeOrder();
    public void updateFinanceUI();
    public void showReadyCustomers(int counter);
    public void updatePizzaCharger(int quarter);
    public void deleteOrderImage();
}
