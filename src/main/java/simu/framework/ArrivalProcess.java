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

	// Pizzeria on auki aamu kymmenestä ilta kymmeneen. Ruuhka-ajat on klo 11-14 ja 18-20. Kellon yksikkö on minuutti.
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
        if (choice <= 60*rushHour()) {
			type = EventType.ARR2; // noutotilaus (noutotilauksia tulee 3 kertaa vähemmän suhteessa asiakkaisiin ruuhka-aikoina).
		} else {
			type = EventType.ARR1; // Asiakas saapuu
		} // ruuhka-aikoina saapumisia luodaan 3 kertaa enemmän.
		Event e = new Event(type, Clock.getInstance().getTime()+(generator.sample()*rushHour()), 0);
		eventList.add(e);
	}

}
