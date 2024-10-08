package simu.model;

import eduni.distributions.ContinuousGenerator;
import eduni.distributions.Uniform;
import simu.model.customerTypes.AbstractCustomer;

public class OrderRandomizer {
    private final ContinuousGenerator randomGen;

    // adjustable probability variables
    private double margheritaProbability = 0.1;
    private double meatLoverProbability = 0.5;
    // private double veganProbability = 0.1;

    private double sodaProbability = 0.5;
    private double waterProbability = 0.3;
    // private double beerProbability = 0.2;

    private double smallSizeProbability = 0.25;
    private double mediumSizeProbability = 0.55;
    // private double largeSizeProbability = 0.2;

    public OrderRandomizer(ContinuousGenerator randomGen) {
        this.randomGen = randomGen;
    }

    // setters for changing probabilities
    public void setPizzaProbabilities(double margherita, double meatLover) {
        if (margherita + meatLover <= 0 || margherita + meatLover >= 1) {
            throw new IllegalArgumentException("The sum of pizza probabilities must be greater than 0 and less than 1.");
        }
        this.margheritaProbability = margherita;
        this.meatLoverProbability = meatLover;
        // this.veganProbability = 1 - (margherita + meatLover);
    }

    public void setDrinkProbabilities(double soda, double water) {
        if (soda + water <= 0 || soda + water >= 1) {
            throw new IllegalArgumentException("The sum of drink probabilities must be greater than 0 and less than 1.");
        }
        this.sodaProbability = soda;
        this.waterProbability = water;
        // this.beerProbability = 1 - (soda + water);
    }


    public void setSizeProbabilities(double small, double medium) {
        if (small + medium <= 0 || small + medium >= 1) {
            throw new IllegalArgumentException("The sum of size probabilities must be greater than 0 and less than 1.");
        }
        this.smallSizeProbability = small;
        this.mediumSizeProbability = medium;
        // this.largeSizeProbability = 1 - (small + medium);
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