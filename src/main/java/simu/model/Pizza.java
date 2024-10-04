package simu.model;

public class Pizza {
    private final PizzaNames name;
    private final PizzaSizes size;
    private boolean isEaten;
    private double price;
    private static boolean discountDay = false;

    private static double veganPrice = 12;
    private static double meatLoverPrice = 13;
    private static double margheritaPrice = 10;

    public Pizza(PizzaNames name, PizzaSizes size) {
        this.name = name;
        this.size = size;
        double priceMultiplier = 1.0;
        if (this.size.equals(PizzaSizes.LARGE)) {
            priceMultiplier = 2.0;
        }

        // If it is a discount day reduce the multiplier
        if (discountDay) {
            priceMultiplier *= 0.80; // Apply a 20% discount
        }

        switch (name) {
            case VEGAN:
                price = veganPrice;
                break;
            case MEATLOVER:
                price = meatLoverPrice;
                break;
            default: // Margherita
                price = margheritaPrice;
        }
        this.isEaten = false;
        this.price = price * priceMultiplier;
    }

    // setting discount day to true will apply a 20% discount to all pizzas
    public static void setDiscountDay(boolean discountDay) {
        Pizza.discountDay = discountDay;
    }

    // returns true if it is a discount day
    public static boolean isDiscountDay() {
        return discountDay;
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

    public double getPrice() {
        return price;
    }

    // once pizza has been eaten this method is called
    public void setEaten() {
        isEaten = !isEaten;
    }

    public Pizza getPizza() {
        return this;
    }

    // setters for pizza prices
    public static void setVeganPrice(double price) {
        veganPrice = price;
    }

    public static void setMeatLoverPrice(double price) {
        meatLoverPrice = price;
    }

    public static void setMargheritaPrice(double price) {
        margheritaPrice = price;
    }
}