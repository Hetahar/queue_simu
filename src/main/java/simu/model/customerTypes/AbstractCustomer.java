package simu.model.customerTypes;

import jakarta.persistence.*;
import simu.framework.Clock;
import simu.model.Order;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name="customer_type",
        discriminatorType = DiscriminatorType.INTEGER)
public abstract class AbstractCustomer {
    protected double arrivalTime;
    protected double exitTime;
    @Id
    protected int id;
    private static int i = 1;
    protected static long sum = 0;
    @Column(name = "`table`")
    private int table;
    @OneToOne
    private Order order;

    public AbstractCustomer(){
        arrivalTime = Clock.getInstance().getTime();
        id = i++;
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

    public abstract void report();

    public abstract String getType();

    public int getTable() {
        return table;
    }

    public void setTable(int table) {
        this.table = table;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Order getOrder() {
        return order;
    }

    public static void setI(int i) {
        AbstractCustomer.i = i;
    }
}
