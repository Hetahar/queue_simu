package simu.model;

import eduni.distributions.RandomGenerator;
import eduni.distributions.Uniform;
import simu.model.customerTypes.AbstractCustomer;

import java.util.HashMap;

public class OrderRandomizer {
    private final Uniform randomGen;
    private final HashMap<String, Double> specs;

    public OrderRandomizer(Uniform randomGen, HashMap<String, Double> specs) {
        this.randomGen = randomGen;
        this.specs = specs;
    }

    public PizzaNames generateRandomPizza() {
        double rand = randomGen.sample();
        double margProb = specs.get("margProb");
        double meatProb = specs.get("meatProb");

        if (rand < margProb) { // probability for margherita
            return PizzaNames.MARGHERITA;
        } else if (rand < (margProb + meatProb)) { // probability for meat lover
            return PizzaNames.MEATLOVER;
        } else { // probability for vegan
            return PizzaNames.VEGAN;
        }
    }

    public DrinkNames generateRandomDrink() {
        double rand = randomGen.sample();
        double sodaProb = specs.get("sodaProb");
        System.out.println("sodaProb: " + sodaProb);
        double waterProb = specs.get("waterProb");
        System.out.println("waterProb: " + waterProb);

        if (rand < sodaProb) { // probability for soda
            return DrinkNames.SODA;
        } else if (rand < (sodaProb + waterProb)) { // probability for water
            return DrinkNames.WATER;
        } else { // probability for beer
            return DrinkNames.BEER;
        }
    }

    public PizzaSizes generateRandomSize() {
        double rand = randomGen.sample();
        double smallProb = specs.get("smallProb");
        double medProb = specs.get("medProb");

        if (rand < smallProb) { // Probability for small
            return PizzaSizes.SMALL;
        } else if (rand < (smallProb + medProb)) { // Probability for medium
            return PizzaSizes.MEDIUM;
        } else { // Probability for large
            return PizzaSizes.LARGE;
        }
    }

    public Order createOrder(AbstractCustomer c) {
        return new Order(generateRandomPizza(), generateRandomSize(), generateRandomDrink(), c);
    }
}