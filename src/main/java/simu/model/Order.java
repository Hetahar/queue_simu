package simu.model;

import simu.model.customerTypes.AbstractCustomer;

public class Order extends Pizza{
    private static int counter = 0;
    private final DrinkNames drinkType;
    private final int id;
    private final AbstractCustomer aC;
    private Pizza pizza;

    public Order (PizzaNames pizzaType, PizzaSizes pizzaSize, DrinkNames drinkType, AbstractCustomer c) {
        super(pizzaType, pizzaSize);
        this.drinkType = drinkType;
        this.pizza = new Pizza(pizzaType, pizzaSize);
        counter++;
        id = counter;
        this.aC = c;
        printOrder();
    }

    public void printOrder() {
        System.out.println("Order ID: " + id);
        System.out.println("Pizza: " + pizza.getName() + " " + pizza.getSize());
        System.out.println("Drink: " + drinkType);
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
