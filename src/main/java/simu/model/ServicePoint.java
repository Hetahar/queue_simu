package simu.model;

import simu.framework.*;
import java.util.ArrayList;
import java.util.LinkedList;
import eduni.distributions.ContinuousGenerator;
import simu.model.customerTypes.AbstractCustomer;

// TODO:
// Implement service point-specific functionalities, calculations (+ necessary variables), and reporting.
public class ServicePoint {
	/* Lopullisessa versiossa voi olla useampia samoja servicepointteja (koska monta pöytää)
	* Aina, kun servicepointin (joka vaatii tarjoilijan) käyttö aloitetaan, niin siihen liitetään tarjoilija.
	* Tarjoilijalistasta tarkastetaan, että onko vapaita tarjoilijoita sen lisäksi/sen sijaan, että tarkistetaan että onko servicepoint vapaa.
	* */
	private final LinkedList<AbstractCustomer> queue = new LinkedList<>(); // Tietorakennetoteutus
	private final LinkedList<AbstractCustomer> eaters = new LinkedList<>(); // Syöville asiakkaille
	private final ContinuousGenerator generator;
	private final EventList eventList;
	private final EventType typeToBeScheduled;
	private static final ArrayList<Waiter> waiterList = Waiter.getWaiterList();
	private Waiter waiter;
	protected boolean occupied = false;
	private static int i = 0;
	private final int id;
	private static double totalBusyTime = 0;
	private double busyTime = 0;
	protected double serviceStartTime;

	//JonoStartegia strategia; //optio: asiakkaiden järjestys


	public ServicePoint(ContinuousGenerator generator, EventList eventList, EventType type) {
		this.eventList = eventList;
		this.generator = generator;
		this.typeToBeScheduled = type;
		id = i++;
	}

	public void addToQueue(AbstractCustomer c, double start){   // Jonon 1. asiakas aina palvelussa
		queue.add(c);
		c.enterQueue(start);
	}

	public AbstractCustomer pullFromQueue(){  // Poistetaan palvelussa ollut
		occupied = false;
		releaseWaiter();
		return queue.poll();
	}

	public int getId() {
		return id;
	}

	public void startService(int i, double exit) { //Aloitetaan uusi palvelu, asiakas on jonossa palvelun aikana
		serviceStartTime = exit;
		assert queue.peek() != null;
		queue.peek().exitQueue(exit);
		Trace.out(Trace.Level.INFO, "Starting service for customer " + queue.peek().getId());
		assignWaiter();
		occupied = true;
		double serviceTime = generator.sample();
		eventList.add(new Event(typeToBeScheduled,Clock.getInstance().getTime()+serviceTime, i));
	}

	public void startEating(AbstractCustomer c) {
		eaters.add(c);
		double serviceTime = generator.sample();
		eventList.add(new Event(typeToBeScheduled,Clock.getInstance().getTime()+serviceTime, -1));
	}

	public AbstractCustomer finishEating() {
		return eaters.poll();
	}

    // check if the service point is occupied
	public boolean isOccupied(){
        return !isWaiterAvailable() || occupied;
    }

	// check if there are customers in the queue
	public boolean isInQueue() {
		return !queue.isEmpty();
	}

	public int getQueueSize() {
		return queue.size();
	}

	public boolean isWaiterAvailable() {
        return Waiter.getAvailableWaiter(waiterList) != null;
    }

	protected void assignWaiter() { //aseta waiter servicepointin käyttöön
			waiter = Waiter.getAvailableWaiter(waiterList);
			if (waiter != null) {
				waiter.setOccupied(true);
				System.out.println("Assigned waiter " + waiter.getId());
			}
	}

	protected void releaseWaiter() { //vapauta tarjoilija
		if (waiter != null) {
			System.out.println("Released waiter: " + waiter.getId());
			waiter.setOccupied(false);
			waiter = null;
		}
	}

	// report the exit of a customer from the system
	public void report() {
		Trace.out(Trace.Level.INFO, "Customer " + queue.peek().getId() + " exits system."); // Tehtävä ennen asiakkaan pollaamista(?)
	}

	public void addOrderToQueue(Order p) {
	}

	public Order pullOrderFromQueue() {
		return null;
	}

	public void addGroupToQueue(AbstractCustomer[] group, double start){}

	public AbstractCustomer[] pullGroupFromQueue(){
		return null;
	}

	public AbstractCustomer getCustomerFromQueue() {
		return queue.peek();
	}

	public double getBusyTime() {
		return busyTime;
	}

	public void updateBusyTime(double serviceStopTime) {
		busyTime += serviceStopTime - serviceStartTime;
		totalBusyTime += busyTime;
	}

	public static double getTotalBusyTime() {
		return totalBusyTime;
	}

	public static void setTotalBusyTime(double totalBusyTime) {
		ServicePoint.totalBusyTime = totalBusyTime;
	}
}
