package jquanta.health.exercises.level2;

import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.SimpleMap;
import jquanta.health.care.PopulationCell;
import jquanta.health.care.Region;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.*;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;
import java.util.stream.Stream;

/**
 * Exercise: Where do you put five ambulance stations?
 *
 * The assignment is in exercises/docs/level-2/3_ambulance_stations/ambulance_stations.md. Every method below that says TODO
 * is yours to finish.
 */
public class AmbulanceStations {

    static final Region ZEELAND = Region.fromResources("/data/netherlands/cbs/squares_zeeland.csv",
            "/data/netherlands/openstreetmap/bridges_zeeland.csv");
    /** All squares where people live. */
    static final List<PopulationCell> HOMES = ZEELAND.cells().stream().filter(cell -> cell.people() > 0).toList();
    /** All villages and towns. A station comes in one of them. */
    static final List<ServicePoint> VILLAGES = ServicePoint.fromResource(
            "/data/netherlands/openstreetmap/villages_zeeland.csv");

    /** An ambulance with its siren on. */
    static final Speed SPEED = new Speed(60, Speed.Unit.km_h);
    /** The Dutch rule: an ambulance reaches somebody in danger with a drive of at most 12 minutes. */
    static final Duration IN_TIME = new Duration(12, Duration.Unit.min);

    // TODO Step 1: choose five villages or towns
    static final List<ServicePoint> BY_HAND = villages("Middelburg");

    public static void main(String[] args) {
        peopleMap(BY_HAND).show();

        // Your program starts here
    }

    /** The villages and towns with these names. This one is ready for you. */
    static List<ServicePoint> villages(String... names) {
        return Stream.of(names).map(name -> VILLAGES.stream().filter(village -> village.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no " + name + " in Zeeland."))).toList();
    }

    /** Step 2: from the station to the middle of the square, as the crow flies. In step 3, you change it. */
    static Length distance(ServicePoint station, PopulationCell home) {
        // TODO
        return null;
    }

    /** Step 2: how long does an ambulance drive over this distance? */
    static Duration driveTime(Length distance) {
        // TODO
        return null;
    }

    /** Step 2: the station with the shortest way to this square. */
    static ServicePoint nearest(List<ServicePoint> stations, PopulationCell home) {
        // TODO
        return null;
    }

    /** Step 2: the drive from the nearest station. */
    static Duration timeTo(List<ServicePoint> stations, PopulationCell home) {
        // TODO
        return null;
    }

    /** Step 2: how many people live in the squares that an ambulance reaches in time? */
    static int peopleInTime(List<ServicePoint> stations) {
        // TODO
        return 0;
    }

    /** Step 4: how many people live in the squares that are closest to this station? */
    static int peopleOf(ServicePoint station, List<ServicePoint> stations) {
        // TODO
        return 0;
    }

    /** Step 5: of all villages, the one that gives the highest score together with the stations that you already have. */
    static ServicePoint bestNext(List<ServicePoint> stations, ToDoubleFunction<List<ServicePoint>> score) {
        // TODO
        return null;
    }

    /** Step 5: start with nothing, and add the best next station again and again. */
    static List<ServicePoint> greedy(int count, ToDoubleFunction<List<ServicePoint>> score) {
        // TODO
        return null;
    }

    /**
     * This one is ready, as soon as your bestNext works. It takes one station away and puts it back on the best place, until
     * nothing gets better.
     */
    static List<ServicePoint> improve(List<ServicePoint> start, ToDoubleFunction<List<ServicePoint>> score) {
        List<ServicePoint> stations = new ArrayList<>(start);
        boolean better = true;
        while (better) {
            better = false;
            for (int i = 0; i < stations.size(); i++) {
                List<ServicePoint> others = new ArrayList<>(stations);
                others.remove(i);
                List<ServicePoint> plan = new ArrayList<>(others);
                plan.add(i, bestNext(others, score));
                if (score.applyAsDouble(plan) > score.applyAsDouble(stations)) {
                    stations = plan;
                    better = true;
                }
            }
        }
        return stations;
    }

    /** Step 6: the average over all people, not over all squares. */
    static Duration averageTime(List<ServicePoint> stations) {
        // TODO
        return null;
    }

    /** Step 6: the people who wait the longest. */
    static Duration longestTime(List<ServicePoint> stations) {
        // TODO
        return null;
    }

    /** Step 1: where do the people live? This one is ready for you. */
    static SimpleMap peopleMap(List<ServicePoint> stations) {
        SimpleMap map = emptyMap("Where do the people of Zeeland live?", stations);
        GeoGrid people = ZEELAND.grid(cell -> cell.people() > 0 ? cell.people() : Double.NaN);
        map.addGrid("People in a square of 500 by 500 meters", people, ColorScale.of(0, 1_500, "people"));
        return map;
    }

    /** Step 3: how long does an ambulance drive to every square? */
    static SimpleMap timeMap(String name, List<ServicePoint> stations) {
        SimpleMap map = emptyMap(name + ": how long is the drive?", stations);
        // TODO: add the minutes of every square
        return map;
    }

    /** The map gives the same colors to the places, in this order. */
    static final List<Color> COLORS = List.of(new Color(0xC8452F), new Color(0x1F5FA8), new Color(0x2F8F4E),
            new Color(0x8E44AD), new Color(0xD98200));

    /** Step 4: every station gets all squares that are closer to it than to the others. */
    static SimpleMap zoneMap(String name, List<ServicePoint> stations) {
        SimpleMap map = emptyMap(name + ": who comes from where?", stations);
        // TODO: add the squares of every station
        return map;
    }

    /** A map with only the stations. */
    static SimpleMap emptyMap(String title, List<ServicePoint> stations) {
        SimpleMap map = new SimpleMap(title);
        for (ServicePoint station : stations) {
            map.addPlace(station.name(), station.place());
        }
        map.addSource("Residents and squares: © CBS", "https://www.cbs.nl");
        return map;
    }
}
