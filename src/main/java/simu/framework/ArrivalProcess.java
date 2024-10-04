package simu.framework;
import eduni.distributions.*;
import simu.model.EventType;

public class ArrivalProcess {
	
	private final ContinuousGenerator generator;
	private final EventList eventList;

    public ArrivalProcess(ContinuousGenerator g, EventList el){
		this.generator = g;
		this.eventList = el;
	}

	// The pizzeria is open from 10 AM to 10 PM. Rush hours are from 11 AM to 2 PM and from 6 PM to 8 PM. The clock unit is a minute.
	private double rushHour() {
		double time = Clock.getInstance().getTime();
        double rushHour;
        if (time % 720 >= 60 && time % 720 <= 240) {
			rushHour = 0.33;
		} else if (time % 720 >= 480 && time % 720 <= 600) {
			rushHour = 0.33;
		} else {
			rushHour = 1;
		}
		return rushHour;
	}

	public void generateNext(){
		double choice = Math.random() * 100;
        IEventType type;
        if (choice <= 60 * rushHour()) {
			type = EventType.ARR2; // Takeaway order (takeaway orders occur 3 times less frequently compared to customers during rush hours).
		} else {
			type = EventType.ARR1; // Customer arrives
		} // During rush hour there are 3 times more arrivals.
		Event e = new Event(type, Clock.getInstance().getTime() + (generator.sample() * rushHour()), 0);
		eventList.add(e);
	}
}
