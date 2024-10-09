package simu.model;

import eduni.distributions.RandomGenerator;
import eduni.distributions.Uniform;
import eduni.distributions.Uniform;
import simu.model.customerTypes.AbstractCustomer;

import java.util.HashMap;

public class OrderRandomizer {
    private final Uniform randomGen;
    private final HashMap<String, DefaultSpecs.Spec> specs;

    public OrderRandomizer(Uniform randomGen, HashMap<String, DefaultSpecs.Spec> specs) {
        this.randomGen = randomGen;
        this.specs = specs;
    }

    public PizzaNames generateRandomPizza() {
        double rand = randomGen.sample();
        double margProb = specs.get("margProb").getValue();
        double meatProb = specs.get("meatProb").getValue();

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
        double sodaProb = specs.get("sodaProb").getValue();
        double waterProb = specs.get("waterProb").getValue();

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
        double smallProb = specs.get("smallProb").getValue();
        double medProb = specs.get("medProb").getValue();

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