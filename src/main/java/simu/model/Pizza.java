package simu.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class Pizza {
    private PizzaNames name;
    private PizzaSizes size;
    private double price;
    private double expense;

    public Pizza(PizzaNames name, PizzaSizes size) {
        this.name = name;
        this.size = size;
        this.price = Finance.pizzaTypeRev.get(this.name) * Finance.pizzaSizeRev.get(this.size);
        this.expense = Finance.pizzaTypeExp.get(this.name) * Finance.pizzaSizeExp.get(this.size);
    }

    public Pizza() {
    }

    public PizzaNames getName() {
        return name;
    }

    public PizzaSizes getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }

    public double getExpense() {
        return expense;
    }
}
