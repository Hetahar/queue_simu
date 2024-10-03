package simu.model;

import jakarta.persistence.Embeddable;

@Embeddable
public class Pizza {
    private PizzaNames name;
    private PizzaSizes size;
    private int price;

    public Pizza(PizzaNames name, PizzaSizes size) {
        this.name = name;
        this.size = size;
        int priceMultiplier = 1;
        if (this.size.equals(PizzaSizes.LARGE)) {
            priceMultiplier = 2;
        }
        switch (name) {
            case VEGAN:
                price = 12;
            case MEATLOVER:
                price = 13;
            default: // Margherita
                price = 10;
        }
        this.price = price * priceMultiplier;
    }

    public Pizza() {
    }

    public PizzaNames getName() {
        return name;
    }

    public PizzaSizes getSize() {
        return size;
    }

    public int getPrice() {
        return price;
    }


}
