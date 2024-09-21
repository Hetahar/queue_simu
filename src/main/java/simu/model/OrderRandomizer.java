package simu.model;

import eduni.distributions.RandomGenerator;
import simu.model.customerTypes.AbstractCustomer;

public class OrderRandomizer {
    private final RandomGenerator randomGen;
    public OrderRandomizer(RandomGenerator randomGen) {
        this.randomGen = randomGen;
    }

    public PizzaNames generateRandomPizza() {
        double rand = randomGen.sample();

        if (rand < 0.6) {
            return PizzaNames.MARGHERITA; // 60%
        } else if (rand < 0.9) {
            return PizzaNames.MEATLOVER; // 30%
        } else {
            return PizzaNames.VEGAN; // 10%
        }
    }

    public DrinkNames generateRandomDrink() {
        double rand = randomGen.sample();

        if (rand < 0.5) {
            return DrinkNames.SODA; // 50%
        } else if (rand < 0.8) {
            return DrinkNames.WATER; // 30%
        } else {
            return DrinkNames.BEER; // 20%
        }
    }

    public PizzaSizes generateRandomSize() {
        double rand = randomGen.sample();

        if (rand < 0.25) {
            return PizzaSizes.SMALL; // 25%
        } else if (rand < 0.80) {
            return PizzaSizes.MEDIUM; // 55%
        } else {
            return PizzaSizes.LARGE; // 20%
        }
    }

    public Order createOrder(AbstractCustomer c) {
        return new Order(generateRandomPizza(), generateRandomSize(), generateRandomDrink(), c);
    }
}