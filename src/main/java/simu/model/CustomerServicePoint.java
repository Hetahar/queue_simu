package simu.model;

import eduni.distributions.ContinuousGenerator;
import simu.framework.Clock;
import simu.framework.Event;
import simu.framework.EventList;
import simu.framework.Trace;
import simu.model.customerTypes.AbstractCustomer;

import java.util.ArrayList;
import java.util.LinkedList;

public class CustomerServicePoint extends ServicePoint{

    private final LinkedList<AbstractCustomer[]> queue = new LinkedList<>();
    private final ContinuousGenerator generator;
    private final EventList eventList;
    private final EventType typeToBeScheduled;

    public CustomerServicePoint(ContinuousGenerator generator, EventList eventList, EventType type) {
        super(generator, eventList, type);
        this.generator = generator;
        this.eventList = eventList;
        this.typeToBeScheduled = type;
    }

    @Override
    public void addGroupToQueue(AbstractCustomer[] group, double start){   // Jonon 1. asiakas aina palvelussa
        queue.add(group);
        for (AbstractCustomer c : group) {
            c.enterQueue(start);
        }
    }

    @Override
    public AbstractCustomer[] pullGroupFromQueue(){  // Poistetaan palvelussa ollut
        occupied = false;
        releaseWaiter();
        return queue.poll();
    }

    @Override
    public void startService(int i, double exit) { //Aloitetaan uusi palvelu, asiakas on jonossa palvelun aikana
        serviceStartTime = exit;
        assert queue.peek() != null;
        AbstractCustomer[] group = queue.peek();
        for (AbstractCustomer c : group) {
            c.exitQueue(exit);
            Trace.out(Trace.Level.INFO, "Starting service for customer " + c.getId());
        }
        assignWaiter();
        occupied = true;
        double serviceTime = generator.sample();
        eventList.add(new Event(typeToBeScheduled,Clock.getInstance().getTime()+serviceTime, i));
    }

    @Override
    public boolean isInQueue() {
        return !queue.isEmpty();
    }
}
