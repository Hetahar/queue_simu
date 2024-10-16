package simu.framework;

import eduni.distributions.*;
import simu.model.EventType;

public class ArrivalProcess {

	private ContinuousGenerator generator;
	private final EventList eventList;
	private double mean;
	private double variance;
	private boolean discountDay;

	public ArrivalProcess(double mean, double variance, EventList el, boolean discountDay) {
		this.mean = mean;
		this.variance = variance;
		this.discountDay = discountDay;
		this.eventList = el;
	}

	public void setMean(int mean) {
		this.mean = mean;
	}

	public void setVariance(double variance) {
		this.variance = variance;
	}

	public boolean isDiscountDay() {
		return discountDay;
	}

	// get adjusted mean for the arrival process based on discount day boolean
    protected double getAdjustedMean() {
		if (discountDay) {
			return mean / 2; // mean is halved during discount day
		} else {
			return mean; // normal mean when it is not discount day
		}
	}

	// The pizzeria is open from 10 AM to 10 PM. Rush hours are from 11 AM to 2 PM and from 6 PM to 8 PM. The clock unit is a minute.
    protected double rushHour() {
		double time = Clock.getInstance().getTime();
		if (time % 720 >= 60 && time % 720 <= 240) {
			return 0.33;
		} else if (time % 720 >= 480 && time % 720 <= 600) {
			return 0.33;
		} else {
			return 1;
		}
	}

	public void generateNext() {
		// mean is adjusted on discount day
		generator = new Normal(getAdjustedMean(), variance); // generator is recreated with adjusted mean

		double choice = Math.random() * 100;
		IEventType type;
		if (choice <= 60 * rushHour()) {
			type = EventType.ARR2; // Takeaway order (takeaway orders occur 3 times less frequently compared to customers during rush hours).
		} else {
			type = EventType.ARR1; // Customer arrives
		} // During rush hour there are 3 times more arrivals.

		// Generate event with adjusted arrival time based on discount or rush hour status
		Event e = new Event(type, Clock.getInstance().getTime() + (generator.sample() * rushHour()), 0);
		eventList.add(e);
	}

	public double getMean() {
		return mean;
	}

	public double getVariance() {
		return variance;
	}
}