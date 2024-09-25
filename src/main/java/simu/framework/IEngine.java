package simu.framework;

public interface IEngine {

    public void setSimuTime(double time);
    double convertTime(double time);
    public void setDelay(long time);
    public void setTableAmount(int amount);
    public void setWaiterAmount(int amount);
    public void setChefAmount(int amount);
    public long getDelay();
}
