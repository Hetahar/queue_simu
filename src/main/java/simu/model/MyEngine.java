package simu.model;

import controls.IControllerForModel;
import dao.ACustomerDao;
import dao.OrderDao;
import simu.framework.*;
import eduni.distributions.Normal;
import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;
import simu.model.customerTypes.Customer;
import simu.model.customerTypes.TakeAway;

public class MyEngine extends Engine {

    private ArrivalProcess arrivalProcess;
    private OrderRandomizer orderRandomizer;
    private ServicePoint[][] servicePoints;
    private final ACustomerDao aCustomerDao;
    private final OrderDao orderDao;
    private final Finance finance;
    int customerCounter = 0;
    private AbstractCustomer[] tableList;

    public MyEngine(IControllerForModel controller) {
        super(controller);
        arrivalProcess = new ArrivalProcess(new Normal(30, 0.5), eventList);
        orderRandomizer = new OrderRandomizer(new RandomGenerator());
        finance = new Finance();
        aCustomerDao = new ACustomerDao();
        orderDao = new OrderDao();
    }

    // Creates service points for the simulation, created because the amounts of tables, waiters and chefs need to be set before creating the service points
    @Override
    public void setupServicePoints() {
        // gets the amount of tables, waiters and chefs from the super class
        int tables = getTableAmount();
        int waiters = getWaiterAmount();
        int chefs = getChefAmount();
        tableList = new AbstractCustomer[tables];

        servicePoints = new ServicePoint[tables + 2][];
        ServicePoint[] kitchenServicePoints = new ServicePoint[chefs + 1];
        ServicePoint[] takeAwayServicePoints = new ServicePoint[3];
        servicePoints[0] = kitchenServicePoints;
        servicePoints[1] = takeAwayServicePoints;
        for (int i = 0; i < tables; i++) {
            ServicePoint[] tableServicePoints = new ServicePoint[5];
            tableServicePoints[0] = new ServicePoint(new Normal(1, 2), eventList, EventType.SEAT); // Asiakas pöytään saapumisen jälkeen
            tableServicePoints[1] = new ServicePoint(new Normal(4, 0.5), eventList, EventType.ORDER); // Asiakkaan tilaus luetaan pöytiin siirtymisen jälkeen
            tableServicePoints[2] = new PizzaServicePoint(new Normal(1, 2), eventList, EventType.SERVE); // Pizza tarjoillaan
            tableServicePoints[3] = new ServicePoint(new Normal(20, 2), eventList, EventType.EAT); // Asiakas syö tilauksensa
            tableServicePoints[4] = new ServicePoint(new Normal(2, 0.2), eventList, EventType.PAY); // Asiakas maksaa ja poistuu
            servicePoints[i+2] = tableServicePoints;
        }

        takeAwayServicePoints[0] = new ServicePoint(new Normal(1, 2), eventList, EventType.READ); // Noutotilaus luetaan saapumisen jälkeen
        takeAwayServicePoints[1] = new PizzaServicePoint(new Normal(2, 2), eventList, EventType.PACK); // Pizza pakataan noutotilaukseen
        takeAwayServicePoints[2] = new ServicePoint(new Normal(1, 1), eventList, EventType.READY); // Noutotilaus valmis noudettavaksi (poistuu simusta)

        kitchenServicePoints[0] = new PizzaServicePoint(new Normal(3, 2), eventList, EventType.OVEN); // Pizza siirtyy uuniin
        for (int i = 0; i < chefs; i++) {
            kitchenServicePoints[i+1] = new PizzaServicePoint(new Normal(5, 3), eventList, EventType.PREP); // Pizzatilaus siirtyy keittiön käsittelyyn
        }

        for (int i = 0; i < waiters; i++) {
            Waiter waiter = new Waiter();
            Waiter.addToWaiterList(waiter);
        }

        // error handling needed for the amount of tables, waiters and chefs if they are set to 0
    }


	@Override
	protected void presets() {
		setupServicePoints();
        arrivalProcess.generateNext(); // Ensimmäinen saapuminen järjestelmään
	}

    private void setToKitchenQueue(Order o) {
        int shortestQueue = 0;
        int currentQueue;
        int shortest = 0;
        currentQueue = servicePoints[0][1].getQueueSize();
        for (int i = 1; i < servicePoints[0].length; i++) {
            if (servicePoints[0][i].getQueueSize() <= shortestQueue) {
                servicePoints[0][i].addOrderToQueue(o);
                break;
            } else if (servicePoints[0][i].getQueueSize() < currentQueue) {
                currentQueue = servicePoints[0][i].getQueueSize();
                shortest = i;
            }
        }
        if (currentQueue > shortestQueue) {
            servicePoints[0][shortest].addOrderToQueue(o);
        }
    }

	@Override
	protected void executeEvent(Event e){  // B-vaiheen tapahtumat

		AbstractCustomer c;
        Order o;
        int tableEventId;
        int chefEventId;
		switch ((EventType)e.getType()){
            // Customer arrivals
            case ARR1:
                // Adds customer to first free table. If no free tables, customer gets turned around
                    for (int i = 0; i < tableList.length; i++) {
                        if (tableList[i] == null) {
                            AbstractCustomer customer = new Customer(i);
                            tableList[i] = customer;
                            servicePoints[i + 2][0].addToQueue(customer);
                            aCustomerDao.persist(customer);
                            controller.visualizeCustomer();
                            break;
                        }
                    }
                    arrivalProcess.generateNext(); // generates next customer regardless of previous outcome
                    break;
            case ARR2:
                AbstractCustomer takeAway = new TakeAway();
                servicePoints[1][0].addToQueue(takeAway);
                aCustomerDao.persist(takeAway);
                arrivalProcess.generateNext();
                controller.visualizeCustomer();
                break;
            // Customer sits down
            case SEAT:
                tableEventId = e.getId();
                c = servicePoints[tableEventId][0].pullFromQueue();
                servicePoints[tableEventId][1].addToQueue(c);
                break;
            // Waiter takes order from customer
            case ORDER: // Tässä luodaan uusi tilaus
                tableEventId = e.getId();
                c = servicePoints[tableEventId][1].pullFromQueue();
                servicePoints[tableEventId][2].addToQueue(c);
                o = orderRandomizer.createOrder(c);
                controller.visualizeOrder();
                c.setOrder(o);
                setToKitchenQueue(o);
                orderDao.persist(o);
                aCustomerDao.update(aCustomerDao.find(c.getId()));
                break;
            // Waiter reads takeaway order
            case READ: // Tässäkin luodaan uusi tilaus
                c = servicePoints[1][0].pullFromQueue();
                o = orderRandomizer.createOrder(c);
                c.setOrder(o);
                setToKitchenQueue(o);
                controller.visualizeOrder();
                if (servicePoints[0][1].getQueueSize() <= servicePoints[0][2].getQueueSize()) {
                    servicePoints[0][1].addOrderToQueue(o);
                } else {
                    servicePoints[0][2].addOrderToQueue(o);
                }
                orderDao.persist(o);
                aCustomerDao.update(aCustomerDao.find(c.getId()));
                break;
            // Pizza preparation servicepoints
            case PREP:
                chefEventId = e.getId();
                o = servicePoints[0][chefEventId].pullOrderFromQueue();
                finance.addOrderExp(o);
                controller.updateFinanceUI();
                servicePoints[0][0].addOrderToQueue(o);

                break;
            case OVEN:
                o = servicePoints[0][0].pullOrderFromQueue();
                if (o.getCustomer().getType().equals("Customer")) {
                    servicePoints[o.getCustomer().getTable() + 2][2].addOrderToQueue(o);
                } else {
                    servicePoints[1][1].addOrderToQueue(o);
                }
                break;
            // Waiter serves pizza to customer
            case SERVE: // Tässä poistuu order järjestelmästä
                tableEventId = e.getId();
                o = servicePoints[tableEventId][2].pullOrderFromQueue();
                c = o.getCustomer();
                controller.deleteOrderImage();
                servicePoints[tableEventId][3].addToQueue(c);
                break;
            // Customer eats followed by payment
            case EAT:
                tableEventId = e.getId();
                c = servicePoints[tableEventId][3].pullFromQueue();
                servicePoints[tableEventId][4].addToQueue(c);
                break;
            case PAY:
                tableEventId = e.getId();
                c = servicePoints[tableEventId][4].pullFromQueue();
                o = c.getOrder();
                finance.addOrderRev(o);
                controller.updateFinanceUI();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                customerCounter++;
                tableList[c.getTable()] = null;
                break;
            // Takeaway order packing and readying
            case PACK: // Tässä poistuu order järjestelmästä
                o = servicePoints[1][1].pullOrderFromQueue();
                c = o.getCustomer();
                controller.deleteOrderImage();
                servicePoints[1][2].addToQueue(c);
                break;
            case READY:
                c = servicePoints[1][2].pullFromQueue();
                o = c.getOrder();
                finance.addOrderRev(o);
                controller.updateFinanceUI();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                customerCounter++;
                break;
        }
    }

	protected void tryCEvents(){
        for (int i = 0; i < servicePoints[0].length; i++) {
            if (!servicePoints[0][i].isOccupied() && servicePoints[0][i].isInQueue()) {
                servicePoints[0][i].startService(i, -1);
            }
        }
        for (int i = 0; i < servicePoints[1].length; i++) {
            if (!servicePoints[1][i].isOccupied() && servicePoints[1][i].isInQueue()) {
                servicePoints[1][i].startService(i, -1);
            }
        }
        for (int i = 2; i < servicePoints.length; i++) {
            for (int j = 0; j < servicePoints[i].length; j++) {
                if (!servicePoints[i][j].isOccupied() && servicePoints[i][j].isInQueue()) {
                    servicePoints[i][j].startService(i, j);
                }
            }
        }
	}

	protected void results() {
		System.out.println("Simulation ended at " + Clock.getInstance().getTime());
		System.out.println("Results ... are still missing");
        controller.showEndTime(Clock.getInstance().getTime());
        controller.updateFinanceUI();
        controller.showReadyCustomers(customerCounter);
	}

}
