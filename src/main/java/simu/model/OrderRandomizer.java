package simu.model;

import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;

public class OrderRandomizer {
    private final RandomGenerator randomGen;

    // Adjustable probability variables
    private double margheritaProbability = 0.6;
    private double meatLoverProbability = 0.3;
    private double veganProbability = 0.1;

    private double sodaProbability = 0.5;
    private double waterProbability = 0.3;
    private double beerProbability = 0.2;

    private double smallSizeProbability = 0.25;
    private double mediumSizeProbability = 0.55;
    private double largeSizeProbability = 0.2;

    public OrderRandomizer(RandomGenerator randomGen) {
        this.randomGen = randomGen;
    }

    // Setters for changing probabilities
    public void setPizzaProbabilities(double margherita, double meatLover, double vegan) {
        this.margheritaProbability = margherita;
        this.meatLoverProbability = meatLover;
        this.veganProbability = vegan;
    }

    public void setDrinkProbabilities(double soda, double water, double beer) {
        this.sodaProbability = soda;
        this.waterProbability = water;
        this.beerProbability = beer;
    }

    public void setSizeProbabilities(double small, double medium, double large) {
        this.smallSizeProbability = small;
        this.mediumSizeProbability = medium;
        this.largeSizeProbability = large;
    }

    public PizzaNames generateRandomPizza() {
        double rand = randomGen.sample();

        if (rand < margheritaProbability) {
            return PizzaNames.MARGHERITA;
        } else if (rand < margheritaProbability + meatLoverProbability) {
            return PizzaNames.MEATLOVER;
        } else {
            return PizzaNames.VEGAN;
        }
    }

    public DrinkNames generateRandomDrink() {
        double rand = randomGen.sample();

        if (rand < sodaProbability) {
            return DrinkNames.SODA;
        } else if (rand < sodaProbability + waterProbability) {
            return DrinkNames.WATER;
        } else {
            return DrinkNames.BEER;
        }
    }

    public PizzaSizes generateRandomSize() {
        double rand = randomGen.sample();

        if (rand < smallSizeProbability) {
            return PizzaSizes.SMALL;
        } else if (rand < smallSizeProbability + mediumSizeProbability) {
            return PizzaSizes.MEDIUM;
        } else {
            return PizzaSizes.LARGE;
        }
    }

    public Order createOrder(AbstractCustomer c) {
        return new Order(generateRandomPizza(), generateRandomSize(), generateRandomDrink(), c);
    }
}
