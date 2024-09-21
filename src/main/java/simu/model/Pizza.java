package simu.model;

public class Pizza {
    private final PizzaNames name;
    private final PizzaSizes size;
    private boolean isEaten;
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
        this.isEaten = false;
        this.price = price * priceMultiplier;
    }

    public PizzaNames getName() {
        return name;
    }

    public PizzaSizes getSize() {
        return size;
    }

    public boolean isEaten() {
        return isEaten;
    }

    public int getPrice() {
        return price;
    }

    // Kun pizza on syöty, kutsu tätä
    public void setEaten() {
        isEaten = !isEaten;
    }

    public Pizza getPizza() {
        return this;
    }
}
