package simu.model.customerTypes;

import simu.framework.Clock;
import simu.model.Order;

public abstract class AbstractCustomer {
    protected double arrivalTime;
    protected double exitTime;
    protected final int id;
    private static int i = 1;
    protected static long sum = 0;
    private int table = 0;
    private Order order;
    protected static long lastResponseTime = 0;

    public AbstractCustomer(){
        id = i++;
        arrivalTime = Clock.getInstance().getTime();
    }

    public double getExitTime() {
        return exitTime;
    }

    public void setExitTime(double exitTime) {
        this.exitTime = exitTime;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(double arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getId() {
        return id;
    }

    public static int getI() {
        return i;
    }

    public abstract void report();

    public abstract String getType();

    public int getTable() {
        return table;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }

    public static void setI(int num) {
        i = num;
    }

    public long getResponseTime() {
        return (long) (exitTime - arrivalTime);
    }

    public static long getTotalResponseTime() {
        return Customer.getTotalResponseTime() + TakeAway.getTotalResponseTime();
    }

    public static long getLastResponseTime() {
        return lastResponseTime;
    }
}
