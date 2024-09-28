package simu.model.customerTypes;

import simu.framework.*;
import simu.model.customerTypes.AbstractCustomer;

public class Customer extends AbstractCustomer {
	private static int customerAmount = 0;
	private final String type;
	private final int table;

	public Customer(int table){
		super();
		this.table = table;
		type = "Customer";
		customerAmount++;
		arrivalTime = Clock.getInstance().getTime();
		Trace.out(Trace.Level.INFO, "New customer " + id + " arrived at " + arrivalTime);
	}
    @Override
	public double getExitTime() {
		return exitTime;
	}
    @Override
	public void setExitTime(double exitTime) {
		this.exitTime = exitTime;
	}
    @Override
	public double getArrivalTime() {
		return arrivalTime;
	}
    @Override
	public void setArrivalTime(double arrivalTime) {
		this.arrivalTime = arrivalTime;
	}

	@Override
	public void report(){
		Trace.out(Trace.Level.INFO, "\nCustomer " + id + " ready! ");
		Trace.out(Trace.Level.INFO, "Customer "+ id + " arrived: " + arrivalTime);
		Trace.out(Trace.Level.INFO,"Customer "+ id + " exited: " + exitTime);
		Trace.out(Trace.Level.INFO,"Customer "+ id + " stayed for: " + (exitTime-arrivalTime));
		sum += (long)(exitTime-arrivalTime);
		double average = (double)sum/customerAmount;
		System.out.println("The average throughput time of customers so far "+ average);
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

}
