package jquanta.health.exercises.level2;

import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.health.care.PopulationCell;
import jquanta.health.care.Region;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Exercise: how far is the nearest intensive care?
 *
 * The assignment is in exercises/docs/level-2/4_the_nearest_icu. Every method below
 * that says TODO is yours to finish.
 */
public class NearestIcu {

    static final Region COUNTRY = Region.ofRows("/data/netherlands/cbs/people.txt",
            "/data/netherlands/openstreetmap/crossings.csv");
    static final List<ServicePoint> HOSPITALS = ServicePoint.fromResource("/data/netherlands/rivm/hospitals.csv");
    /** A square on the mainland. From here, you can drive to every place without a boat. */
    static final GeoPlace MAINLAND = HOSPITALS.getFirst().place();
    /** All squares on the land that you can reach without a boat. */
    static final List<PopulationCell> SQUARES = COUNTRY.cells().stream()
            .filter(cell -> COUNTRY.isConnected(MAINLAND, cell)).toList();
    /** The squares where people live. */
    static final List<PopulationCell> HOMES = SQUARES.stream().filter(cell -> cell.people() > 0).toList();

    static final Speed SPEED = new Speed(60, Speed.Unit.km_h);
    static final Duration HALF_HOUR = new Duration(30, Duration.Unit.min);
    /** The beds in intensive care in the Netherlands before COVID-19, spread evenly over the hospitals. */
    static final int BEDS = 1150 / HOSPITALS.size();

    /** Your own place: change it. This is the Dam square in Amsterdam. */
    static final GeoPlace HOME = new GeoPlace(52.373, 4.893);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: the drive over land. */
    static Duration time(ServicePoint hospital, PopulationCell home) {
        return null; // TODO
    }

    /** Step 1: the hospital with the shortest drive. */
    static ServicePoint nearest(List<ServicePoint> hospitals, PopulationCell home) {
        return null; // TODO
    }

    /** Step 2: for every square, its nearest hospital. */
    static Map<PopulationCell, ServicePoint> plan(List<ServicePoint> hospitals) {
        return null; // TODO
    }

    /** Step 2: which part of the people has a drive of at most this long. */
    static double partWithin(Map<PopulationCell, ServicePoint> plan, Duration longest) {
        return 0; // TODO
    }

    /** Step 2: the home with the longest drive. */
    static PopulationCell farthest(Map<PopulationCell, ServicePoint> plan) {
        return null; // TODO
    }

    /** Step 3: how many people live closest to each hospital. */
    static Map<ServicePoint, Integer> peopleOf(Map<PopulationCell, ServicePoint> plan) {
        return null; // TODO
    }

    /** Step 4: where the people of this hospital go, if it has no bed left. */
    static Map<ServicePoint, Integer> instead(Map<PopulationCell, ServicePoint> plan, ServicePoint full) {
        return null; // TODO
    }

    /** Step 4: how much longer everybody drives together, if each of them has to go once. */
    static Duration extraTime(Map<PopulationCell, ServicePoint> plan, ServicePoint full) {
        return null; // TODO
    }

    /** Step 5: all patients come from one town. The nearest hospital fills up first, then the next one. */
    static ServicePoint bedFor(int patient, GeoPlace town) {
        return null; // TODO
    }

    static List<ServicePoint> without(ServicePoint full) {
        List<ServicePoint> others = new ArrayList<>(HOSPITALS);
        others.remove(full);
        return others;
    }

    /** The first hospital with this in its name. */
    static ServicePoint hospital(String name) {
        return HOSPITALS.stream().filter(hospital -> hospital.name().contains(name)).findFirst().orElseThrow();
    }

    static int people(List<PopulationCell> squares) {
        return squares.stream().mapToInt(PopulationCell::people).sum();
    }

    static double minutes(Duration time) {
        return time.getInUnit(Duration.Unit.min);
    }

    /** Step 2: how long the drive is from every square. */
    static SimpleMap timeMap(String title, Map<PopulationCell, ServicePoint> plan) {
        SimpleMap map = new SimpleMap(title);
        map.addGrid("Drive to intensive care", COUNTRY.grid(cell -> plan.containsKey(cell)
                ? minutes(time(plan.get(cell), cell)) : Double.NaN), ColorScale.of(0, 60, "min"));
        thanks(map);
        return map;
    }

    /** Step 3: a color for the area of every hospital. Two areas next to each other can have the same color by chance. */
    static SimpleMap areaMap(Map<PopulationCell, ServicePoint> plan) {
        SimpleMap map = new SimpleMap("Which intensive care is the nearest?");
        map.addGrid("The areas of the hospitals", COUNTRY.grid(cell -> plan.containsKey(cell)
                ? HOSPITALS.indexOf(plan.get(cell)) * 29 % HOSPITALS.size() : Double.NaN), ColorScale.of(0, HOSPITALS.size(), ""));
        thanks(map);
        return map;
    }

    private static void thanks(SimpleMap map) {
        map.addSource("Residents: © CBS", "https://www.cbs.nl");
        map.addSource("Hospitals: RIVM", "https://www.vzinfo.nl");
    }
}
