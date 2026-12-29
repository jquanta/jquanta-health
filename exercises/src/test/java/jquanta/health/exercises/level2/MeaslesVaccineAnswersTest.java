package jquanta.health.exercises.level2;

import jquanta.health.epidemics.MeaslesYear;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static jquanta.health.exercises.level2.MeaslesVaccine.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class MeaslesVaccineAnswersTest {

    @Test
    public void testStep1() {
        List<Integer> peaks = peaks(between(1940, 1968)).stream().map(MeaslesYear::year).toList();
        assertEquals(List.of(1941, 1943, 1945, 1948, 1951, 1953, 1955, 1957, 1959, 1961, 1963, 1965, 1967), peaks);
        assertEquals(1961, YEARS.stream().max(Comparator.comparingInt(MeaslesYear::reported)).orElseThrow().year());
        assertEquals(763_531, year(1961).reported());
        assertTrue(year(1962).reported() < year(1961).reported() / 4);
    }

    @Test
    public void testSteps2And3() {
        check(1940, 1949, 342_669, 569, 1.66);
        check(1950, 1957, 444_186, 158, 0.36);
        check(1958, 1967, 412_094, 86, 0.21);
        check(1969, 1987, 117_911, 20, 0.17);
        check(1989, 2025, 5_172, 2, 0.31);
        assertEquals(80, average(between(1958, 1967), MeaslesYear::reported) / average(between(1989, 2025), MeaslesYear::reported),
                0.5);
        MeaslesYear most = YEARS.stream().max(Comparator.comparingInt(MeaslesYear::deaths)).orElseThrow();
        assertEquals(1941, most.year());
        assertEquals(1_145, most.deaths());
        assertEquals(860, year(1940).deaths(), 5);
        assertTrue(between(1950, 1967).stream().filter(year -> year.deaths() < 200).count() > 9, "most years after 1950");
        // The words below the chart of step 2
        assertTrue(between(1940, 1967).stream().allMatch(year -> year.reported() > 145_000 && year.reported() < 765_000));
    }

    private static void check(int from, int to, double reported, double deaths, double per1000) {
        List<MeaslesYear> years = between(from, to);
        assertEquals(reported, average(years, MeaslesYear::reported), 0.5);
        assertEquals(deaths, average(years, MeaslesYear::deaths), 0.5);
        assertEquals(per1000, deathsPer1000(years), 0.005);
    }

    @Test
    public void testStep4() {
        assertEquals(58, between(VACCINE, 2025).size());
        assertEquals(21.15e6, prevented(1958, 1967, MeaslesYear::reported), 5_000);
        assertEquals(4_494, prevented(1958, 1967, MeaslesYear::deaths), 0.5);
    }

    @Test
    public void testStep5() {
        assertEquals(819_898, averageBabies(1958, 1967), 0.5);
        double part = partReported(1958, 1967);
        assertEquals(0.50, part, 0.005);
        assertEquals(42e6, prevented(1958, 1967, MeaslesYear::reported) / part, 0.5e6);
    }

    @Test
    public void testStep6() {
        assertEquals(22, percentConfirmed(TESTED), 0.5);
        assertEquals(46_554, TESTED.stream().mapToInt(Tested::reported).sum());
        assertEquals(10_453, TESTED.stream().mapToInt(Tested::confirmed).sum());
        List<Tested> impossible = impossible(TESTED);
        assertEquals(4, impossible.size());
        checkImpossible(impossible.get(0), 2019, 2_216, 806);
        checkImpossible(impossible.get(1), 2021, 756, 360);
        checkImpossible(impossible.get(2), 2022, 1_345, 735);
        checkImpossible(impossible.get(3), 2023, 2_982, 1_619);
        assertEquals(3_779, missing(TESTED));
        assertEquals(new Tested(2024, 15_820, 2_911), TESTED.get(2024 - 2012));
    }

    private static void checkImpossible(Tested tested, int year, int england, int both) {
        assertEquals(year, tested.year());
        assertEquals(england, tested.reported());
        assertEquals(both, year(year).reported());
    }

    @Test
    public void testExtraChallenges() {
        assertEquals(23.01e6, prevented(1950, 1957, MeaslesYear::reported), 5_000);
        assertEquals(8_639, prevented(1950, 1957, MeaslesYear::deaths), 0.5);
        assertEquals(2021, YEARS.stream().min(Comparator.comparingInt(MeaslesYear::reported)).orElseThrow().year());
        assertEquals(List.of(1994, 1996, 2003, 2005, 2010, 2014, 2015),
                YEARS.stream().filter(year -> year.deaths() == 0).map(MeaslesYear::year).toList());
    }

    @Test
    public void testTheCharts() {
        assertNotNull(casesChart(1940, 2025));
        assertNotNull(deathsChart(1940, 2025));
    }
}
