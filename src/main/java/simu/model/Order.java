package simu.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import simu.model.customerTypes.AbstractCustomer;

@Entity
public class Order {
    private static int counter = 0;
    private DrinkNames drinkType;
    private double drinkPrice;
    private double drinkExpense;
    private double orderRevenue;
    private double orderExpense;
    private int id;
    @Id
    @OneToOne
    private AbstractCustomer aC;
    private Pizza pizza;


    public Order (PizzaNames pizzaType, PizzaSizes pizzaSize, DrinkNames drinkType, AbstractCustomer c) {
        this.drinkType = drinkType;
        this.drinkPrice = Finance.drinkTypeRev.get(this.drinkType);
        this.drinkExpense = Finance.drinkTypeExp.get(this.drinkType);
        this.pizza = new Pizza(pizzaType, pizzaSize);
        counter++;
        id = counter;
        this.aC = c;
        this.orderRevenue = pizza.getPrice() + drinkPrice;
        this.orderExpense = pizza.getExpense() + drinkExpense;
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

    public double getDrinkExpense() {
        return drinkExpense;
    }

    public double getDrinkPrice() {
        return drinkPrice;
    }

    public double getOrderRevenue() {
        return orderRevenue;
    }

    public double getOrderExpense() {
        return orderExpense;
    }
}
