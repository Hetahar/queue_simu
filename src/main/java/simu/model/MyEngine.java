package simu.model;

import controls.IControllerForModel;
import dao.ACustomerDao;
import dao.OrderDao;
import eduni.distributions.Uniform;
import simu.framework.*;
import eduni.distributions.Normal;
import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;
import simu.model.customerTypes.Customer;
import simu.model.customerTypes.TakeAway;

import java.util.HashMap;
import java.util.List;

public class MyEngine extends Engine {

    private final ArrivalProcess arrivalProcess;
    private final OrderRandomizer orderRandomizer;
    private final ACustomerDao aCustomerDao;
    private final OrderDao orderDao;
    private final Finance finance;
    private final Clock clock = Clock.getInstance();
    private ServicePoint[][] servicePoints;
    private ServicePoint doorService;
    private AbstractCustomer[] tableList;
    private double totalTimeInQueue;
    private double averageThroughput;
    private double utilization;
    private double customerWaitTime;
    private double takeAwayWaitTime;
    private double responseTime;
    private double avgQueueLength;
    private double totalOtherExpenses = 0;


    // constructor with custom specifications
    public MyEngine(IControllerForModel controller, HashMap<String, Double> specs, boolean discountDay) {
        super(controller);
        if (specs.isEmpty()) {
            DefaultSpecs defaultSpecs = new DefaultSpecs();
            specs = defaultSpecs.setDefaultSpecs(specs);
        }
        finance = new Finance(specs, discountDay);
        orderRandomizer = new OrderRandomizer(new RandomGenerator(), specs);
        arrivalProcess = new ArrivalProcess(specs.get("meanAmount"), specs.get("varianceAmount"), eventList, discountDay);
        aCustomerDao = new ACustomerDao();
        orderDao = new OrderDao();
    }

    public MyEngine(IControllerForModel controller, boolean discountDay) {
        this(controller, new DefaultSpecs().setDefaultSpecs(new HashMap<>()), discountDay);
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
            tableServicePoints[0] = new ServicePoint(new Normal(1, 2), eventList, EventType.SEAT); // Asiakas pöytään ovipalvelun jälkeen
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

        doorService = new ServicePoint(new Normal(1, 0.5), eventList, EventType.DOOR); // Tarkastaa, onko vapaita pöytiä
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
        ServicePoint s;
        int tableEventId;
        int chefEventId;
		switch ((EventType)e.getType()){
            // Customer arrivals
            case ARR1:
                Customer customer = new Customer();
                doorService.addToQueue(customer, clock.getTime());
                aCustomerDao.persist(customer);
                controller.visualizeCustomer();
                arrivalProcess.generateNext();
                break;
            case ARR2:
                AbstractCustomer takeAway = new TakeAway();
                servicePoints[1][0].addToQueue(takeAway, clock.getTime());
                aCustomerDao.persist(takeAway);
                arrivalProcess.generateNext();
                controller.visualizeCustomer();
                break;
            case DOOR:
                tableEventId = e.getId();
                c = doorService.pullFromQueue();
                doorService.updateBusyTime(clock.getTime());
                tableList[tableEventId] = c;
                c.setTable(tableEventId);
                servicePoints[tableEventId + 2][0].addToQueue(c, clock.getTime());
                break;
            // Customer sits down
            case SEAT:
                tableEventId = e.getId();
                s = servicePoints[tableEventId][0];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                servicePoints[tableEventId][1].addToQueue(c, clock.getTime());
                break;
            // Waiter takes order from customer
            case ORDER: // Tässä luodaan uusi tilaus
                tableEventId = e.getId();
                s = servicePoints[tableEventId][1];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                servicePoints[tableEventId][2].addToQueue(c, clock.getTime());
                o = orderRandomizer.createOrder(c);
                controller.visualizeOrder();
                c.setOrder(o);
                setToKitchenQueue(o);
                orderDao.persist(o);
                aCustomerDao.update(aCustomerDao.find(c.getId()));
                break;
            // Waiter reads takeaway order
            case READ: // Tässäkin luodaan uusi tilaus
                s = servicePoints[1][0];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                o = orderRandomizer.createOrder(c);
                c.setOrder(o);
                servicePoints[1][1].addToQueue(c, clock.getTime());
                setToKitchenQueue(o);
                orderDao.persist(o);
                aCustomerDao.update(aCustomerDao.find(c.getId()));
                controller.visualizeOrder();
                break;
            // Pizza preparation servicepoints
            case PREP:
                chefEventId = e.getId();
                s = servicePoints[0][chefEventId];
                o = s.pullOrderFromQueue();
                s.updateBusyTime(clock.getTime());
                finance.addOrderExp(o);
                controller.updateFinanceUI();
                servicePoints[0][0].addOrderToQueue(o);
                break;
            case OVEN:
                s = servicePoints[0][0];
                o = s.pullOrderFromQueue();
                s.updateBusyTime(clock.getTime());
                if (o.getCustomer().getType().equals("Customer")) {
                    servicePoints[o.getCustomer().getTable() + 2][2].addOrderToQueue(o);
                } else {
                    servicePoints[1][1].addOrderToQueue(o);
                }
                break;
            // Waiter serves pizza to customer
            case SERVE: // Tässä poistuu order järjestelmästä
                tableEventId = e.getId();
                s = servicePoints[tableEventId][2];
                o = s.pullOrderFromQueue();
                c = s.pullFromQueue();
                controller.deleteOrderImage();
                s.updateBusyTime(clock.getTime());
                servicePoints[tableEventId][3].addToQueue(c, clock.getTime());
                break;
            // Customer eats followed by payment
            case EAT:
                tableEventId = e.getId();
                s = servicePoints[tableEventId][3];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                servicePoints[tableEventId][4].addToQueue(c, clock.getTime());
                break;
            case PAY:
                tableEventId = e.getId();
                s = servicePoints[tableEventId][4];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                o = c.getOrder();
                finance.addOrderRev(o);
                controller.updateFinanceUI();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                tableList[c.getTable()] = null;
                Customer.updateCustomersServed();
                AbstractCustomer.updateBothServed();
                break;
            // Takeaway order packing and readying
            case PACK: // Tässä poistuu order järjestelmästä
                s = servicePoints[1][1];
                o = s.pullOrderFromQueue();
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                servicePoints[1][2].addToQueue(c, clock.getTime());
                controller.deleteOrderImage();
                break;
            case READY:
                s = servicePoints[1][2];
                c = s.pullFromQueue();
                s.updateBusyTime(clock.getTime());
                o = c.getOrder();
                finance.addOrderRev(o);
                controller.updateFinanceUI();
                c.setExitTime(Clock.getInstance().getTime());
                c.report();
                TakeAway.updateTakeAwaysServed();
                AbstractCustomer.updateBothServed();
                break;
        }
        controller.updateUI();
    }

	protected void tryCEvents(){
        for (int i = 0; i < servicePoints[0].length; i++) {
            if (!servicePoints[0][i].isOccupied() && servicePoints[0][i].isInQueue()) {
                servicePoints[0][i].startService(i, -1, clock.getTime());
            }
        }
        for (int i = 0; i < servicePoints[1].length; i++) {
            if (!servicePoints[1][i].isOccupied() && servicePoints[1][i].isInQueue()) {
                servicePoints[1][i].startService(i, -1, clock.getTime());
            }
        }
        for (int i = 2; i < servicePoints.length; i++) {
            for (int j = 0; j < servicePoints[i].length; j++) {
                if (!servicePoints[i][j].isOccupied() && servicePoints[i][j].isInQueue()) {
                    servicePoints[i][j].startService(i, j, clock.getTime());
                }
            }
        }
        for (int i = 0; i < tableList.length; i++) {
            if (tableList[i] == null) {
                if (!doorService.isOccupied() && doorService.isInQueue()) {
                    doorService.startService(i, -1, clock.getTime());
                }
                break;
            }
        }
	}

	public void results() {
        for (AbstractCustomer abstractCustomer: aCustomerDao.findAll()) {
           totalTimeInQueue += abstractCustomer.getTotalTimeInQueue();
            if (abstractCustomer.getType().equals("Customer")) {
                customerWaitTime += abstractCustomer.getTotalTimeInQueue();
            } else if (abstractCustomer.getType().equals("Takeaway")) {
                takeAwayWaitTime += abstractCustomer.getTotalTimeInQueue();
            }
        }
        averageThroughput = AbstractCustomer.getBothServed() / clock.getTime();
        utilization = ServicePoint.getTotalBusyTime() / clock.getTime();
        responseTime = totalTimeInQueue / AbstractCustomer.getBothServed();
        avgQueueLength = totalTimeInQueue / clock.getTime();
        totalOtherExpenses = finance.calculateOtherExpenses(waiterAmount, chefAmount, clock.getTime());
        controller.showEndResults();
        System.out.println("Customer wait time: " + customerWaitTime + " Take away wait time: " + takeAwayWaitTime);
        System.out.println("Throughput: " + averageThroughput + "\n utilization: " + utilization + "\n response time: " + responseTime + "\n avg queue length: " + avgQueueLength);
	}

    public void resetValues() {
        Customer.setCustomersServed(0);
        Customer.setCustomerAmount(0);
        Customer.setTotalThroughputTime(0);
        TakeAway.setTakeAwaysServed(0);
        TakeAway.setTakeAwayAmount(0);
        TakeAway.setTotalThroughputTime(0);
        ServicePoint.setTotalBusyTime(0);
    }

    public double getAverageThroughput() {
        return averageThroughput;
    }

    public double getAvgQueueLength() {
        return avgQueueLength;
    }

    public double getCustomerWaitTime() {
        return customerWaitTime;
    }

    public double getTakeAwayWaitTime() {
        return takeAwayWaitTime;
    }

    public double getResponseTime() {
        return responseTime;
    }

    public double getUtilization() {
        return utilization;
    }

    public double getTotalOtherExpenses() {
        return totalOtherExpenses;
    }
}
