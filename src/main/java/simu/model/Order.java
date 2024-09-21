package simu.model;

import simu.model.customerTypes.AbstractCustomer;

public class Order extends Pizza{
    private static int counter = 0;
    private final DrinkNames drinkType;
    private final int id;
    private final AbstractCustomer aC;

    public Order (PizzaNames pizzaType, PizzaSizes pizzaSize, DrinkNames drinkType, AbstractCustomer c) {
        super(pizzaType, pizzaSize);
        this.drinkType = drinkType;
        counter++;
        id = counter;
        this.aC = c;
    }

    public DrinkNames getDrink() {
        return drinkType;
    }

    public int getId() {
        return id;
    }

    public AbstractCustomer getCustomer() {
        return aC;
    }

    public Pizza getPizza() {
        return super.getPizza();
    }
}
