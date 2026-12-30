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

/** Solution of the exercise in exercises/docs/level-2/3_ambulance_stations/ambulance_stations.md. */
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

    /** Step 1: five places, chosen by hand. */
    static final List<ServicePoint> BY_HAND = villages("Middelburg", "Goes", "Terneuzen", "Zierikzee", "Oostburg");

    public static void main(String[] args) {
        // Step 1
        peopleMap(BY_HAND).show();
        System.out.println(ZEELAND.people() + " people in " + HOMES.size() + " squares");

        // Step 2 and 3
        System.out.println("As the crow flies: " + percent(peopleInTimeStraight(BY_HAND)));
        System.out.println("Over land: " + percent(peopleInTime(BY_HAND)));
        ServicePoint vlissingen = villages("Vlissingen").getFirst();
        PopulationCell breskens = ZEELAND.cellAt(villages("Breskens").getFirst().place());
        System.out.println("Vlissingen to Breskens: " + km(vlissingen.place().distanceTo(breskens.center())) + " km or "
                + km(distance(vlissingen, breskens)) + " km");
        timeMap("By hand", BY_HAND).show();

        // Step 4
        zoneMap("By hand", BY_HAND).show();
        for (ServicePoint station : BY_HAND) {
            System.out.println(station.name() + ": " + peopleOf(station, BY_HAND) + " people");
        }

        // Step 5
        List<ServicePoint> greedy = greedy(5, AmbulanceStations::peopleInTime);
        for (int i = 1; i <= 5; i++) {
            System.out.println(i + " stations: " + percent(peopleInTime(greedy.subList(0, i))));
        }
        timeMap("Greedy", greedy).show();
        print("Greedy", greedy);
        print("Improved", improve(BY_HAND, AmbulanceStations::peopleInTime));

        // Step 6
        print("By hand", BY_HAND);
        print("Shortest average", improve(BY_HAND, stations -> -averageTime(stations).si));
        print("Nobody too far", improve(BY_HAND, stations -> -longestTime(stations).si));

        // Extra challenges
        List<ServicePoint> many = greedy(12, AmbulanceStations::peopleInTime);
        for (int i = 6; i <= many.size(); i++) {
            System.out.println(i + " stations: " + percent(peopleInTime(many.subList(0, i))));
        }
        print("Ten stations", many.subList(0, 10));
        Duration eight = new Duration(8, Duration.Unit.min);
        List<ServicePoint> eightMinutes = greedy(10, stations -> peopleWithin(eight, stations));
        System.out.println("In 8 minutes: " + percent(peopleWithin(eight, BY_HAND)) + ", the best ten "
                + percent(peopleWithin(eight, eightMinutes)));
        ToDoubleFunction<List<ServicePoint>> average = stations -> -averageTime(stations).si;
        print("Three swimming pools", improve(greedy(3, average), average));
        ToDoubleFunction<List<ServicePoint>> longest = stations -> -longestTime(stations).si;
        print("Two hospitals", improve(greedy(2, longest), longest));
        print("Two hospitals, the shortest average", improve(greedy(2, average), average));
    }

    /** The villages and towns with these names. */
    static List<ServicePoint> villages(String... names) {
        return Stream.of(names).map(name -> VILLAGES.stream().filter(village -> village.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no " + name + " in Zeeland."))).toList();
    }

    /** Step 2: from the station to the middle of the square. Step 3: not as the crow flies, but over land. */
    static Length distance(ServicePoint station, PopulationCell home) {
        return ZEELAND.overLand(station.place(), home);
    }

    /** Step 2: how long does an ambulance drive over this distance? */
    static Duration driveTime(Length distance) {
        return distance.divide(SPEED);
    }

    /** Step 2: the station with the shortest way to this square. */
    static ServicePoint nearest(List<ServicePoint> stations, PopulationCell home) {
        ServicePoint best = stations.getFirst();
        for (ServicePoint station : stations) {
            if (distance(station, home).si < distance(best, home).si) {
                best = station;
            }
        }
        return best;
    }

    /** Step 2: the drive from the nearest station. */
    static Duration timeTo(List<ServicePoint> stations, PopulationCell home) {
        return driveTime(distance(nearest(stations, home), home));
    }

    /** Step 2: how many people live in the squares that an ambulance reaches in time? */
    static int peopleInTime(List<ServicePoint> stations) {
        return peopleWithin(IN_TIME, stations);
    }

    static int peopleWithin(Duration longest, List<ServicePoint> stations) {
        int people = 0;
        for (PopulationCell home : HOMES) {
            if (timeTo(stations, home).si <= longest.si) {
                people += home.people();
            }
        }
        return people;
    }

    /** Step 2, before you change the distance in step 3. */
    static int peopleInTimeStraight(List<ServicePoint> stations) {
        return HOMES.stream().filter(home -> stations.stream().anyMatch(
                station -> driveTime(station.place().distanceTo(home.center())).si <= IN_TIME.si))
                .mapToInt(PopulationCell::people).sum();
    }

    /** Step 4: how many people live in the squares that are closest to this station? */
    static int peopleOf(ServicePoint station, List<ServicePoint> stations) {
        int people = 0;
        for (PopulationCell home : HOMES) {
            if (nearest(stations, home).equals(station)) {
                people += home.people();
            }
        }
        return people;
    }

    /** Step 5: of all villages, the one that gives the highest score together with the stations that you already have. */
    static ServicePoint bestNext(List<ServicePoint> stations, ToDoubleFunction<List<ServicePoint>> score) {
        ServicePoint best = null;
        double highest = Double.NEGATIVE_INFINITY;
        for (ServicePoint village : VILLAGES) {
            List<ServicePoint> plan = new ArrayList<>(stations);
            plan.add(village);
            double points = score.applyAsDouble(plan);
            if (points > highest) {
                highest = points;
                best = village;
            }
        }
        return best;
    }

    /** Step 5: start with nothing, and add the best next station again and again. */
    static List<ServicePoint> greedy(int count, ToDoubleFunction<List<ServicePoint>> score) {
        List<ServicePoint> stations = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            stations.add(bestNext(stations, score));
        }
        return stations;
    }

    /** Take one station away and put it back on the best place, until nothing gets better. */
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
        double sum = 0;
        for (PopulationCell home : HOMES) {
            sum += timeTo(stations, home).si * home.people();
        }
        return new Duration(sum / ZEELAND.people(), Duration.Unit.s);
    }

    /** Step 6: the people who wait the longest. */
    static Duration longestTime(List<ServicePoint> stations) {
        double longest = 0;
        for (PopulationCell home : HOMES) {
            longest = Math.max(longest, timeTo(stations, home).si);
        }
        return new Duration(longest, Duration.Unit.s);
    }

    /** Step 1: where do the people live? */
    static SimpleMap peopleMap(List<ServicePoint> stations) {
        SimpleMap map = emptyMap("Where do the people of Zeeland live?", stations);
        GeoGrid people = ZEELAND.grid(cell -> cell.people() > 0 ? cell.people() : Double.NaN);
        map.addGrid("People in a square of 500 by 500 meters", people, ColorScale.of(0, 1_500, "people"));
        return map;
    }

    /** Step 3: how long does an ambulance drive to every square? */
    static SimpleMap timeMap(String name, List<ServicePoint> stations) {
        SimpleMap map = emptyMap(name + ": how long is the drive?", stations);
        GeoGrid minutes = ZEELAND.grid(cell -> timeTo(stations, cell).getInUnit(Duration.Unit.min));
        map.addGrid("Drive of the ambulance", minutes, ColorScale.of(0, 36, "min"));
        map.addInfo("In time", percent(peopleInTime(stations)));
        return map;
    }

    /** The map gives the same colors to the places, in this order. */
    static final List<Color> COLORS = List.of(new Color(0xC8452F), new Color(0x1F5FA8), new Color(0x2F8F4E),
            new Color(0x8E44AD), new Color(0xD98200));

    /** Step 4: every station gets all squares that are closer to it than to the others. */
    static SimpleMap zoneMap(String name, List<ServicePoint> stations) {
        SimpleMap map = emptyMap(name + ": who comes from where?", stations);
        for (int i = 0; i < stations.size(); i++) {
            ServicePoint station = stations.get(i);
            List<PopulationCell> zone = ZEELAND.cells().stream().filter(cell -> nearest(stations, cell).equals(station)).toList();
            map.addArea("From " + station.name(), Region.outline(zone), COLORS.get(i % COLORS.size()));
        }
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

    private static void print(String name, List<ServicePoint> stations) {
        System.out.printf("%s: %s in time, average %.1f min, longest %.0f min%n", name, percent(peopleInTime(stations)),
                averageTime(stations).getInUnit(Duration.Unit.min), longestTime(stations).getInUnit(Duration.Unit.min));
        System.out.println("  " + stations.stream().map(ServicePoint::name).toList());
    }

    /** Such as "78.2%" of all people. */
    static String percent(int people) {
        return String.format("%.1f%%", 100.0 * people / ZEELAND.people());
    }

    static String km(Length length) {
        return String.format("%.1f", length.getInUnit(Length.Unit.km));
    }
}
