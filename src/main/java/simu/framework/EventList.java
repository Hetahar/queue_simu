package simu.framework;

import java.util.PriorityQueue;

public class EventList {
	private final PriorityQueue<Event> list = new PriorityQueue<Event>();
	
	public EventList(){
	 
	}
	
	public Event remove(){
		Trace.out(Trace.Level.INFO,"Removing from event list " + list.peek().getType() + " " + list.peek().getTime() );
		return list.remove();
	}
	
	public void add(Event e){
		Trace.out(Trace.Level.INFO,"Adding new event to list " + e.getType() + " " + e.getTime());
		list.add(e);
	}
	
	public double getNextTime(){
		return list.peek().getTime();
	}

	public Event getNextEvent() {
		return list.peek();
	}

	public boolean isEmpty() {
		return list.isEmpty();
	}
}
