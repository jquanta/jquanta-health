package jquanta.health.exercises.level3;

import jquanta.common.charts.SimpleChart;
import jquanta.common.charts.Slider;
import jquanta.common.maps.ColorScale;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.SimpleMap;
import jquanta.health.care.PopulationCell;
import jquanta.health.epidemics.Admissions;
import jquanta.health.epidemics.District;
import jquanta.health.epidemics.SirState;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Length;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * Solution of the exercise in exercises/docs/level-3/1_an_epidemic_on_the_map.
 */
public class EpidemicOnTheMap {

    static final List<District> DISTRICTS = District.of(PopulationCell.ofRows("/data/netherlands/cbs/people.txt"));
    static final double PEOPLE = DISTRICTS.stream().mapToInt(District::people).sum();

    /** How many others one person infects, if nobody is immune and nobody does anything. */
    static final double INFECTS = 2.4;
    static final Duration CONTAGIOUS = new Duration(6.5, Duration.Unit.day);
    static final Duration DAY = new Duration(1, Duration.Unit.day);
    /** Which part of all contacts is outside your own square, on a normal day. This is our choice. */
    static final double AWAY = 0.10;

    static final GeoPlace TILBURG = new GeoPlace(51.56, 5.08);
    static final int FIRST_CONTAGIOUS = 100;
    static final int DAYS = 300;

    static final Map<String, GeoPlace> TOWNS = towns();

    /** What people do on one day: which part of their normal contacts they have, and which part of those is far from home. */
    record Rules(double contacts, double away) {

        static final Rules NORMAL = new Rules(1, AWAY);
    }

    public static void main(String[] args) {
        // Step 1
        double[] visits = visits(index(TILBURG));
        List<Integer> most = byVisits(visits);
        for (int i : most.subList(0, 3)) {
            System.out.printf("From Tilburg to %s, %d people: %.1f%%%n", DISTRICTS.get(i).center(), DISTRICTS.get(i).people(), 100 * visits[i]);
        }
        for (Map.Entry<String, GeoPlace> town : TOWNS.entrySet()) {
            System.out.printf("From Tilburg to %s: %.2f%%%n", town.getKey(), 100 * visits[index(town.getValue())]);
        }

        // Step 2 and 3
        List<SirState[]> normal = epidemic(day -> Rules.NORMAL);
        print("Nobody does anything", normal);
        spreadMap("An epidemic from Tilburg", normal).show();
        townChart(normal).show();

        // Step 4
        Map<String, IntFunction<Rules>> plans = plans();
        SimpleChart chart = new SimpleChart("Close the roads, or meet fewer people?");
        chart.setXAxis("Time (days)");
        chart.setYAxis("Contagious (% of all people)");
        plans.forEach((name, rules) -> {
            List<SirState[]> days = epidemic(rules);
            print(name, days);
            for (int day = 0; day <= 200; day++) {
                chart.addPoint(name, day, 100 * contagious(days.get(day)) / PEOPLE);
            }
        });
        chart.show();
        print("99% less travel from day 1", epidemic(day -> new Rules(1, AWAY / 100)));

        // Step 5
        Map<String, LocalDate> reached = reached(5);
        reached.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue()));
        ADMISSIONS.stream().filter(row -> row.day().equals(LocalDate.of(2020, 4, 9)))
                .sorted(Comparator.comparingDouble(Admissions::per100000).reversed())
                .forEach(row -> System.out.printf("%s: %.0f for every 100,000%n", row.province(), row.per100000()));
        System.out.println("The model, in the same order of towns: " + reachedInModel(normal));
        provinceChart().show();

        // Extra challenges
        for (String town : List.of("Groningen", "Amsterdam")) {
            print("From " + town, epidemic(TOWNS.get(town), day -> Rules.NORMAL));
        }
        double[] south = new double[DISTRICTS.size()];
        Arrays.setAll(south, i -> isInTheSouth(i) ? 0.5 : 1);
        List<SirState[]> onlySouth = epidemicWithRegions(day -> day < 20 ? ALL_CONTACTS : south);
        print("Only the south, from day 20", onlySouth);
        for (boolean inSouth : new boolean[] {true, false}) {
            System.out.printf("%s: infected %.1f%%, without a plan %.1f%%. Busiest day %d, and %d%n", inSouth ? "South" : "Others",
                    100 * infected(onlySouth, inSouth), 100 * infected(normal, inSouth), busiestDay(onlySouth, inSouth),
                    busiestDay(normal, inSouth));
        }
        for (int start : new int[] {1, 3, 10}) {
            System.out.printf("Start with %d people: dies out in %.1f%% of the runs%n", start,
                    100 * diesOut(start, 20_000, new Random()));
        }
    }

    /** Extra challenge: everybody has all of their normal contacts, in every square. */
    static final double[] ALL_CONTACTS = DISTRICTS.stream().mapToDouble(district -> 1).toArray();

    /** Extra challenge: does this square lie within 60 kilometers of Tilburg? */
    static boolean isInTheSouth(int square) {
        return DISTRICTS.get(square).center().distanceTo(TILBURG).getInUnit(Length.Unit.km) <= 60;
    }

    /** Extra challenge: which part of the contacts people have can be different in every square. */
    static List<SirState[]> epidemicWithRegions(IntFunction<double[]> contacts) {
        SirState[] today = start(TILBURG);
        List<SirState[]> days = new ArrayList<>();
        for (int day = 0; day <= DAYS; day++) {
            days.add(today);
            today = next(today, contacts.apply(day));
        }
        return days;
    }

    /** People who meet half as many others are also met half as often. So they count for half, everywhere. */
    static SirState[] next(SirState[] today, double[] contacts) {
        int squares = today.length;
        double[] contagious = new double[squares];
        double[] people = new double[squares];
        for (int from = 0; from < squares; from++) {
            for (int to = 0; to < squares; to++) {
                double part = contacts[from] * (from == to ? 1 - AWAY : AWAY * VISITS[from][to]);
                contagious[to] += part * today[from].contagious();
                people[to] += part * today[from].people();
            }
        }
        SirState[] tomorrow = new SirState[squares];
        for (int home = 0; home < squares; home++) {
            double met = 0;
            for (int to = 0; to < squares; to++) {
                met += (home == to ? 1 - AWAY : AWAY * VISITS[home][to]) * contagious[to] / people[to];
            }
            tomorrow[home] = today[home].next(INFECTS * contacts[home] * DAY.divide(CONTAGIOUS).si * met, CONTAGIOUS);
        }
        return tomorrow;
    }

    /** Which part of the people in the south, or of all others, was infected up to the last day. */
    static double infected(List<SirState[]> days, boolean inSouth) {
        int[] squares = squares(inSouth);
        return 1 - Arrays.stream(squares).mapToDouble(i -> days.getLast()[i].notInfected()).sum()
                / Arrays.stream(squares).mapToDouble(i -> days.getLast()[i].people()).sum();
    }

    static int busiestDay(List<SirState[]> days, boolean inSouth) {
        int[] squares = squares(inSouth);
        return IntStream.range(0, days.size()).boxed().max(Comparator.comparingDouble(
                day -> Arrays.stream(squares).mapToDouble(i -> days.get(day)[i].contagious()).sum())).orElseThrow();
    }

    private static int[] squares(boolean inSouth) {
        return IntStream.range(0, DISTRICTS.size()).filter(i -> isInTheSouth(i) == inSouth).toArray();
    }

    /**
     * Extra challenge: in which part of the runs the epidemic dies out by itself. Every contagious person infects others by chance,
     * and gets better by chance. With 100 contagious people, it doesn't die out anymore.
     */
    static double diesOut(int start, int times, Random random) {
        double partOfADay = DAY.divide(CONTAGIOUS).si;
        double nobody = Math.exp(-INFECTS * partOfADay);
        int gone = 0;
        for (int i = 0; i < times; i++) {
            int contagious = start;
            while (contagious > 0 && contagious < 100) {
                int tomorrow = 0;
                for (int person = 0; person < contagious; person++) {
                    for (double product = random.nextDouble(); product > nobody; product *= random.nextDouble()) {
                        tomorrow++;
                    }
                    tomorrow += random.nextDouble() < partOfADay ? 0 : 1;
                }
                contagious = tomorrow;
            }
            gone += contagious == 0 ? 1 : 0;
        }
        return (double) gone / times;
    }

    /** Step 1: for the people of one square, which part of their contacts outside it is in every other square. */
    static double[] visits(int home) {
        double[] pull = new double[DISTRICTS.size()];
        for (int i = 0; i < pull.length; i++) {
            if (i != home) {
                double km = DISTRICTS.get(home).center().distanceTo(DISTRICTS.get(i).center()).getInUnit(Length.Unit.km);
                pull[i] = DISTRICTS.get(i).people() / (km * km);
            }
        }
        double sum = Arrays.stream(pull).sum();
        return Arrays.stream(pull).map(one -> one / sum).toArray();
    }

    /** Step 1 for every square. We calculate this only once, because it never changes. */
    static final double[][] VISITS = IntStream.range(0, DISTRICTS.size()).mapToObj(EpidemicOnTheMap::visits)
            .toArray(double[][]::new);

    /** Step 2: which part of the people that you meet in every square is contagious: residents and visitors together. */
    static double[] contagiousPart(SirState[] today, double away) {
        double[] contagious = new double[today.length];
        double[] people = new double[today.length];
        for (int from = 0; from < today.length; from++) {
            for (int to = 0; to < today.length; to++) {
                double part = from == to ? 1 - away : away * VISITS[from][to];
                contagious[to] += part * today[from].contagious();
                people[to] += part * today[from].people();
            }
        }
        double[] result = new double[today.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = contagious[i] / people[i];
        }
        return result;
    }

    /** Step 2: one day later, in every square. */
    static SirState[] next(SirState[] today, Rules rules) {
        double[] part = contagiousPart(today, rules.away());
        double risk = INFECTS * rules.contacts() * DAY.divide(CONTAGIOUS).si;
        SirState[] tomorrow = new SirState[today.length];
        for (int home = 0; home < today.length; home++) {
            double met = (1 - rules.away()) * part[home];
            for (int to = 0; to < today.length; to++) {
                met += rules.away() * VISITS[home][to] * part[to];
            }
            tomorrow[home] = today[home].next(risk * met, CONTAGIOUS);
        }
        return tomorrow;
    }

    /** Step 2: every day of the epidemic. The rules can be different on every day. */
    static List<SirState[]> epidemic(IntFunction<Rules> rules) {
        return epidemic(TILBURG, rules);
    }

    /** The first day: nobody is contagious, only 100 people in this town. */
    static SirState[] start(GeoPlace town) {
        SirState[] today = new SirState[DISTRICTS.size()];
        for (int i = 0; i < today.length; i++) {
            today[i] = SirState.start(DISTRICTS.get(i).people(), 0);
        }
        int start = index(town);
        today[start] = SirState.start(DISTRICTS.get(start).people(), FIRST_CONTAGIOUS);
        return today;
    }

    static List<SirState[]> epidemic(GeoPlace town, IntFunction<Rules> rules) {
        SirState[] today = start(town);
        List<SirState[]> days = new ArrayList<>();
        for (int day = 0; day <= DAYS; day++) {
            days.add(today);
            today = next(today, rules.apply(day));
        }
        return days;
    }

    /** Step 4: from day 30 on, people do something. */
    static Map<String, IntFunction<Rules>> plans() {
        Map<String, IntFunction<Rules>> plans = new LinkedHashMap<>();
        plans.put("Nobody does anything", day -> Rules.NORMAL);
        plans.put("90% less travel from day 30", day -> day < 30 ? Rules.NORMAL : new Rules(1, AWAY / 10));
        plans.put("90% less travel from day 1", day -> new Rules(1, AWAY / 10));
        plans.put("25% fewer contacts from day 30", day -> day < 30 ? Rules.NORMAL : new Rules(0.75, AWAY));
        plans.put("50% fewer contacts from day 30", day -> day < 30 ? Rules.NORMAL : new Rules(0.5, AWAY));
        return plans;
    }

    /** Step 3: the first day on which one in 1000 people there is contagious. -1 if it never happens. */
    static int arrival(List<SirState[]> days, GeoPlace place) {
        int square = index(place);
        for (int day = 0; day < days.size(); day++) {
            if (days.get(day)[square].contagiousPart() >= 0.001) {
                return day;
            }
        }
        return -1;
    }

    /** Step 3: the day with the most contagious people. */
    static int busiestDay(List<SirState[]> days) {
        int best = 0;
        for (int day = 1; day < days.size(); day++) {
            if (contagious(days.get(day)) > contagious(days.get(best))) {
                best = day;
            }
        }
        return best;
    }

    static double contagious(SirState[] day) {
        return Arrays.stream(day).mapToDouble(SirState::contagious).sum();
    }

    /** Which part of all people was infected, up to the last day. */
    static double infected(List<SirState[]> days) {
        return 1 - Arrays.stream(days.getLast()).mapToDouble(SirState::notInfected).sum() / PEOPLE;
    }

    /** The number of the square with this place. */
    static int index(GeoPlace place) {
        for (int i = 0; i < DISTRICTS.size(); i++) {
            if (DISTRICTS.get(i).contains(place)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Nobody lives around " + place);
    }

    static final List<Admissions> ADMISSIONS = Admissions.fromResource("/data/netherlands/coronawatchnl/admissions.csv");

    /** Step 5: for every province, the first day with at least this many patients for every 100,000 people. */
    static Map<String, LocalDate> reached(double per100000) {
        Map<String, LocalDate> first = new LinkedHashMap<>();
        for (Admissions row : ADMISSIONS) {
            if (row.per100000() >= per100000) {
                first.merge(row.province(), row.day(), (one, other) -> one.isBefore(other) ? one : other);
            }
        }
        return first;
    }

    private static Map<String, Integer> reachedInModel(List<SirState[]> days) {
        Map<String, Integer> result = new LinkedHashMap<>();
        TOWNS.forEach((name, place) -> result.put(name, arrival(days, place)));
        return result;
    }

    private static List<Integer> byVisits(double[] visits) {
        return IntStream.range(0, visits.length).boxed()
                .sorted(Comparator.comparingDouble((Integer i) -> -visits[i])).toList();
    }

    private static Map<String, GeoPlace> towns() {
        Map<String, GeoPlace> towns = new LinkedHashMap<>();
        towns.put("Tilburg", TILBURG);
        towns.put("Eindhoven", new GeoPlace(51.44, 5.47));
        towns.put("Maastricht", new GeoPlace(50.85, 5.69));
        towns.put("Rotterdam", new GeoPlace(51.92, 4.48));
        towns.put("Amsterdam", new GeoPlace(52.37, 4.90));
        towns.put("Groningen", new GeoPlace(53.22, 6.57));
        return towns;
    }

    static void print(String name, List<SirState[]> days) {
        int peak = busiestDay(days);
        System.out.printf("%s: most contagious on day %d, %.1f%% of all people. Infected in the end: %.1f%%. Arrival %s%n", name, peak,
                100 * contagious(days.get(peak)) / PEOPLE, 100 * infected(days), reachedInModel(days));
    }

    /** Step 3: a map with a slider for the day. */
    static SimpleMap spreadMap(String title, List<SirState[]> days) {
        SimpleMap map = new SimpleMap(title);
        Slider day = map.addSlider("Day", 0, 120, 45, "");
        map.addGrid("Contagious", () -> grid(days.get((int) Math.round(day.value()))), ColorScale.of(0, 25, "%"));
        map.addInfo("Contagious", () -> String.format("%,.0f people", contagious(days.get((int) Math.round(day.value())))));
        map.addPlace("Tilburg", TILBURG);
        map.addSource("Residents: © CBS", "https://www.cbs.nl");
        return map;
    }

    static GeoGrid grid(SirState[] day) {
        Map<District, SirState> states = new HashMap<>();
        for (int i = 0; i < day.length; i++) {
            states.put(DISTRICTS.get(i), day[i]);
        }
        return District.grid(DISTRICTS, district -> 100 * states.get(district).contagiousPart());
    }

    /** Step 3: when the wave comes to every town. */
    static SimpleChart townChart(List<SirState[]> days) {
        SimpleChart chart = new SimpleChart("The same wave, on another day");
        chart.setXAxis("Time (days)");
        chart.setYAxis("Contagious (% of the people there)");
        for (String town : List.of("Tilburg", "Rotterdam", "Groningen")) {
            int square = index(TOWNS.get(town));
            for (int day = 0; day <= 120; day++) {
                chart.addPoint(town, day, 100 * days.get(day)[square].contagiousPart());
            }
        }
        return chart;
    }

    /** Step 5: the real first wave. */
    static SimpleChart provinceChart() {
        SimpleChart chart = new SimpleChart("Patients with COVID-19 in a hospital, spring of 2020");
        chart.setXAxis("Day of March (32 is 1 April)");
        chart.setYAxis("Patients since the start, for every 100,000 people");
        for (String province : List.of("Noord-Brabant", "Limburg", "Zuid-Holland", "Noord-Holland", "Groningen")) {
            for (Admissions row : ADMISSIONS) {
                if (row.province().equals(province)) {
                    chart.addPoint(province, LocalDate.of(2020, 2, 29).until(row.day(), ChronoUnit.DAYS), row.per100000());
                }
            }
        }
        return chart;
    }
}
