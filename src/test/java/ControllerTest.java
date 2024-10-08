import controls.Controller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simu.framework.ArrivalProcess;
import simu.model.Pizza;
import static org.junit.jupiter.api.Assertions.*;

public class ControllerTest {

    private Controller controller;

    @BeforeEach
    public void setUp() {
        controller = new Controller();
    }

    @Test
    public void testToggleDiscountDayPizza() {
        controller.toggleDiscountDay();
        assertTrue(Pizza.isDiscountDay());
        assertTrue(ArrivalProcess.isDiscountDay());
    }

    @Test
    public void testToggleDiscountDayArrivalProcess() {
        controller.toggleDiscountDay();
        assertFalse(Pizza.isDiscountDay());
        assertFalse(ArrivalProcess.isDiscountDay());
    }
}