package controls;

public interface IControllerForView {

    // Rajapinta, joka tarjotaan  käyttöliittymälle:

    public void startSimu(int tables, int chefs, int waiters);
    public void addSpeed();
    public void slowDown();
}
