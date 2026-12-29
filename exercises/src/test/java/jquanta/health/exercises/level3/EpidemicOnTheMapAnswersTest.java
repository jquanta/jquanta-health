package jquanta.health.exercises.level3;

import jquanta.health.epidemics.Admissions;
import jquanta.health.epidemics.SirState;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import static jquanta.health.exercises.level3.EpidemicOnTheMap.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class EpidemicOnTheMapAnswersTest {

    private static final List<SirState[]> NORMAL = epidemic(day -> Rules.NORMAL);

    @Test
    public void testStep1() {
        double[] visits = visits(index(TILBURG));
        assertEquals(3.06, 100 * visits[index(TOWNS.get("Eindhoven"))], 0.005);
        assertEquals(2.19, 100 * visits[index(TOWNS.get("Rotterdam"))], 0.005);
        assertEquals(0.84, 100 * visits[index(TOWNS.get("Amsterdam"))], 0.005);
        assertEquals(0.21, 100 * visits[index(TOWNS.get("Maastricht"))], 0.005);
        assertEquals(0.05, 100 * visits[index(TOWNS.get("Groningen"))], 0.005);
        assertTrue(DISTRICTS.size() > 350 && DISTRICTS.size() < 450, "about 400 squares: " + DISTRICTS.size());
    }

    @Test
    public void testStep3() {
        arrivals(NORMAL, 5, 24, 29, 29, 32, 36);
        check(NORMAL, 65, 21.9, 88.9);
        // On day 30, hardly anybody notices it
        assertNotNull(spreadMap("Test", NORMAL));
        assertNotNull(townChart(NORMAL));
    }

    @Test
    public void testStep4() {
        Map<String, IntFunction<Rules>> plans = plans();
        check(epidemic(plans.get("90% less travel from day 30")), 66, 21.2, 88.9);
        List<SirState[]> early = epidemic(plans.get("90% less travel from day 1"));
        check(early, 76, 20.3, 88.9);
        arrivals(early, 4, 32, 38, 39, 43, 47);
        check(epidemic(plans.get("25% fewer contacts from day 30")), 82, 11.7, 74.0);
        check(epidemic(plans.get("50% fewer contacts from day 30")), 151, 1.5, 31.7);
        check(epidemic(day -> new Rules(1, AWAY / 100)), 88, 20.0, 88.9);
    }

    @Test
    public void testStep5() {
        Map<String, LocalDate> reached = reached(5);
        assertEquals(LocalDate.of(2020, 3, 17), reached.get("Noord-Brabant"));
        assertEquals(LocalDate.of(2020, 3, 18), reached.get("Limburg"));
        assertEquals(LocalDate.of(2020, 3, 24), reached.get("Zuid-Holland"));
        assertEquals(LocalDate.of(2020, 3, 24), reached.get("Noord-Holland"));
        assertEquals(LocalDate.of(2020, 3, 29), reached.get("Groningen"));
        assertEquals(12, reached.size());
        patients("Limburg", 106);
        patients("Noord-Brabant", 74);
        patients("Noord-Holland", 38);
        patients("Zuid-Holland", 34);
        patients("Groningen", 9);
        assertNotNull(provinceChart());
    }

    private static void patients(String province, double per100000) {
        Admissions row = ADMISSIONS.stream().filter(one -> one.province().equals(province) && one.day().equals(LocalDate.of(2020, 4, 9)))
                .findFirst().orElseThrow();
        assertEquals(per100000, row.per100000(), 0.5);
    }

    private static void arrivals(List<SirState[]> days, int... expected) {
        assertArrayEquals(expected, TOWNS.values().stream().mapToInt(place -> arrival(days, place)).toArray());
    }

    private static void check(List<SirState[]> days, int day, double most, double infected) {
        assertEquals(day, busiestDay(days));
        assertEquals(most, 100 * contagious(days.get(day)) / PEOPLE, 0.05);
        assertEquals(infected, 100 * infected(days), 0.05);
    }
}
