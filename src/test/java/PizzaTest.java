import org.junit.jupiter.api.Test;
import simu.model.Pizza;
import simu.model.PizzaNames;
import simu.model.PizzaSizes;

import static org.junit.jupiter.api.Assertions.*;

public class PizzaTest {

    // tests for pizza prices with and without discount
    @Test
    public void testPriceWithoutDiscount() {
        Pizza.setDiscountDay(false);
        Pizza pizza = new Pizza(PizzaNames.MARGHERITA, PizzaSizes.MEDIUM);
        assertEquals(10, pizza.getPrice()); // price is 10 without discount
    }

    @Test
    public void testPriceWithDiscount() {
        Pizza.setDiscountDay(true);
        Pizza pizza = new Pizza(PizzaNames.MARGHERITA, PizzaSizes.MEDIUM);
        assertEquals(8, pizza.getPrice()); // price is 10 with a 20% discount
    }

    @Test
    public void testLargePizzaPriceWithoutDiscount() {
        Pizza.setDiscountDay(false);
        Pizza pizza = new Pizza(PizzaNames.MEATLOVER, PizzaSizes.LARGE);
        assertEquals(26, pizza.getPrice()); // price is 13 * 2 without discount
    }

    @Test
    public void testLargePizzaPriceWithDiscount() {
        Pizza.setDiscountDay(true);
        Pizza pizza = new Pizza(PizzaNames.MEATLOVER, PizzaSizes.LARGE);
        assertEquals(20.8, pizza.getPrice(), 0.01); // price is 13 * 2 * 0.80 with discount
    }
}