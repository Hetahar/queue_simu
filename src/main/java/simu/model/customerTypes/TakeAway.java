package simu.model.customerTypes;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import simu.framework.Trace;

@Entity
@Table(name = "takeaways")
public class TakeAway extends AbstractCustomer {
    private static int takeAwayAmount = 0;
    private static int takeAwaysServed = 0;
    private static double averageThroughputTime;
    private static double totalThroughputTime;
    private final String type;

    public TakeAway() {
        super();
        type = "Takeaway";
        takeAwayAmount++;
        Trace.out(Trace.Level.INFO, "New takeaway order" + id + " arrived at " + arrivalTime);
    }

    @Override
    public void report(){
        Trace.out(Trace.Level.INFO, "\nTakeaway "+ id + " ready! ");
        Trace.out(Trace.Level.INFO, "Takeaway "+id+ " arrived: " +arrivalTime);
        Trace.out(Trace.Level.INFO,"Takeaway "+id+ " left: " +exitTime);
        Trace.out(Trace.Level.INFO,"Takeaway "+id+ " took to process: " +(exitTime-arrivalTime));
        totalThroughputTime += (exitTime-arrivalTime);
        averageThroughputTime = totalThroughputTime/takeAwayAmount;
        System.out.println("Takeaway throughput average time: "+ averageThroughputTime);
    }

    public String getType() {
        return type;
    }

    public int getId() {
        return super.getId();
    }

    public static int getTakeAwayAmount() {
        return takeAwayAmount;
    }

    public static int getTakeAwaysServed() {
        return takeAwaysServed;
    }

    public static void updateTakeAwaysServed() {
        takeAwaysServed++;
    }

    public static double getAverageThroughputTime() {
        return averageThroughputTime;
    }

    public static double getTotalThroughputTime() {
        return totalThroughputTime;
    }
}
