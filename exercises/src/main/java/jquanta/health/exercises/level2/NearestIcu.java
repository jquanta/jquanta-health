package jquanta.health.exercises.level2;

import jquanta.common.maps.ColorScale;
import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.health.care.PopulationCell;
import jquanta.health.care.Region;
import jquanta.health.care.ServicePoint;
import org.djunits.quantity.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Solution of the exercise in exercises/docs/level-2/4_the_nearest_icu.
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
        // Step 1
        PopulationCell home = COUNTRY.cellAt(HOME);
        ServicePoint mine = nearest(HOSPITALS, home);
        System.out.printf("%s, %.1f minutes%n", mine.name(), minutes(time(mine, home)));
        PopulationCell cadzand = COUNTRY.cellAt(new GeoPlace(51.368, 3.408));
        System.out.printf("Cadzand: %s, %.1f minutes%n", nearest(HOSPITALS, cadzand).name(),
                minutes(time(nearest(HOSPITALS, cadzand), cadzand)));

        // Step 2
        Map<PopulationCell, ServicePoint> plan = plan(HOSPITALS);
        timeMap("How far is the nearest intensive care?", plan).show();
        System.out.printf("On an island: %d people%n", COUNTRY.people() - people(HOMES));
        System.out.printf("Within 15 minutes %.1f%%, within 30 minutes %.1f%%%n", 100 * partWithin(plan, new Duration(15, Duration.Unit.min)),
                100 * partWithin(plan, HALF_HOUR));
        PopulationCell far = farthest(plan);
        System.out.printf("Farthest: %s, %.0f minutes to %s%n", far.center(), minutes(time(plan.get(far), far)), plan.get(far).name());

        // Step 3
        Map<ServicePoint, Integer> people = peopleOf(plan);
        people.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(entry -> System.out.println(entry.getValue() + " " + entry.getKey().name()));
        areaMap(plan).show();

        // Step 4
        for (String place : List.of("Goes", "Terneuzen", "Den Helder", "Delft", "Emmen")) {
            closed(plan, hospital(place));
        }
        // Calculate the time once for every hospital, and then sort. That is much quicker than to calculate it while you sort
        Map<ServicePoint, Double> extraMinutes = new HashMap<>();
        HOSPITALS.forEach(closed -> extraMinutes.put(closed, minutes(extraTime(plan, closed))));
        extraMinutes.entrySet().stream().sorted(Map.Entry.<ServicePoint, Double>comparingByValue().reversed()).limit(5)
                .forEach(entry -> System.out.printf("Missed the most: %s, %.0f million minutes%n", entry.getKey().name(),
                        entry.getValue() / 1e6));

        // Step 5
        GeoPlace tilburg = hospital("Tilburg").place();
        for (int patient : new int[] {1, 15, 16, 100, 300, 600, 1000, 1140}) {
            ServicePoint bed = bedFor(patient, tilburg);
            System.out.printf("Patient %d: %s, %.0f km%n", patient, bed.name(),
                    COUNTRY.overLand(tilburg, COUNTRY.cellAt(bed.place())).getInUnit(Length.Unit.km));
        }

        // Extra challenges
        PopulationCell extra = bestNewPlace(plan);
        System.out.printf("Hospital 77: %s, %d people more within 15 minutes%n", extra.center(),
                newWithinReach(outside(plan), extra));
        // At 80 km/h, you drive in 15 minutes as far as in 20 minutes at 60 km/h
        System.out.printf("At 80 km/h, within 15 minutes: %.1f%%%n", 100 * partWithin(plan, new Duration(20, Duration.Unit.min)));
        GeoPlace groningen = hospital("Groningen").place();
        ServicePoint bed = bedFor(600, groningen);
        System.out.printf("Patient 600 from Groningen: %s, %.0f km%n", bed.name(),
                COUNTRY.overLand(groningen, COUNTRY.cellAt(bed.place())).getInUnit(Length.Unit.km));
    }

    static final Duration QUARTER = new Duration(15, Duration.Unit.min);

    /** Extra challenge: the homes with a drive of more than 15 minutes. */
    static Set<PopulationCell> outside(Map<PopulationCell, ServicePoint> plan) {
        return HOMES.stream().filter(home -> time(plan.get(home), home).gt(QUARTER)).collect(Collectors.toSet());
    }

    /** Extra challenge: how many of these people have a drive of at most 15 minutes from a new hospital in this square. */
    static int newWithinReach(Set<PopulationCell> outside, PopulationCell place) {
        return people(COUNTRY.within(place.center(), SPEED.multiply(QUARTER))
                .stream().filter(outside::contains).toList());
    }

    /** A square, and how many people live in the circle around it. */
    private record Circle(PopulationCell square, int people) {
    }

    /**
     * Extra challenge: the best square for one more hospital. The way over land is never shorter than a straight line. So first
     * count the people in a circle around every square, which is quick. The best square can't have fewer people in its circle
     * than a square that we already know has within reach. So the slow part, the way over land, is left for a few squares only.
     */
    static PopulationCell bestNewPlace(Map<PopulationCell, ServicePoint> plan) {
        Set<PopulationCell> outside = outside(plan);
        List<PopulationCell> homes = List.copyOf(outside);
        // Billions of steps: with the numbers in arrays, they are next to each other in the memory, and that is much quicker
        double[] x = homes.stream().mapToDouble(home -> home.corner().x()).toArray();
        double[] y = homes.stream().mapToDouble(home -> home.corner().y()).toArray();
        int[] people = homes.stream().mapToInt(PopulationCell::people).toArray();
        List<Circle> circles = SQUARES.parallelStream()
                .map(square -> new Circle(square, peopleInCircle(x, y, people, square.corner())))
                .sorted(Comparator.comparingInt(Circle::people).reversed()).toList();
        int found = circles.stream().limit(10).mapToInt(circle -> newWithinReach(outside, circle.square())).max().orElseThrow();
        List<PopulationCell> left = circles.stream().filter(circle -> circle.people() >= found).map(Circle::square).toList();
        return left.parallelStream().max(Comparator.comparingInt(square -> newWithinReach(outside, square))).orElseThrow();
    }

    /** How many of these people live within 15 kilometers of this corner, and a tiny bit more, to be safe. */
    private static int peopleInCircle(double[] x, double[] y, int[] people, DutchGrid corner) {
        double radius = 1.001 * SPEED.multiply(QUARTER).si;
        int sum = 0;
        for (int i = 0; i < people.length; i++) {
            double east = x[i] - corner.x();
            double north = y[i] - corner.y();
            sum += east * east + north * north <= radius * radius ? people[i] : 0;
        }
        return sum;
    }

    /** Step 1: the drive over land. */
    static Duration time(ServicePoint hospital, PopulationCell home) {
        return COUNTRY.overLand(hospital.place(), home).divide(SPEED);
    }

    /** Step 1: the hospital with the shortest drive. */
    static ServicePoint nearest(List<ServicePoint> hospitals, PopulationCell home) {
        return hospitals.stream().min(Comparator.comparingDouble(hospital -> time(hospital, home).si)).orElseThrow();
    }

    /** Step 2: for every square, its nearest hospital. */
    static Map<PopulationCell, ServicePoint> plan(List<ServicePoint> hospitals) {
        Map<PopulationCell, ServicePoint> plan = new HashMap<>();
        for (PopulationCell square : SQUARES) {
            plan.put(square, nearest(hospitals, square));
        }
        return plan;
    }

    /** Step 2: which part of the people has a drive of at most this long. */
    static double partWithin(Map<PopulationCell, ServicePoint> plan, Duration longest) {
        List<PopulationCell> inTime = HOMES.stream().filter(home -> time(plan.get(home), home).le(longest)).toList();
        return (double) people(inTime) / people(HOMES);
    }

    /** Step 2: the home with the longest drive. */
    static PopulationCell farthest(Map<PopulationCell, ServicePoint> plan) {
        return HOMES.stream().max(Comparator.comparingDouble(home -> time(plan.get(home), home).si)).orElseThrow();
    }

    /** Step 3: how many people live closest to each hospital. */
    static Map<ServicePoint, Integer> peopleOf(Map<PopulationCell, ServicePoint> plan) {
        Map<ServicePoint, Integer> people = new HashMap<>();
        for (PopulationCell home : HOMES) {
            people.merge(plan.get(home), home.people(), Integer::sum);
        }
        return people;
    }

    /** Step 4: where the people of this hospital go, if it has no bed left. */
    static Map<ServicePoint, Integer> instead(Map<PopulationCell, ServicePoint> plan, ServicePoint full) {
        List<ServicePoint> others = without(full);
        Map<ServicePoint, Integer> people = new HashMap<>();
        for (PopulationCell home : HOMES) {
            if (plan.get(home).equals(full)) {
                people.merge(nearest(others, home), home.people(), Integer::sum);
            }
        }
        return people;
    }

    /** Step 4: how much longer everybody drives together, if each of them has to go once. */
    static Duration extraTime(Map<PopulationCell, ServicePoint> plan, ServicePoint full) {
        List<ServicePoint> others = without(full);
        double seconds = 0;
        for (PopulationCell home : HOMES) {
            if (plan.get(home).equals(full)) {
                seconds += home.people() * (time(nearest(others, home), home).si - time(full, home).si);
            }
        }
        return new Duration(seconds, Duration.Unit.s);
    }

    /** Step 5: all patients come from one town. The nearest hospital fills up first, then the next one. */
    static ServicePoint bedFor(int patient, GeoPlace town) {
        List<ServicePoint> byDistance = HOSPITALS.stream().sorted(Comparator.comparingDouble(
                hospital -> COUNTRY.overLand(town, COUNTRY.cellAt(hospital.place())).si)).toList();
        return byDistance.get((patient - 1) / BEDS);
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

    private static void closed(Map<PopulationCell, ServicePoint> plan, ServicePoint full) {
        Map<ServicePoint, Integer> instead = instead(plan, full);
        int people = instead.values().stream().mapToInt(Integer::intValue).sum();
        System.out.printf("%s is full: %d people drive %.1f minutes longer, to %s%n", full.name(), people,
                minutes(extraTime(plan, full)) / people, instead.entrySet().stream()
                        .sorted(Map.Entry.<ServicePoint, Integer>comparingByValue().reversed())
                        .map(entry -> entry.getKey().name() + " " + entry.getValue()).toList());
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
