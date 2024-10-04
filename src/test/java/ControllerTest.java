import controls.Controller;
import org.junit.jupiter.api.Test;
import simu.model.Pizza;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {

    // test that the discount day can be toggled
    @Test
    public void testToggleDiscountDay() {
        Controller controller = new Controller(null);
        controller.toggleDiscountDay(true);
        assertTrue(Pizza.isDiscountDay());

        controller.toggleDiscountDay(false);
        assertFalse(Pizza.isDiscountDay());
    }
}