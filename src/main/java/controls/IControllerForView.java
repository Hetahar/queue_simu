package controls;

public interface IControllerForView {

    // Rajapinta, joka tarjotaan  käyttöliittymälle:

    void startSimu();
    void addSpeed();
    void slowDown();
    double convertTime(double time);
}
