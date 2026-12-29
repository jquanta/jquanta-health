package jquanta.health.exercises.level2;

import jquanta.common.maps.GeoPlace;
import jquanta.health.care.PopulationCell;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.Duration;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static jquanta.health.exercises.level2.NearestIcu.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in NearestIcu. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class NearestIcuTest {

    private static final ServicePoint GOES = hospital("Goes");
    private static final ServicePoint TERNEUZEN = hospital("Terneuzen");
    private static final PopulationCell VLISSINGEN = COUNTRY.cellAt(new GeoPlace(51.45, 3.58));
    private static final PopulationCell AXEL = COUNTRY.cellAt(new GeoPlace(51.27, 3.91));

    @Disabled("Step 1: remove this line")
    @Test
    public void testTime() {
        Duration time = NearestIcu.time(GOES, VLISSINGEN);
        assertNotNull(time, "Your method time still returns null.");
        // 60 km/h is 1 km in every minute
        assertEquals(COUNTRY.overLand(GOES.place(), VLISSINGEN).si / 1000, minutes(time), 1e-6);
    }

    @Disabled("Step 1: remove this line")
    @Test
    public void testNearest() {
        assertEquals(GOES, NearestIcu.nearest(HOSPITALS, VLISSINGEN));
        assertEquals(TERNEUZEN, NearestIcu.nearest(HOSPITALS, AXEL));
        assertEquals(GOES, NearestIcu.nearest(List.of(GOES), AXEL));
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPlan() {
        Map<PopulationCell, ServicePoint> plan = NearestIcu.plan(List.of(GOES, TERNEUZEN));
        assertNotNull(plan, "Your method plan still returns null.");
        assertEquals(SQUARES.size(), plan.size(), "One hospital for every square");
        assertEquals(TERNEUZEN, plan.get(AXEL));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testPeopleOf() {
        Map<PopulationCell, ServicePoint> plan = NearestIcu.plan(List.of(GOES, TERNEUZEN));
        Map<ServicePoint, Integer> people = NearestIcu.peopleOf(plan);
        assertNotNull(people, "Your method peopleOf still returns null.");
        assertEquals(people(HOMES), people.get(GOES) + people.get(TERNEUZEN), "Everybody has one hospital");
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testInstead() {
        Map<ServicePoint, Integer> people = NearestIcu.instead(NearestIcu.plan(HOSPITALS), TERNEUZEN);
        assertNotNull(people, "Your method instead still returns null.");
        assertEquals(1, people.size(), "From the south of Zeeland, there is one tunnel");
        assertEquals(NearestIcu.peopleOf(NearestIcu.plan(HOSPITALS)).get(TERNEUZEN), people.get(GOES));
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBedFor() {
        assertEquals(GOES, NearestIcu.bedFor(1, GOES.place()));
        assertEquals(GOES, NearestIcu.bedFor(BEDS, GOES.place()), "The last bed in Goes");
        assertEquals(TERNEUZEN, NearestIcu.bedFor(BEDS + 1, GOES.place()), "Goes is full");
    }
}
