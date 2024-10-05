package simu.framework;

import java.util.HashMap;

public interface IEngine {

    void setSimuTime(double time);
    double convertTime(double time);
    void setDelay(long time);
    void setTableAmount(int amount);
    int getTableAmount();
    void setWaiterAmount(int amount);
    int getWaiterAmount();
    void setChefAmount(int amount);
    int getChefAmount();
    long getDelay();
    void resetEngine();
    void setSpecs(HashMap<String, Double> specs);
}
