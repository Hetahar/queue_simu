package simu.model;

import simu.framework.*;
import java.util.ArrayList;
import java.util.LinkedList;
import eduni.distributions.ContinuousGenerator;
import simu.model.customerTypes.AbstractCustomer;

// TODO:
// Implement service point-specific functionalities, calculations (+ necessary variables), and reporting.
public class ServicePoint {
	// In the final version, there can be multiple service points of the same type (like multiple tables).
	// Whenever a service point (requiring a waiter) starts being used, a waiter is assigned to it.
	// The waiter list is checked for available waiters in addition to checking if the service point is free.

	private final LinkedList<AbstractCustomer> queue = new LinkedList<>(); // Queue data structure implementation
	private final LinkedList<Pizza> pizzaqueue = new LinkedList<>();
	private final ContinuousGenerator generator;
	private final EventList eventList;
	private final EventType typeToBeScheduled;
	private static final ArrayList<Waiter> waiterList = Waiter.getWaiterList();
	private Waiter waiter;
	private boolean occupied = false;

	// variables to track performance metrics
	private int arrivalCount = 0; // A, arrived clients count
	private int completedCount = 0; // C, clients serviced count
	private double busyTime = 0.0; // B, active time in service point
	private double totalTime = 0.0; // T, total simulation time
	private double cumulativeResponseTime = 0.0; // W, cumulative response times of all clients
	private double lastResponseTime = 0.0; // R𝑖, response time for the latest customer

	public ServicePoint(ContinuousGenerator generator, EventList eventList, EventType type) {
		this.eventList = eventList;
		this.generator = generator;
		this.typeToBeScheduled = type;
	}

	// add a customer to the queue
	public void addToQueue(AbstractCustomer c) {
		queue.add(c);
		arrivalCount++; // Increment arrival count when a customer arrives
	}

	// remove the customer who was being served
	public AbstractCustomer pullFromQueue() {
		occupied = false;
		return queue.poll();
	}

	// start a new service; the customer is in the queue during service
	public void startService() {
		assert queue.peek() != null;
		Trace.out(Trace.Level.INFO, "Starting service for customer " + queue.peek().getId());

		occupied = true;
		double serviceTime = generator.sample();
		busyTime += serviceTime; // add service time to busy time
		eventList.add(new Event(typeToBeScheduled, Clock.getInstance().getTime() + serviceTime));
	}

	// check if the service point is occupied
	public boolean isOccupied() {
		return occupied;
	}

	// check if there are customers in the queue
	public boolean isInQueue() {
		return !queue.isEmpty();
	}

	// assign a waiter to the service point
	private boolean assignWaiter() {
		waiter = Waiter.getAvailableWaiter(waiterList);
		if (waiter != null) {
			waiter.setOccupied(true);
			return true; // waiter found and assigned
		}
		return false; // no available waiter
	}

	// release the waiter when done
	public void releaseWaiter() {
		if (waiter != null) {
			waiter.setOccupied(false);
			waiter = null;
		}
	}

	// report the exit of a customer from the system
	public void report() {
		Trace.out(Trace.Level.INFO, "Customer " + queue.peek().getId() + " exits system."); // Should be done before polling the customer
	}

	// track service completion and response time for metrics calculation
	public void trackCompletion(double serviceTime, double responseTime) {
		completedCount++;
		busyTime += serviceTime;
		cumulativeResponseTime += responseTime;
		lastResponseTime = responseTime;
	}

	// update total simulation time
	public void updateTime(double time) {
		totalTime = time;
	}

	public int getArrivalCount() {
		return arrivalCount;
	}

	public int getCompletedCount() {
		return completedCount;
	}

	public double getBusyTime() {
		return busyTime;
	}

	public double getTotalTime() {
		return totalTime;
	}

	public double getCumulativeResponseTime() {
		return cumulativeResponseTime;
	}

	public double getLastResponseTime() {
		return lastResponseTime;
	}

	// additional methods for handling pizza orders if needed
	public void addOrderToQueue(Order p) {
		pizzaqueue.add(p);
	}

	public Order pullOrderFromQueue() {
		return null;
	}
}
