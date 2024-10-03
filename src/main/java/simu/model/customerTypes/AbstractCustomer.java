package simu.model.customerTypes;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import simu.framework.Clock;
import simu.model.Order;

@Entity
public abstract class AbstractCustomer {
    protected double arrivalTime;
    protected double exitTime;
    @Id
    protected int id;
    private static int i = 1;
    protected static long sum = 0;
    private int table = 0;
    @OneToOne
    private Order order;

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
}
