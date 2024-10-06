package simu.framework;

import controls.IControllerForModel;
import controls.Controller;
import simu.model.customerTypes.AbstractCustomer;

import static java.lang.Thread.sleep;

public abstract class Engine extends Thread implements IEngine{
	private double simuTime = 0;
	private long delay = 0; //UUSI
	protected int tableAmount = 0;
	protected int waiterAmount = 0;
	protected int chefAmount = 0;
	private boolean running = false;
	private static final int MINUTES_IN_DAY = 720;
	private final Clock clock;
	protected EventList eventList;
	protected IControllerForModel controller; //UUSI

	public Engine(IControllerForModel controller) {

		this.controller = controller;

		clock = Clock.getInstance(); // Otetaan kello muuttujaan yksinkertaistamaan koodia
		
		eventList = new EventList();
		
		// Palvelupisteet luodaan simu.model-pakkauksessa Moottorin aliluokassa
	}

	@Override
	public void setSimuTime(double time) {
		simuTime = convertTime(time);
	}

	// Converts the time from days to minutes
	@Override
	public double convertTime(double time) {
		return time * MINUTES_IN_DAY;
	}

	@Override //UUSI
	public void setDelay(long delay) {
		this.delay = delay;
	}

	@Override //UUSI
	public long getDelay() {
		return delay;
	}

	@Override
	public void setTableAmount(int amount) { this.tableAmount = amount; }

	@Override
	public int getTableAmount() { return tableAmount; }

	@Override
	public void setWaiterAmount(int amount) { this.waiterAmount = amount; }

	@Override
	public int getWaiterAmount() { return waiterAmount; }

	@Override
	public void setChefAmount(int amount) { this.chefAmount = amount; }

	@Override
	public int getChefAmount() { return chefAmount; }

	public void run(){
		presets(); // luodaan mm. ensimmäinen tapahtuma

		//pizza charger presets

		double quarterSimuTime = simuTime / 4;
		double halfSimuTime = simuTime / 2;
		double threeQuarterSimuTime = 3 * simuTime / 4;
		boolean quarterUpdated = false;
		boolean halfUpdated = false;
		boolean threeQuarterUpdated = false;

		while (simulating()) {
			running = true;
			while (simulating() && running) {
				delay();

				Trace.out(Trace.Level.INFO, "\nA-phase: current time " + currentTime());
				clock.setTime(currentTime());

				Trace.out(Trace.Level.INFO, "\nB-phase:");
				executeBEvents();

				Trace.out(Trace.Level.INFO, "\nC-phase:");
				tryCEvents();

				//pizza charger update
				if (!quarterUpdated && clock.getTime() >= quarterSimuTime) {
					controller.updatePizzaCharger(1);
					quarterUpdated = true;
				}

				if (!halfUpdated && clock.getTime() >= halfSimuTime) {
					controller.updatePizzaCharger(2);
					halfUpdated = true;
				}

				if (!threeQuarterUpdated && clock.getTime() >= threeQuarterSimuTime) {
					controller.updatePizzaCharger(3);
					threeQuarterUpdated = true;
				}
				if (eventList != null) {
					Trace.out(Trace.Level.INFO, "\nA-phase: current time " + currentTime());
					clock.setTime(currentTime());

					Trace.out(Trace.Level.INFO, "\nB-phase:");
					executeBEvents();

					Trace.out(Trace.Level.INFO, "\nC-phase:");
					tryCEvents();
				}
			}
			if (running) {
				results();
			}
		}

		results();
		controller.updatePizzaCharger(4);
	}
	
	private void executeBEvents(){
		while (eventList.getNextTime() == clock.getTime()){
			executeEvent(eventList.remove());
		}
	}

	private double currentTime(){
		return eventList.getNextTime();
	}
	
	private boolean simulating(){
		Trace.out(Trace.Level.INFO, "Kello on: " + clock.getTime());
		return clock.getTime() < simuTime;
	}

	private void delay() { // UUSI
		Trace.out(Trace.Level.INFO, "Viive " + delay);
		try {
			sleep(delay);
		} catch (InterruptedException e) {
			System.out.println("Sleep interrupted");
		}
	}

	public void resetEngine() {
		running = false;
		clock.setTime(0);
		AbstractCustomer.setI(1);
		eventList = null;
	};

	protected abstract void executeEvent(Event t);
	// Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void tryCEvents();
	// Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void presets();
	// Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void results();
	// Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void setupServicePoints();


}