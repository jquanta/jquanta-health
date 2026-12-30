package jquanta.health.exercises.level1;

import jquanta.health.care.ServicePoint;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static jquanta.health.exercises.level1.WhichPump.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class WhichPumpAnswersTest {

    private static final ServicePoint BROAD_STREET = PUMPS.getFirst();

    @Test
    public void testStep1() {
        assertEquals(489, allDeaths());
        assertEquals(250, ADDRESSES.size());
        assertEquals(8, PUMPS.size());
        assertEquals(15, ADDRESSES.stream().mapToInt(address -> address.deaths()).max().orElseThrow());
    }

    @Test
    public void testStep2And3() {
        assertEquals("Broad Street", BROAD_STREET.name());
        assertEquals(List.of(340, 65, 5, 0, 40, 27, 0, 12), PUMPS.stream().map(WhichPump::deathsNear).toList());
        assertEquals(List.of("Broad Street", "Crown Chapel", "Great Marlborough Street", "Dean Street", "South Soho", "Bridle Street",
                "Coventry Street", "Warwick Street"), PUMPS.stream().map(ServicePoint::name).toList());
        assertEquals(70, 100.0 * deathsNear(BROAD_STREET) / allDeaths(), 0.5);
        assertNotNull(pumpMap());
    }

    @Test
    public void testStep4() {
        int[] deaths = {60, 197, 339, 451, 483, 488, 489};
        int[] meters = {50, 100, 150, 200, 250, 300, 400};
        for (int i = 0; i < deaths.length; i++) {
            assertEquals(deaths[i], deathsWithin(BROAD_STREET, meters(meters[i])));
        }
        assertEquals(92, 100.0 * 451 / 489, 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(0.0093, part(5, 535).value(), 0.00005);
        assertEquals(0.187, part(100, 535).value(), 0.0005);
        assertEquals(13, 70 * part(100, 535).value(), 0.5);
    }

    @Test
    public void testStep6() {
        assertEquals(516, illBefore(HANDLE_OFF));
        assertEquals(55, illBefore(LocalDate.MAX) - illBefore(HANDLE_OFF));
        assertEquals(143, illOn(1));
        assertEquals(12, illOn(8));
        assertNotNull(dayChart());
    }

    private static int illOn(int day) {
        return illBefore(LocalDate.of(1854, 9, day + 1)) - illBefore(LocalDate.of(1854, 9, day));
    }

    @Test
    public void testExtraChallenges() {
        // Without the pump in Broad Street
        List<ServicePoint> others = PUMPS.subList(1, PUMPS.size());
        assertEquals(List.of(172, 29, 0, 145, 121, 0, 22),
                others.stream().map(pump -> deaths(addressesNear(pump, others))).toList());
        assertEquals(35, 100.0 * 172 / 489, 0.5);
        // Deaths at every address
        assertEquals(2.0, averageDeaths(BROAD_STREET), 0.05);
        assertEquals(1.8, averageDeaths(PUMPS.get(1)), 0.05);
        // The middle
        assertEquals(19, middle().distanceTo(BROAD_STREET.place()).si, 0.5);
    }
}
