package jquanta.health.exercises.level1;

import jquanta.health.medicines.Medicine;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.health.exercises.level1.ThreePillsAtOnce.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class ThreePillsAtOnceAnswersTest {

    private static final Medicine PILL = Medicine.AMOXICILLIN;
    private static final Medicine SLOW = Medicine.AZITHROMYCIN;

    @Test
    public void testStep1() {
        double[] mg = {500, 253.7, 128.7, 65.3, 33.1, 16.8, 8.5, 4.3, 2.2};
        for (int hour = 0; hour < mg.length; hour++) {
            assertEquals(mg[hour], mg(left(PILL, PILL.dose(), hours(hour))), 0.05);
            // The library says the same
            assertEquals(PILL.left(PILL.dose(), hours(hour)).si, left(PILL, PILL.dose(), hours(hour)).si, 1e-12);
        }
    }

    @Test
    public void testStep2() {
        assertEquals(1500, mg(inBody(PILL, atOnce(), hours(0))), 1e-6);
        assertEquals(502.2, mg(inBody(PILL, everyHours(8, 6), hours(8))), 0.05);
        assertNotNull(chart("Test", 48, new Plan("One", PILL, everyHours(8, 6)), new Plan("Two", PILL, atOnce())));
    }

    @Test
    public void testStep3() {
        assertEquals("3 h 4 min", shown(workingTime(PILL, PILL.dose())));
        assertEquals("4 h 6 min", shown(workingTime(PILL, PILL.dose().scaleBy(2))));
        assertEquals("4 h 42 min", shown(workingTime(PILL, PILL.dose().scaleBy(3))));
        assertEquals("6 h 8 min", shown(workingTime(PILL, PILL.dose().scaleBy(8))));
    }

    @Test
    public void testStep4() {
        assertEquals(0.39, workingPart(PILL, everyHours(8, 21), 168).value(), 0.005);
        assertEquals(0.20, workingPart(PILL, atOnce(), 48).value(), 0.005);
    }

    @Test
    public void testStep5() {
        int[] mg = {500, 891, 1198, 938, 734, 575, 450, 353};
        for (int day = 0; day < mg.length; day++) {
            assertEquals(mg[day], mg(inBody(SLOW, everyHours(24, 3), hours(24 * day))), 0.5);
        }
        assertEquals(64, mg(inBody(SLOW, everyHours(24, 3), hours(24 * 14))), 0.5);
    }

    @Test
    public void testStep6() {
        assertEquals(255, mg(inBody(PILL, everyHours(8, 3), hours(17))), 0.5);
        assertEquals(1.1, mg(inBody(PILL, List.of(hours(0), hours(8), hours(24)), hours(17))), 0.05);
        assertEquals(0.38, workingPart(PILL, everyHours(8, 3), 24).value(), 0.005);
        assertEquals(0.26, workingPart(PILL, List.of(hours(0), hours(8), hours(24)), 24).value(), 0.005);
        assertEquals(882, mg(inBody(SLOW, everyHours(24, 3), hours(25))), 0.5);
        assertEquals(388, mg(inBody(SLOW, List.of(hours(0), hours(48)), hours(25))), 0.5);
    }

    @Test
    public void testExtraChallenges() {
        // Every 6 hours
        assertEquals(0.52, workingPart(PILL, everyHours(6, 28), 168).value(), 0.005);
        // Kidneys that are twice as slow
        Medicine slower = new Medicine("Slower", PILL.dose(), PILL.every(), PILL.pills(), PILL.halfLife().scaleBy(2));
        assertEquals("6 h 8 min", shown(workingTime(slower, slower.dose())));
    }
}
