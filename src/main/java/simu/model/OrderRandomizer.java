package simu.model;

import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;

import java.util.HashMap;

public class OrderRandomizer {
    private final RandomGenerator randomGen;
    private final HashMap<String, Double> specs;

    public OrderRandomizer(RandomGenerator randomGen, HashMap<String, Double> specs) {
        this.randomGen = randomGen;
        this.specs = specs;
    }

    public OrderRandomizer(RandomGenerator randomGen) {
        this.randomGen = randomGen;
        this.specs = new HashMap<>();
        setDefaultSpecs();
    }

    private void setDefaultSpecs() {
        specs.put("margProb", 0.6);
        specs.put("meatProb", 0.3);
        specs.put("vegProb", 0.1);
        specs.put("smallProb", 0.25);
        specs.put("medProb", 0.55);
        specs.put("largeProb", 0.2);
        specs.put("waterProb", 0.3);
        specs.put("sodaProb", 0.5);
        specs.put("beerProb", 0.2);
    }

    public PizzaNames generateRandomPizza() {
        double rand = randomGen.sample();
        double margProb = specs.get("margProb");
        double meatProb = specs.get("meatProb");

        if (rand < margProb) {
            return PizzaNames.MARGHERITA; // probability for margherita
        } else if (rand < (margProb + meatProb)) {
            return PizzaNames.MEATLOVER; // probability for meat lover
        } else {
            return PizzaNames.VEGAN; // probability for vegan
        }
    }

    public DrinkNames generateRandomDrink() {
        double rand = randomGen.sample();
        double sodaProb = specs.get("sodaProb");
        double waterProb = specs.get("waterProb");

        if (rand < sodaProb) {
            return DrinkNames.SODA; // probability for soda
        } else if (rand < (sodaProb + waterProb)) {
            return DrinkNames.WATER; // probability for water
        } else {
            return DrinkNames.BEER; // probability for beer
        }
    }

    public PizzaSizes generateRandomSize() {
        double rand = randomGen.sample();
        double smallProb = specs.get("smallProb");
        double medProb = specs.get("medProb");

        if (rand < smallProb) {
            return PizzaSizes.SMALL; // Probability for small
        } else if (rand < (smallProb + medProb)) {
            return PizzaSizes.MEDIUM; // Probability for medium
        } else {
            return PizzaSizes.LARGE; // Probability for large
        }
    }

    public Order createOrder(AbstractCustomer c) {
        return new Order(generateRandomPizza(), generateRandomSize(), generateRandomDrink(), c);
    }
}