package simu.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import simu.model.customerTypes.AbstractCustomer;

@Entity
public class Order {
    private static int counter = 0;
    private DrinkNames drinkType;
    private int id;
    @Id
    @OneToOne
    private AbstractCustomer aC;

    private Pizza pizza;

    public Order (PizzaNames pizzaType, PizzaSizes pizzaSize, DrinkNames drinkType, AbstractCustomer c) {
        this.drinkType = drinkType;
        this.pizza = new Pizza(pizzaType, pizzaSize);
        counter++;
        id = counter;
        this.aC = c;
    }

    public Order() {
        super();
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
        return pizza;
    }
}
