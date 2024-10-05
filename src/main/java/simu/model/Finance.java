package simu.model;

import java.util.HashMap;

public class Finance {
    // average hourly wage
    private final double WAITER_WAGE = 12.0;
    private final double CHEF_WAGE = 12.0;
    private final double PROPERTY_EXP = 55; // daily expense

    private static double totalRevenue = 0;
    private static double totalExpenses = 0;

    private final HashMap<String, Double> specs;

    // revenue and expense maps
    public static HashMap<PizzaNames, Double> pizzaTypeRev = new HashMap<>();
    public static HashMap<PizzaSizes, Double> pizzaSizeRev = new HashMap<>();
    public static HashMap<DrinkNames, Double> drinkTypeRev = new HashMap<>();

    public static HashMap<PizzaNames, Double> pizzaTypeExp = new HashMap<>();
    public static HashMap<PizzaSizes, Double> pizzaSizeExp = new HashMap<>();
    public static HashMap<DrinkNames, Double> drinkTypeExp = new HashMap<>();

    public Finance() {
        this.specs = new HashMap<>();
        setDefaultSpecs();
        initializeMaps();
    }

    public Finance(HashMap<String, Double> specs) {
        this.specs = specs;
        initializeMaps();
    }

    private void setDefaultSpecs() {
        specs.put("margRev", 9.0);
        specs.put("margExp", 4.0);
        specs.put("meatRev", 12.0);
        specs.put("meatExp", 5.0);
        specs.put("vegRev", 10.0);
        specs.put("vegExp", 4.5);
        specs.put("waterRev", 0.0);
        specs.put("sodaRev", 4.0);
        specs.put("beerRev", 6.0);
        specs.put("waterExp", 0.1);
        specs.put("sodaExp", 1.5);
        specs.put("beerExp", 3.0);
    }

    private void initializeMaps() {
        initializeRevenues();
        initializeExpenses();
    }

    // cost of customer order (revenue for restaurant)
    private void initializeRevenues() {
        pizzaTypeRev.put(PizzaNames.MARGHERITA, specs.get("margRev"));
        pizzaTypeRev.put(PizzaNames.MEATLOVER, specs.get("meatRev"));
        pizzaTypeRev.put(PizzaNames.VEGAN, specs.get("vegRev"));

        drinkTypeRev.put(DrinkNames.SODA, specs.get("sodaRev"));
        drinkTypeRev.put(DrinkNames.WATER, specs.get("waterRev"));
        drinkTypeRev.put(DrinkNames.BEER, specs.get("beerRev"));

        // hard coded at the moment
        pizzaSizeRev.put(PizzaSizes.SMALL, 0.7);
        pizzaSizeRev.put(PizzaSizes.MEDIUM, 1.0);
        pizzaSizeRev.put(PizzaSizes.LARGE, 1.5);
    }

    // cost of preparing the pizza (expense for restaurant)
    private void initializeExpenses() {
        pizzaTypeExp.put(PizzaNames.MARGHERITA, specs.get("margExp"));
        pizzaTypeExp.put(PizzaNames.MEATLOVER, specs.get("meatExp"));
        pizzaTypeExp.put(PizzaNames.VEGAN, specs.get("vegExp"));

        drinkTypeExp.put(DrinkNames.SODA, specs.get("sodaExp"));
        drinkTypeExp.put(DrinkNames.WATER, specs.get("waterExp"));
        drinkTypeExp.put(DrinkNames.BEER, specs.get("beerExp"));

        // hard coded at the moment
        pizzaSizeExp.put(PizzaSizes.SMALL, 0.7);
        pizzaSizeExp.put(PizzaSizes.MEDIUM, 1.0);
        pizzaSizeExp.put(PizzaSizes.LARGE, 1.5);
    }

    public void addRevenue(double amount) {
        totalRevenue += amount;
    }

    public void addExpense(double amount) {
        totalExpenses += amount;
    }

    public double getNetProfit() {
        return totalRevenue - totalExpenses;
    }

    public double getTotalRevenue() {
        return totalRevenue;
    }

    public double getTotalExpenses() {
        return totalExpenses;
    }

    public void addOrderRev(Order order) {
        double revenue = pizzaTypeRev.get(order.getPizza().getName()) * pizzaSizeRev.get(order.getPizza().getSize()) + drinkTypeRev.get(order.getDrink());
        addRevenue(revenue);
    }

    public void addOrderExp(Order order) {
        double expense = pizzaTypeExp.get(order.getPizza().getName()) * pizzaSizeExp.get(order.getPizza().getSize()) + drinkTypeExp.get(order.getDrink());
        addExpense(expense);
    }

    public void reset() {
        totalRevenue = 0;
        totalExpenses = 0;
    }
}
