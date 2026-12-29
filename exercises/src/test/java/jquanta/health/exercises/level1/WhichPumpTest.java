package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.maps.GeoPlace;
import jquanta.health.care.ServicePoint;
import jquanta.health.epidemics.CholeraAddress;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in WhichPump. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class WhichPumpTest {

    /** Next to the pump in Broad Street. */
    private static final CholeraAddress NEIGHBOR = new CholeraAddress(WhichPump.PUMPS.getFirst().place(), 3);

    @Disabled("Step 1: remove this line")
    @Test
    public void testAllDeaths() {
        assertEquals(489, WhichPump.allDeaths(), "All deaths together");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testDistance() {
        ServicePoint north = new ServicePoint("North", new GeoPlace(NEIGHBOR.place().latitude() + 0.001, NEIGHBOR.place().longitude()));
        Length distance = WhichPump.distance(NEIGHBOR, north);
        assertNotNull(distance, "Your method distance still returns null.");
        assertEquals(111.2, distance.si, 0.5);
        assertEquals(0, WhichPump.distance(NEIGHBOR, WhichPump.PUMPS.getFirst()).si, 0.01);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testNearest() {
        for (ServicePoint pump : WhichPump.PUMPS) {
            assertEquals(pump, WhichPump.nearest(new CholeraAddress(pump.place(), 1)), "The nearest pump, right next to " + pump.name());
        }
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDeathsNear() {
        int sum = 0;
        for (ServicePoint pump : WhichPump.PUMPS) {
            sum += WhichPump.deathsNear(pump);
        }
        assertEquals(489, sum, "Everybody belongs to one pump");
        assertEquals(5, WhichPump.deathsNear(WhichPump.PUMPS.get(2)), "Great Marlborough Street");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testDeathsWithin() {
        assertEquals(0, WhichPump.deathsWithin(WhichPump.PUMPS.getFirst(), WhichPump.meters(0)));
        assertEquals(489, WhichPump.deathsWithin(WhichPump.PUMPS.getFirst(), WhichPump.meters(5000)));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testPart() {
        Probability part = WhichPump.part(1, 4);
        assertNotNull(part, "Your method part still returns null.");
        assertEquals(0.25, part.value(), 1e-9, "1 of 4. Do you divide two whole numbers?");
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testIllBefore() {
        assertEquals(0, WhichPump.illBefore(LocalDate.of(1854, 8, 1)));
        assertEquals(571, WhichPump.illBefore(LocalDate.of(1855, 1, 1)), "Everybody with a known day");
    }
}
