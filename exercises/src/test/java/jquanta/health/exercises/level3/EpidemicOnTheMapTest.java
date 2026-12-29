package jquanta.health.exercises.level3;

import jquanta.health.epidemics.SirState;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static jquanta.health.exercises.level3.EpidemicOnTheMap.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Checks your methods in EpidemicOnTheMap. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class EpidemicOnTheMapTest {

    @Disabled("Step 1: remove this line")
    @Test
    public void testVisits() {
        int home = index(TILBURG);
        double[] visits = EpidemicOnTheMap.visits(home);
        assertNotNull(visits, "Your method visits still returns null.");
        assertEquals(DISTRICTS.size(), visits.length, "One number for every square");
        assertEquals(0, visits[home], "Your own square is not a visit");
        assertEquals(1, Arrays.stream(visits).sum(), 1e-9, "All parts together");
        assertTrue(visits[index(TOWNS.get("Eindhoven"))] > visits[index(TOWNS.get("Groningen"))], "Groningen is much farther");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testContagiousPart() {
        SirState[] day = new SirState[DISTRICTS.size()];
        Arrays.setAll(day, i -> SirState.start(DISTRICTS.get(i).people(), 0.2 * DISTRICTS.get(i).people()));
        double[] part = EpidemicOnTheMap.contagiousPart(day, 0.3);
        assertNotNull(part, "Your method contagiousPart still returns null.");
        // The same everywhere: then travel makes no difference
        for (double one : part) {
            assertEquals(0.2, one, 1e-9);
        }
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testNext() {
        SirState[] today = new SirState[DISTRICTS.size()];
        Arrays.setAll(today, i -> SirState.start(DISTRICTS.get(i).people(), 0));
        int home = index(TILBURG);
        today[home] = SirState.start(DISTRICTS.get(home).people(), 1000);
        SirState[] tomorrow = EpidemicOnTheMap.next(today, Rules.NORMAL);
        assertNotNull(tomorrow, "Your method next still returns null.");
        double sum = 0;
        for (int i = 0; i < today.length; i++) {
            assertEquals(today[i].people(), tomorrow[i].people(), 1e-6, "Nobody moves to another square for good");
            sum += tomorrow[i].contagious();
        }
        assertTrue(tomorrow[index(TOWNS.get("Groningen"))].contagious() > 0, "Somebody from Tilburg visits Groningen");
        // 1000 people infect about 2.4 others each in 6.5 days, and 1 in 6.5 of them is no longer contagious
        assertEquals(1000 * (1 + 1.4 / 6.5), sum, 3, "Contagious people in the whole country");
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testEpidemic() {
        List<SirState[]> days = EpidemicOnTheMap.epidemic(day -> Rules.NORMAL);
        assertNotNull(days, "Your method epidemic still returns null.");
        assertEquals(DAYS + 1, days.size(), "Day 0 too");
        assertEquals(FIRST_CONTAGIOUS, contagious(days.getFirst()), 1e-9);
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testArrival() {
        SirState[] calm = new SirState[DISTRICTS.size()];
        Arrays.setAll(calm, i -> SirState.start(1000, 0));
        SirState[] arrived = calm.clone();
        arrived[index(TILBURG)] = SirState.start(1000, 1.5);
        assertEquals(2, EpidemicOnTheMap.arrival(List.of(calm, calm, arrived), TILBURG));
        assertEquals(-1, EpidemicOnTheMap.arrival(List.of(calm, calm), TILBURG));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testBusiestDay() {
        SirState[] calm = {SirState.start(1000, 1)};
        SirState[] busy = {SirState.start(1000, 9)};
        assertEquals(1, EpidemicOnTheMap.busiestDay(List.of(calm, busy, calm)));
    }
}
