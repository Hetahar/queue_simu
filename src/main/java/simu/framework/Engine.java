package simu.framework;

import controls.IControllerForModel;

public abstract class Engine implements IEngine{
	private double simuTime = 0;
	private long delay = 0; //UUSI
	
	private Clock clock;
	
	protected EventList eventList;
	protected IControllerForModel controller; //UUSI

	public Engine(IControllerForModel controller) {

		this.controller = controller;

		clock = Clock.getInstance(); // Otetaan kello muuttujaan yksinkertaistamaan koodia
		
		eventList = new EventList();
		
		// Palvelupisteet luodaan simu.model-pakkauksessa Moottorin aliluokassa 
		
		
	}

	public void setSimuTime(double time) {
		simuTime = time;
	}

	@Override //UUSI
	public void setDelay(long delay) {
		this.delay = delay;
	}

	@Override //UUSI
	public long getDelay() {
		return delay;
	}

	public void run(){
		presets(); // luodaan mm. ensimmäinen tapahtuma
		while (simulating()){
			delay();

			Trace.out(Trace.Level.INFO, "\nA-phase: current time " + currentTime());
			clock.setTime(currentTime());
			
			Trace.out(Trace.Level.INFO, "\nB-phase:" );
			executeBEvents();
			
			Trace.out(Trace.Level.INFO, "\nC-phase:" );
			tryCEvents();
		}
		results();
		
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
		return clock.getTime() < simuTime;
	}

	protected abstract void executeEvent(Event t);  // Määritellään simu.model-pakkauksessa Moottorin aliluokassa
	protected abstract void tryCEvents();	// Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void presets(); // Määritellään simu.model-pakkauksessa Moottorin aliluokassa

	protected abstract void results(); // Määritellään simu.model-pakkauksessa Moottorin aliluokassa
}