package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.health.medicines.Medicine;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.health.exercises.level1.ThreePillsAtOnce.hours;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in ThreePillsAtOnce. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class ThreePillsAtOnceTest {

    /** Half of it is gone after 1 hour, so you can check the numbers in your head. */
    private static final Medicine EASY = new Medicine("Easy", new Mass(500, Mass.Unit.mg), hours(8), 3, hours(1));

    @Disabled("Step 1: remove this line")
    @Test
    public void testLeft() {
        check(500, ThreePillsAtOnce.left(EASY, EASY.dose(), hours(0)), "left, at the start");
        check(250, ThreePillsAtOnce.left(EASY, EASY.dose(), hours(1)), "left, after 1 hour");
        check(62.5, ThreePillsAtOnce.left(EASY, EASY.dose(), hours(3)), "left, after 3 hours");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testInBody() {
        List<Duration> pills = List.of(hours(0), hours(1), hours(8));
        check(500, ThreePillsAtOnce.inBody(EASY, pills, hours(0)), "inBody, at the start");
        check(750, ThreePillsAtOnce.inBody(EASY, pills, hours(1)), "inBody, after the second pill");
        check(375, ThreePillsAtOnce.inBody(EASY, pills, hours(2)), "inBody, before the third pill");
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testWorkingTime() {
        Duration time = ThreePillsAtOnce.workingTime(EASY, EASY.dose());
        assertNotNull(time, "Your method workingTime still returns null.");
        assertEquals(180, time.getInUnit(Duration.Unit.min), 1.01, "500 mg, 250, 125, 62.5: so 3 hours");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testWorkingPart() {
        Probability part = ThreePillsAtOnce.workingPart(EASY, List.of(hours(0)), 6);
        assertNotNull(part, "Your method workingPart still returns null.");
        assertEquals(0.5, part.value(), 0.005, "3 of the 6 hours");
    }

    private static void check(double expected, Mass actual, String method) {
        assertNotNull(actual, "Your method " + method + " still returns null.");
        assertEquals(expected, ThreePillsAtOnce.mg(actual), 1e-6, "Your method " + method);
    }
}
