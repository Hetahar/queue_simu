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
        System.out.println("OrderRandomizer created with custom specs");
    }

    public OrderRandomizer(RandomGenerator randomGen) {
        this.randomGen = randomGen;
        this.specs = new HashMap<>();
        setDefaultSpecs();
        System.out.println("OrderRandomizer created with default specs");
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
        double waterProb = specs.get("waterProb");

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