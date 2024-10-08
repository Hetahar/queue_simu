package simu.model.customerTypes;

import simu.framework.*;

public class Customer extends AbstractCustomer {
	private static int customerAmount = 0;
	private static long totalResponseTime = 0;
	private final String type;
	private final int table;
	private double averageThroughput;

	public Customer(int table) {
		super();
		this.table = table;
		type = "Customer";
		customerAmount++;
		arrivalTime = Clock.getInstance().getTime();
		Trace.out(Trace.Level.INFO, "New customer " + id + " arrived at " + arrivalTime);
	}

	@Override
	public void report() {
		Trace.out(Trace.Level.INFO, "\nCustomer " + id + " ready! ");
		Trace.out(Trace.Level.INFO, "Customer " + id + " arrived: " + arrivalTime);
		Trace.out(Trace.Level.INFO, "Customer " + id + " exited: " + exitTime);
		Trace.out(Trace.Level.INFO, "Customer " + id + " stayed for: " + getResponseTime());
		lastResponseTime = getResponseTime();
		totalResponseTime += lastResponseTime;
		averageThroughput = (double) totalResponseTime / customerAmount;
		System.out.println("Customer throughput average time: " + averageThroughput);
	}

	public String getType() {
		return type;
	}

	public int getId() {
		return super.getId();
	}

	@Override
	public int getTable() {
		return table;
	}

	public static long getTotalResponseTime() {
		return totalResponseTime;
	}
}