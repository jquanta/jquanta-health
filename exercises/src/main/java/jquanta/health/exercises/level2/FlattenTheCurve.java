package jquanta.health.exercises.level2;

import jquanta.common.charts.SimpleChart;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.IntToDoubleFunction;
import org.djunits.quantity.Duration;

/**
 * Solution of the exercise in exercises/docs/level-2/2_flatten_the_curve.
 */
public class FlattenTheCurve {

    /** How many people are not infected yet, contagious or immune on one day, and how many are in a bed in intensive care. */
    record Day(double notInfected, double contagious, double immune, double inIntensiveCare) {

        /** The next day, if people have this part of their normal contacts: 1 is all of them, 0.5 is half. */
        Day next(double contacts) {
            return next(contacts, INFECTS, IN_INTENSIVE_CARE);
        }

        Day next(double contacts, double infects, Duration inBed) {
            double infected = contagious * infects * contacts * partInOneDay(CONTAGIOUS) * notInfected / PEOPLE;
            double noLongerContagious = contagious * partInOneDay(CONTAGIOUS);
            double arriving = noLongerContagious * NEEDS_INTENSIVE_CARE;
            double leaving = inIntensiveCare * partInOneDay(inBed);
            return new Day(notInfected - infected, contagious + infected - noLongerContagious,
                    immune + noLongerContagious, inIntensiveCare + arriving - leaving);
        }

        /** Some people who are not infected yet become immune by a vaccine. */
        Day vaccinate(double people) {
            double vaccinated = Math.min(people, notInfected);
            return new Day(notInfected - vaccinated, contagious, immune + vaccinated, inIntensiveCare);
        }
    }

    static final double PEOPLE = 17_400_000;
    static final double FIRST_CONTAGIOUS = 1000;
    static final double BEDS = 1150;

    /** How many others one person infects, if nobody is immune and nobody does anything. */
    static final double INFECTS = 2.4;
    static final Duration CONTAGIOUS = new Duration(6.5, Duration.Unit.day);
    static final Duration IN_INTENSIVE_CARE = new Duration(10, Duration.Unit.day);
    /** 4.4% of the infected people go to a hospital, and 30% of those to intensive care. */
    static final double NEEDS_INTENSIVE_CARE = 0.044 * 0.30;

    static final Duration DAY = new Duration(1, Duration.Unit.day);

    public static void main(String[] args) {
        // Step 1 and 2
        List<Day> nothing = epidemic(300, day -> 1);
        SimpleChart people = new SimpleChart("An epidemic, if nobody does anything");
        people.setXAxis("Time (days)");
        people.setYAxis("People (millions)");
        for (int day = 0; day <= 150; day++) {
            people.addPoint("Not infected yet", day, million(nothing.get(day).notInfected()));
            people.addPoint("Contagious", day, million(nothing.get(day).contagious()));
            people.addPoint("Immune", day, million(nothing.get(day).immune()));
        }
        people.show();
        print("Nothing", nothing);

        // Step 3
        SimpleChart curves = new SimpleChart("Flattening the curve");
        curves.setXAxis("Time (days)");
        curves.setYAxis("People in intensive care");
        for (int fewer : new int[] {0, 25, 40, 50}) {
            double contacts = 1 - fewer / 100.0;
            List<Day> days = epidemic(1500, day -> contacts);
            print(fewer + "% fewer contacts", days);
            for (int day = 0; day <= 365; day++) {
                curves.addPoint(fewer == 0 ? "Nothing changes" : fewer + "% fewer contacts", day, days.get(day).inIntensiveCare());
            }
        }
        curves.addPoint("Beds", 0, BEDS);
        curves.addPoint("Beds", 365, BEDS);
        curves.show();
        System.out.println("It fits from " + fewerContactsThatFit() + "% fewer contacts");

        // Step 4
        int latest = latestStart(0.3);
        System.out.println("70% fewer contacts must start at the latest on day " + latest);
        for (int weeks = 0; weeks <= 2; weeks++) {
            int start = latest + 7 * weeks;
            print("Start on day " + start, epidemic(300, day -> day < start ? 1 : 0.3));
        }

        // Step 5
        SimpleChart waves = new SimpleChart("Back to normal after 60 days");
        waves.setXAxis("Time (days)");
        waves.setYAxis("People in intensive care");
        List<Day> stopped = epidemic(400, day -> day < latest || day >= latest + 60 ? 1 : 0.3);
        print("Back to normal after 60 days", stopped);
        for (int day = 0; day <= 250; day++) {
            waves.addPoint("In intensive care", day, stopped.get(day).inIntensiveCare());
        }
        waves.addPoint("Beds", 0, BEDS);
        waves.addPoint("Beds", 250, BEDS);
        waves.show();

        // Extra challenges
        print("20 days in a bed", epidemic(300, (day, today) -> today.next(1, INFECTS, new Duration(20, Duration.Unit.day))));
        List<Integer> starts = new ArrayList<>();
        List<Day> onAndOff = onAndOff(730, starts);
        print("On and off", onAndOff);
        System.out.println(starts.size() + " times fewer contacts in two years, from day " + starts);
        int normal = firstDayBackToNormal();
        for (int day : new int[] {normal, normal - 7}) {
            System.out.printf("A vaccine, and back to normal on day %d: at most %.0f in intensive care, on day %d%n", day,
                    mostBeds(withVaccine(day)), busiestDay(withVaccine(day)));
        }
        print("Flu", epidemic(3000, (day, today) -> today.next(1, 1.3, IN_INTENSIVE_CARE)));
    }

    /** Every day of an epidemic. The function says which part of the normal contacts people have on a day. */
    static List<Day> epidemic(int days, IntToDoubleFunction contacts) {
        return epidemic(days, (day, today) -> today.next(contacts.applyAsDouble(day)));
    }

    /** Every day of an epidemic. The function makes the next day from the number of a day and that day itself. */
    static List<Day> epidemic(int days, BiFunction<Integer, Day, Day> next) {
        List<Day> all = new ArrayList<>();
        Day today = new Day(PEOPLE - FIRST_CONTAGIOUS, FIRST_CONTAGIOUS, 0, 0);
        for (int day = 0; day <= days; day++) {
            all.add(today);
            today = next.apply(day, today);
        }
        return all;
    }

    /** Extra challenge: 70% fewer contacts from 500 people in intensive care on, until there are fewer than 100. */
    static List<Day> onAndOff(int days, List<Integer> starts) {
        boolean[] careful = {false};
        return epidemic(days, (day, today) -> {
            if (!careful[0] && today.inIntensiveCare() > 500) {
                careful[0] = true;
                starts.add(day);
            } else if (today.inIntensiveCare() < 100) {
                careful[0] = false;
            }
            return today.next(careful[0] ? 0.3 : 1);
        });
    }

    /** Extra challenge: from day 83 on, 100,000 vaccinations a day and 45% of the contacts, until this day. */
    static List<Day> withVaccine(int normal) {
        return epidemic(600, (day, today) -> {
            double contacts = day < 23 || day >= normal ? 1 : day < 83 ? 0.3 : 0.45;
            Day tomorrow = today.next(contacts);
            return day < 83 ? tomorrow : tomorrow.vaccinate(100_000);
        });
    }

    /** The first day on which everybody can have all contacts again, while the vaccinations go on. */
    static int firstDayBackToNormal() {
        int normal = 83;
        while (mostBeds(withVaccine(normal)) > BEDS) {
            normal++;
        }
        return normal;
    }

    /** Which part of a longer time one day is. A day of 6.5 days is 1/6.5. */
    static double partInOneDay(Duration duration) {
        return DAY.divide(duration).si;
    }

    static double mostBeds(List<Day> days) {
        return days.stream().mapToDouble(Day::inIntensiveCare).max().orElseThrow();
    }

    /** The number of the day with the most people in intensive care. */
    static int busiestDay(List<Day> days) {
        return days.indexOf(days.stream().max(Comparator.comparingDouble(Day::inIntensiveCare)).orElseThrow());
    }

    /** Which part of all people was infected, on the last day of this list. */
    static double infected(List<Day> days) {
        return 1 - days.getLast().notInfected() / PEOPLE;
    }

    /** The smallest percentage of fewer contacts, from the first day, with which there are always enough beds. */
    static int fewerContactsThatFit() {
        int fewer = 0;
        while (mostBeds(withFewerContacts(fewer)) > BEDS) {
            fewer++;
        }
        return fewer;
    }

    static List<Day> withFewerContacts(int percent) {
        return epidemic(1500, day -> 1 - percent / 100.0);
    }

    /** The last day on which people can start with this part of their contacts, if there must always be enough beds. */
    static int latestStart(double contacts) {
        int start = 0;
        while (mostBeds(startingOn(start + 1, contacts)) <= BEDS) {
            start++;
        }
        return start;
    }

    static List<Day> startingOn(int start, double contacts) {
        return epidemic(300, day -> day < start ? 1 : contacts);
    }

    private static double million(double people) {
        return people / 1e6;
    }

    private static void print(String name, List<Day> days) {
        System.out.printf("%s: at most %.0f in intensive care, on day %d. Infected in the end: %.1f%%%n",
                name, mostBeds(days), busiestDay(days), 100 * infected(days));
    }
}
