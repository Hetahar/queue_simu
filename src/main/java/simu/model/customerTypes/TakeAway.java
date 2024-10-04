package simu.model.customerTypes;

import simu.framework.Trace;

public class TakeAway extends AbstractCustomer {
    private static int takeAwayAmount = 0;
    private static long totalResponseTime = 0;
    private final String type;

    public TakeAway() {
        super();
        type = "Takeaway";
        takeAwayAmount++;
        Trace.out(Trace.Level.INFO, "New takeaway order" + id + " arrived at " + arrivalTime);
    }

    @Override
    public void report() {
        Trace.out(Trace.Level.INFO, "\nTakeaway " + id + " ready! ");
        Trace.out(Trace.Level.INFO, "Takeaway " + id + " arrived: " + arrivalTime);
        Trace.out(Trace.Level.INFO, "Takeaway " + id + " left: " + exitTime);
        Trace.out(Trace.Level.INFO, "Takeaway " + id + " took to process: " + getResponseTime());
        lastResponseTime = getResponseTime();
        totalResponseTime += lastResponseTime;
        double average = (double) totalResponseTime / takeAwayAmount;
        System.out.println("Takeaway throughput average time: " + average);
    }

    public String getType() {
        return type;
    }

    public int getId() {
        return super.getId();
    }

    public static long getTotalResponseTime() {
        return totalResponseTime;
    }
}