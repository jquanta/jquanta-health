package jquanta.health.epidemics;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.health.care.PopulationCell;
import org.djunits.quantity.Duration;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EpidemicsTest {

    private static final Duration FOUR_DAYS = new Duration(4, Duration.Unit.day);

    @Test
    public void testNextDay() {
        SirState next = new SirState(800, 100, 100).next(0.25, FOUR_DAYS);
        assertEquals(new SirState(600, 275, 125), next);
        assertEquals(1000, next.people(), 1e-9);
        assertEquals(0.275, next.contagiousPart(), 1e-9);
        // A chance is never more than 1
        assertEquals(0, new SirState(800, 100, 100).next(3, FOUR_DAYS).notInfected(), 1e-9);
    }

    @Test
    public void testNotPossible() {
        assertThrows(IllegalArgumentException.class, () -> SirState.start(100, 101));
        assertThrows(IllegalArgumentException.class, () -> SirState.start(100, 1).next(0.1, new Duration(1, Duration.Unit.h)));
        assertThrows(IllegalArgumentException.class, () -> new District(new DutchGrid(1000, 400_000), 5));
        assertThrows(IllegalArgumentException.class, () -> new District(new DutchGrid(10_000, 400_000), 0));
    }

    @Test
    public void testDistricts() {
        List<District> districts = District.of(List.of(cell(130_000, 390_000, 10), cell(139_500, 399_500, 20), cell(140_000, 390_000, 5),
                cell(150_000, 390_000, 0)));
        assertEquals(List.of(new District(new DutchGrid(130_000, 390_000), 30), new District(new DutchGrid(140_000, 390_000), 5)), districts);
        GeoPlace place = new DutchGrid(133_000, 397_000).toPlace();
        assertTrue(districts.getFirst().contains(place));
        assertFalse(districts.getLast().contains(place));
        assertTrue(districts.getFirst().contains(districts.getFirst().center()));
        GeoGrid grid = District.grid(districts, District::people);
        assertNotNull(grid);
    }

    private static PopulationCell cell(double x, double y, int people) {
        return new PopulationCell(new DutchGrid(x, y), people);
    }

    @Test
    public void testPatients() {
        assertEquals(20, new Admissions("Test", 500_000, LocalDate.of(2020, 3, 20), 100).per100000(), 1e-9);
    }

    @Test
    public void testReadsFiles() {
        assertEquals(List.of(new OutbreakDay(LocalDate.of(1854, 9, 1), 143, 70)), OutbreakDay.fromResource("/epidemics/days.csv"));
        List<Admissions> rows = Admissions.fromResource("/epidemics/admissions.csv");
        assertEquals(new Admissions("Limburg", 1_117_201, LocalDate.of(2020, 3, 17), 40), rows.getFirst());
        List<CholeraAddress> addresses = CholeraAddress.fromResource("/epidemics/deaths.csv");
        assertEquals(3, addresses.getFirst().deaths());
        assertEquals(List.of(new MeaslesYear(1961, 763_531, 152), new MeaslesYear(1962, 184_895, 39)),
                MeaslesYear.fromResource("/epidemics/measles.csv"));
        assertEquals(51.5134, addresses.getFirst().place().latitude(), 1e-9);
    }
}
