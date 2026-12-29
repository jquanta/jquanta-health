package jquanta.health.exercises.level2;

import jquanta.health.epidemics.MeaslesYear;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.health.exercises.level2.MeaslesVaccine.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in MeaslesVaccine. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class MeaslesVaccineTest {

    private static final List<MeaslesYear> FIVE_YEARS = List.of(new MeaslesYear(1, 100, 4), new MeaslesYear(2, 300, 2),
            new MeaslesYear(3, 200, 0), new MeaslesYear(4, 500, 3), new MeaslesYear(5, 400, 1));

    /** This one is always on: it checks that all numbers are there. */
    @Test
    public void testTheData() {
        assertEquals(2025 - 1940 + 1, YEARS.size());
        assertEquals(1967 - 1940 + 1, BIRTHS.size());
        assertEquals(2025 - 2012 + 1, TESTED.size());
        for (int i = 0; i < YEARS.size(); i++) {
            assertEquals(1940 + i, YEARS.get(i).year());
        }
        for (int i = 0; i < BIRTHS.size(); i++) {
            assertEquals(1940 + i, BIRTHS.get(i).year());
        }
        for (int i = 0; i < TESTED.size(); i++) {
            assertEquals(2012 + i, TESTED.get(i).year());
        }
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testPeaks() {
        List<MeaslesYear> peaks = MeaslesVaccine.peaks(FIVE_YEARS);
        assertNotNull(peaks, "Your method peaks still returns null.");
        assertEquals(List.of(2, 4), peaks.stream().map(MeaslesYear::year).toList());
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testAverage() {
        assertEquals(300, MeaslesVaccine.average(FIVE_YEARS, MeaslesYear::reported), 1e-9);
        assertEquals(2, MeaslesVaccine.average(FIVE_YEARS, MeaslesYear::deaths), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDeathsPer1000() {
        assertEquals(1000.0 * 10 / 1500, MeaslesVaccine.deathsPer1000(FIVE_YEARS), 1e-9,
                "Add up all deaths and all people with measles first, and then divide");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPrevented() {
        double before = MeaslesVaccine.average(between(1960, 1961), MeaslesYear::deaths);
        double since = between(VACCINE, 2025).stream().mapToInt(MeaslesYear::deaths).sum();
        assertEquals(58 * before - since, MeaslesVaccine.prevented(1960, 1961, MeaslesYear::deaths), 1e-6);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testPartReported() {
        assertEquals((double) year(1961).reported() / BIRTHS.get(1961 - 1940).babies(),
                MeaslesVaccine.partReported(1961, 1961), 1e-9);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testPercentConfirmed() {
        assertEquals(20, MeaslesVaccine.percentConfirmed(List.of(new Tested(2012, 100, 50), new Tested(2013, 400, 50))), 1e-9);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testImpossible() {
        int both = year(2012).reported();
        Tested tooMany = new Tested(2012, both + 1, 0);
        List<Tested> impossible = MeaslesVaccine.impossible(List.of(new Tested(2012, both, 0), tooMany));
        assertNotNull(impossible, "Your method impossible still returns null.");
        assertEquals(List.of(tooMany), impossible);
    }
}
