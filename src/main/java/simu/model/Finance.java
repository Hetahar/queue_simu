package simu.model;

import java.util.HashMap;

public class Finance {
    // average hourly wage
    private final double WAITER_WAGE = 12.0;
    private final double CHEF_WAGE = 12.0;
    private final double PROPERTY_EXP = 55; // daily expense

    private static double totalRevenue = 0;
    private static double totalExpenses = 0;

    // cost of customer order (revenue for restaurant)
    public static final HashMap<PizzaNames, Double> pizzaTypeRev = new HashMap<>() {{
        put(PizzaNames.MARGHERITA, 9.0);
        put(PizzaNames.MEATLOVER, 12.0);
        put(PizzaNames.VEGAN, 10.0);
    }};
    public static final HashMap<PizzaSizes, Double> pizzaSizeRev = new HashMap<>() {{
        put(PizzaSizes.SMALL, 0.7);
        put(PizzaSizes.MEDIUM, 1.0);
        put(PizzaSizes.LARGE, 1.5);
    }};
    public static final HashMap<DrinkNames, Double> drinkTypeRev = new HashMap<>() {{
        put(DrinkNames.SODA, 4.0);
        put(DrinkNames.WATER, 0.0);
        put(DrinkNames.BEER, 6.0);
    }};

    // cost of preparing the pizza (expense for restaurant)
    public static final HashMap<PizzaNames, Double> pizzaTypeExp = new HashMap<>() {{
        put(PizzaNames.MARGHERITA, 4.0);
        put(PizzaNames.MEATLOVER, 5.0);
        put(PizzaNames.VEGAN, 4.50);
    }};
    public static final HashMap<PizzaSizes, Double> pizzaSizeExp = new HashMap<>() {{
        put(PizzaSizes.SMALL, 0.7);
        put(PizzaSizes.MEDIUM, 1.0);
        put(PizzaSizes.LARGE, 1.5);
    }};
    public static final HashMap<DrinkNames, Double> drinkTypeExp = new HashMap<>() {{
        put(DrinkNames.SODA, 1.50);
        put(DrinkNames.WATER, 0.10);
        put(DrinkNames.BEER, 3.0);
    }};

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
