package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.*;

import java.util.ArrayList;
import java.util.LinkedList;

public class PizzaServicePoint extends ServicePoint{

    private final LinkedList<Order> queue = new LinkedList<>();
    private final ContinuousGenerator generator;
    private final EventList eventList;
    private final EventType typeToBeScheduled;
    private static final boolean[] ovenList = new boolean[3];

    public PizzaServicePoint(ContinuousGenerator generator, EventList eventList, EventType type) {
        super(generator, eventList, type);
        this.generator = generator;
        this.eventList = eventList;
        this.typeToBeScheduled = type;
    }

    @Override
    public void addOrderToQueue(Order p){
        queue.add(p);
    }

    @Override
    public Order pullOrderFromQueue(){  // Poistetaan pizza
        occupied = false;
        return queue.poll();
    }

    @Override
    public void startService(int i, double exit){ //Aloitetaan uusi palvelu, asiakas on jonossa palvelun aikana
        serviceStartTime = exit;
        assert queue.peek() != null;
        occupied = true;
        double servicetime = generator.sample();
        eventList.add(new Event(typeToBeScheduled,Clock.getInstance().getTime()+servicetime, i));
    }

    @Override
    public boolean isOccupied(){
        return occupied;
    }

    @Override
    public boolean isInQueue(){
        return !queue.isEmpty();
    }

    public static boolean[] getOvenList() {
        return ovenList;
    }

    public static void putPizzaInOven() { // True if slot is reserved, false if available
        for (int i = 0; i < ovenList.length; i++) {
            if (!ovenList[i]) {
                ovenList[i] = true;
                break;
            }
        }
    }

    public static void removePizzaFromOven() { // True if slot is reserved, false if available
        for (int i = 0; i < ovenList.length; i++) {
            if (ovenList[i]) {
                ovenList[i] = false;
                break;
            }
        }
    }

}
