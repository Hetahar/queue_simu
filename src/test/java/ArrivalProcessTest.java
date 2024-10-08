import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import simu.framework.ArrivalProcess;
import simu.framework.EventList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ArrivalProcessTest {

    private ArrivalProcess arrivalProcess;

    @BeforeEach
    public void setUp() {
        EventList eventList = new EventList();
        arrivalProcess = new ArrivalProcess(eventList);
    }

    @Test
    public void testSetMean() {
        int newMean = 50;
        arrivalProcess.setMean(newMean);
        assertEquals(newMean, arrivalProcess.getMean());
    }

    @Test
    public void testSetVariance() {
        double newVariance = 1.0;
        arrivalProcess.setVariance(newVariance);
        assertEquals(newVariance, arrivalProcess.getVariance());
    }
}