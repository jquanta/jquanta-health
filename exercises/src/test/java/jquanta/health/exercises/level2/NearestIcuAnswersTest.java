package jquanta.health.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.health.care.PopulationCell;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.Map;

import static jquanta.health.exercises.level2.NearestIcu.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks every number on the page of the exercise. */
public class NearestIcuAnswersTest {

    private static final Map<PopulationCell, ServicePoint> PLAN = plan(HOSPITALS);

    @Test
    public void testStep1() {
        assertEquals(76, HOSPITALS.size());
        check("OLVG Oost Amsterdam", 2.5, new GeoPlace(52.373, 4.893));
        check("ZorgSaam De Honte Terneuzen", 32.5, new GeoPlace(51.368, 3.408));
    }

    private static void check(String name, double minutes, GeoPlace place) {
        PopulationCell home = COUNTRY.cellAt(place);
        assertEquals(name, nearest(HOSPITALS, home).name());
        assertEquals(minutes, minutes(time(nearest(HOSPITALS, home), home)), 0.05);
    }

    @Test
    public void testStep2() {
        assertEquals(23_885, COUNTRY.people() - people(HOMES));
        assertEquals(0.911, partWithin(PLAN, new Duration(15, Duration.Unit.min)), 0.0005);
        assertEquals(0.997, partWithin(PLAN, HALF_HOUR), 0.0005);
        PopulationCell far = farthest(PLAN);
        assertEquals("Isala Zwolle", PLAN.get(far).name());
        assertEquals(40, minutes(time(PLAN.get(far), far)), 0.5);
        // Urk
        assertTrue(far.center().distanceTo(new GeoPlace(52.662, 5.601)).si < 1500);
        assertNotNull(timeMap("Test", PLAN));
    }

    @Test
    public void testStep3() {
        Map<ServicePoint, Integer> people = peopleOf(PLAN);
        assertEquals(76, people.size());
        ServicePoint most = people.entrySet().stream().max(Map.Entry.comparingByValue()).orElseThrow().getKey();
        ServicePoint least = people.entrySet().stream().min(Map.Entry.comparingByValue()).orElseThrow().getKey();
        assertEquals("HMC Westeinde Den Haag", most.name());
        assertEquals("Anna Ziekenhuis Geldrop", least.name());
        assertEquals(454_020, people.get(most));
        assertEquals(94_155, people.get(least));
        assertNotNull(areaMap(PLAN));
    }

    @Test
    public void testStep4() {
        closed("Terneuzen", 102_365, 20.5);
        closed("Den Helder", 97_265, 21.7);
        closed("Emmen", 167_165, 19.1);
        closed("Goes", 240_835, 12.3);
        closed("Delft", 307_985, 3.4);
        closed("Breda", 421_620, 11.5);
        assertEquals("Amphia Ziekenhuis Breda", HOSPITALS.stream()
                .max(Comparator.comparingDouble(full -> extraTime(PLAN, full).si)).orElseThrow().name());
    }

    private static void closed(String name, int people, double minutes) {
        ServicePoint full = hospital(name);
        assertEquals(people, instead(PLAN, full).values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(minutes, minutes(extraTime(PLAN, full)) / people, 0.05);
    }

    @Test
    public void testStep5() {
        assertEquals(15, BEDS);
        bed(1, "ETZ Elisabeth Tilburg", 0);
        bed(16, "Jeroen Bosch Ziekenhuis 's-Hertogenbosch", 21);
        bed(100, "Rivas Beatrixziekenhuis Gorinchem", 35);
        bed(300, "Canisius-Wilhelmina Ziekenhuis Nijmegen", 61);
        bed(600, "Leids Universitair Medisch Centrum Leiden", 83);
        bed(1000, "Noordwest Ziekenhuisgroep Den Helder", 163);
        bed(1140, "Ommelander Ziekenhuis Scheemda", 225);
    }

    private static void bed(int patient, String name, double km) {
        GeoPlace tilburg = hospital("Tilburg").place();
        ServicePoint bed = bedFor(patient, tilburg);
        assertEquals(name, bed.name());
        assertEquals(km, COUNTRY.overLand(tilburg, COUNTRY.cellAt(bed.place())).getInUnit(Length.Unit.km), 0.5);
    }

    @Test
    public void testOneMoreHospital() {
        PopulationCell best = bestNewPlace(PLAN);
        assertEquals(127_620, newWithinReach(outside(PLAN), best));
        assertEquals(0, best.people());
        assertEquals(52.481, best.center().latitude(), 0.0005);
        assertEquals(5.648, best.center().longitude(), 0.0005);
        // A few kilometers from Biddinghuizen
        assertEquals(4.3, best.center().distanceTo(new GeoPlace(52.454, 5.694)).getInUnit(Length.Unit.km), 0.5);
        assertEquals(0.919, partWithin(PLAN, QUARTER) + 127_620.0 / people(HOMES), 0.0005);
    }

    @Test
    public void testExtraChallenges() {
        // At 80 km/h for 15 minutes, you get as far as at 60 km/h in 20 minutes
        assertEquals(0.973, partWithin(PLAN, new Duration(20, Duration.Unit.min)), 0.0005);
        GeoPlace groningen = hospital("Groningen").place();
        ServicePoint bed = bedFor(600, groningen);
        assertEquals("Zaans Medisch Centrum Zaandam", bed.name());
        assertEquals(167, COUNTRY.overLand(groningen, COUNTRY.cellAt(bed.place())).getInUnit(Length.Unit.km), 0.5);
    }
}
