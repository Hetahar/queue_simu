package simu.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Generated;
import org.hibernate.id.factory.spi.GenerationTypeStrategy;

@Entity
@Table(name = "pizzas")
public class Pizza {
    @Id
    private int id;
    @Enumerated(EnumType.STRING)
    private PizzaNames name;
    private PizzaSizes size;
    private double price;
    private double expense;

    public Pizza(PizzaNames name, PizzaSizes size, int i) {
        this.name = name;
        this.size = size;
        this.price = Finance.pizzaTypeRev.get(this.name) * Finance.pizzaSizeRev.get(this.size);
        this.expense = Finance.pizzaTypeExp.get(this.name) * Finance.pizzaSizeExp.get(this.size);
        this.id = i;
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
