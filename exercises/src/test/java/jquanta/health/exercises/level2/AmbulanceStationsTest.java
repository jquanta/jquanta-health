package jquanta.health.exercises.level2;

import jquanta.health.care.PopulationCell;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.List;

import static jquanta.health.exercises.level2.AmbulanceStations.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks your methods in AmbulanceStations. The tests are switched off: remove the line with @Disabled to switch one on.
 */
public class AmbulanceStationsTest {

    private static final List<ServicePoint> FIVE = villages("Middelburg", "Goes", "Terneuzen", "Zierikzee", "Oostburg");

    @Disabled("Step 2: remove this line")
    @Test
    public void testDriveTime() {
        Duration time = driveTime(new Length(30, Length.Unit.km));

        assertNotNull(time, "driveTime still returns null");
        // 30 kilometers, with 60 kilometers per hour
        assertEquals(30, time.getInUnit(Duration.Unit.min), 0.01);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testNearest() {
        ServicePoint station = nearest(FIVE, home("Kapelle"));

        assertNotNull(station, "nearest still returns null");
        assertEquals("Goes", station.name());
        assertEquals("Oostburg", nearest(FIVE, home("Sluis")).name());
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testTimeTo() {
        Duration time = timeTo(FIVE, home("Kapelle"));

        assertNotNull(time, "timeTo still returns null");
        assertEquals(driveTime(distance(FIVE.get(1), home("Kapelle"))).si, time.si, 0.01);
    }

    @Disabled("Step 2: remove this line")
    @Test
    public void testPeopleInTime() {
        List<ServicePoint> goes = villages("Goes");

        // In 12 minutes, an ambulance drives 12 kilometers
        int people = 0;
        for (PopulationCell home : HOMES) {
            if (distance(goes.getFirst(), home).getInUnit(Length.Unit.km) <= 12) {
                people += home.people();
            }
        }
        assertEquals(people, peopleInTime(goes));
    }

    @Disabled("Step 3: remove this line")
    @Test
    public void testDistanceOverLand() {
        Length distance = distance(villages("Vlissingen").getFirst(), home("Breskens"));

        assertNotNull(distance, "distance still returns null");
        assertEquals(43.7, distance.getInUnit(Length.Unit.km), 0.1);
    }

    @Disabled("Step 4: remove this line")
    @Test
    public void testPeopleOf() {
        assertEquals(22_510, peopleOf(FIVE.getLast(), FIVE));
        // Everybody has one nearest station
        int all = 0;
        for (ServicePoint station : FIVE) {
            all += peopleOf(station, FIVE);
        }
        assertEquals(ZEELAND.people(), all);
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testBestNext() {
        ServicePoint first = bestNext(List.of(), AmbulanceStations::peopleInTime);

        assertNotNull(first, "bestNext still returns null");
        assertEquals("Arnemuiden", first.name());
    }

    @Disabled("Step 5: remove this line")
    @Test
    public void testGreedy() {
        List<ServicePoint> stations = greedy(3, AmbulanceStations::peopleInTime);

        assertNotNull(stations, "greedy still returns null");
        assertEquals(List.of("Arnemuiden", "Schore", "Zaamslag"), stations.stream().map(ServicePoint::name).toList());
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testAverageTime() {
        Duration average = averageTime(FIVE);

        assertNotNull(average, "averageTime still returns null");
        // Did you count every person, and not every square?
        assertEquals(7.8, average.getInUnit(Duration.Unit.min), 0.05);
    }

    @Disabled("Step 6: remove this line")
    @Test
    public void testLongestTime() {
        Duration longest = longestTime(FIVE);

        assertNotNull(longest, "longestTime still returns null");
        assertEquals(33.4, longest.getInUnit(Duration.Unit.min), 0.05);
    }

    private static PopulationCell home(String village) {
        return ZEELAND.cellAt(villages(village).getFirst().place());
    }
}
