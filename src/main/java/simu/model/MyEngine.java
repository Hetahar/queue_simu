package simu.model;

import controls.IControllerForModel;
import simu.framework.*;
import eduni.distributions.Normal;
import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;
import simu.model.customerTypes.Customer;
import simu.model.customerTypes.TakeAway;

public class MyEngine extends Engine {

    private final ArrivalProcess arrivalProcess;
    private final OrderRandomizer orderRandomizer;

    private final ServicePoint[] servicePoints;

    // Lopulliseen versioon tähän parametrinä pöytien määrä. Pöytien määrä määrittää, kuinka monta joitan tiettyjä service pointteja on.
    public MyEngine(IControllerForModel controller) {
        super(controller);


        servicePoints = new ServicePoint[10]; //käsittelee asiakas ja order olioita

        servicePoints[0] = new ServicePoint(new Normal(1, 2), eventList, EventType.SEAT); // Asiakas pöytään saapumisen jälkeen
        servicePoints[1] = new ServicePoint(new Normal(1, 2), eventList, EventType.READ); // Noutotilaus luetaan saapumisen jälkeen
        servicePoints[2] = new ServicePoint(new Normal(4, 0.5), eventList, EventType.ORDER); // Asiakkaan tilaus luetaan pöytiin siirtymisen jälkeen
        servicePoints[3] = new PizzaServicePoint(new Normal(5, 3), eventList, EventType.PREP); // Pizzatilaus siirtyy keittiön käsittelyyn
        servicePoints[4] = new PizzaServicePoint(new Normal(3, 2), eventList, EventType.OVEN); // Pizza siirtyy uuniin
        servicePoints[5] = new PizzaServicePoint(new Normal(1, 2), eventList, EventType.SERVE); // Pizza tarjoillaan
        servicePoints[6] = new PizzaServicePoint(new Normal(2, 2), eventList, EventType.PACK); // Pizza pakataan noutotilaukseen
        servicePoints[7] = new ServicePoint(new Normal(20, 2), eventList, EventType.EAT); // Asiakas syö tilauksensa
        servicePoints[8] = new ServicePoint(new Normal(1, 1), eventList, EventType.READY); // Noutotilaus valmis noudettavaksi (poistuu simusta)
        servicePoints[9] = new ServicePoint(new Normal(2, 0.2), eventList, EventType.PAY); // Asiakas maksaa ja poistuu

        arrivalProcess = new ArrivalProcess(new Normal(30, 0.5), eventList);
        orderRandomizer = new OrderRandomizer(new RandomGenerator());
    }


	@Override
	protected void presets() {
		arrivalProcess.generateNext(); // Ensimmäinen saapuminen järjestelmään
	}

	@Override
	protected void executeEvent(Event e){  // B-vaiheen tapahtumat

		AbstractCustomer c;
        Order o;
		switch ((EventType)e.getType()){
            // Customer arrivals
            case ARR1:
                servicePoints[0].addToQueue(new Customer());
                arrivalProcess.generateNext();
                controller.visualizeCustomer();
                break;
            case ARR2:
                servicePoints[1].addToQueue(new TakeAway());
                arrivalProcess.generateNext();
                controller.visualizeCustomer();
                break;
            // Customer sits down
            case SEAT:
                c = servicePoints[0].pullFromQueue();
                servicePoints[2].addToQueue(c);
                break;
            // Waiter takes order from customer
            case ORDER:
                c = servicePoints[2].pullFromQueue();
                o = orderRandomizer.createOrder(c);
                servicePoints[3].addOrderToQueue(o);
                break;
            // Waiter reads takeaway order
            case READ:
                c = servicePoints[1].pullFromQueue();
                o = orderRandomizer.createOrder(c);
                servicePoints[3].addOrderToQueue(o);
                break;
            // Pizza preparation servicepoints
            case PREP:
                o = servicePoints[3].pullOrderFromQueue();
                servicePoints[4].addOrderToQueue(o);
                break;
            case OVEN:
                o = servicePoints[4].pullOrderFromQueue();
                if (o.getCustomer().getType().equals("Customer")) {
                    servicePoints[5].addOrderToQueue(o);
                } else {
                    servicePoints[6].addOrderToQueue(o);
                }
                break;
            // Waiter serves pizza to customer
            case SERVE:
                o = servicePoints[5].pullOrderFromQueue();
                c = o.getCustomer();
                servicePoints[7].addToQueue(c);
                break;
            // Customer eats followed by payment
            case EAT:
                c = servicePoints[7].pullFromQueue();
                servicePoints[9].addToQueue(c);
                break;
            case PAY:
                c = servicePoints[9].pullFromQueue();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                break;
            // Takeaway order packing and readying
            case PACK:
                o = servicePoints[6].pullOrderFromQueue();
                c = o.getCustomer();
                servicePoints[8].addToQueue(c);
                break;
            case READY:
                c = servicePoints[8].pullFromQueue();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                break;
        }
    }

	protected void tryCEvents(){
		for (ServicePoint s: servicePoints){
			if (!s.isOccupied() && s.isInQueue()){
				s.startService();
			}
		}
	}

	protected void results() {
		System.out.println("Simulation ended at " + Clock.getInstance().getTime());
		System.out.println("Results ... are still missing");
        controller.showEndTime(Clock.getInstance().getTime());
	}
}
