package jquanta.health.exercises.level2;

import jquanta.common.charts.SimpleChart;
import jquanta.health.Resources;
import jquanta.health.epidemics.MeaslesYear;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Solution of the exercise in exercises/docs/level-2/5_did_the_vaccine_stop_measles.
 */
public class MeaslesVaccine {

    private static final String FOLDER = "/data/united-kingdom/";

    /** The measles in England and Wales, for every year from 1940 to 2025. */
    static final List<MeaslesYear> YEARS = MeaslesYear.fromResource(FOLDER + "ukhsa/measles_england_wales.csv");
    /** The babies that were born in England and Wales, for every year from 1940 to 1967. */
    static final List<Births> BIRTHS = Resources.parts(FOLDER + "ons/births_england_wales.csv", 2).stream()
            .map(parts -> new Births(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]))).toList();
    /** For England only: which reports did a laboratory confirm? For every year from 2012 to 2025. */
    static final List<Tested> TESTED = Resources.parts(FOLDER + "ukhsa/measles_tests_england.csv", 3).stream()
            .map(parts -> new Tested(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]))).toList();

    /** From this year on, children could get the vaccine. */
    static final int VACCINE = 1968;
    private static final String TIME = "Years since the vaccine came, in " + VACCINE;

    /** How many babies were born in a year. */
    record Births(int year, int babies) {}

    /** How many people with measles the doctors in England reported, and of how many a test confirmed it. */
    record Tested(int year, int reported, int confirmed) {}

    public static void main(String[] args) {
        // Step 1
        casesChart(1940, 1967).show();
        for (MeaslesYear peak : peaks(between(1940, 1968))) {
            System.out.println("A peak in " + peak.year() + ": " + peak.reported());
        }

        // Step 2
        casesChart(1940, 2025).show();
        printAverages(1958, 1967);
        printAverages(1969, 1987);
        printAverages(1989, 2025);

        // Step 3
        deathsChart(1940, 2025).show();
        printAverages(1940, 1949);
        printAverages(1950, 1957);
        printAverages(1958, 1967);

        // Step 4
        System.out.printf("Without the vaccine: %.2f million people more with measles, and %.0f more deaths%n",
                prevented(1958, 1967, MeaslesYear::reported) / 1e6, prevented(1958, 1967, MeaslesYear::deaths));

        // Step 5
        System.out.printf("Babies: %.0f a year. Reported: %.0f%%%n", averageBabies(1958, 1967), 100 * partReported(1958, 1967));

        // Step 6
        System.out.printf("Confirmed by a test: %.0f%%%n", percentConfirmed(TESTED));
        for (Tested tested : impossible(TESTED)) {
            System.out.println(tested.year() + ": England " + tested.reported() + ", England and Wales "
                    + year(tested.year()).reported());
        }
        System.out.println("Missing in those years, at least: " + missing(TESTED));

        // Extra challenges
        System.out.printf("Deaths, compared with 1950 to 1957: %.0f%n", prevented(1950, 1957, MeaslesYear::deaths));
        System.out.printf("Cases, compared with 1950 to 1957: %.2f million%n",
                prevented(1950, 1957, MeaslesYear::reported) / 1e6);
        MeaslesYear lowest = YEARS.getFirst();
        for (MeaslesYear year : YEARS) {
            lowest = year.reported() < lowest.reported() ? year : lowest;
        }
        System.out.println("The lowest year: " + lowest);
        System.out.println("Without a death: " + YEARS.stream().filter(year -> year.deaths() == 0).map(MeaslesYear::year).toList());
    }

    /** The years from this one up to and including that one. */
    static List<MeaslesYear> between(int from, int to) {
        return YEARS.stream().filter(year -> year.year() >= from && year.year() <= to).toList();
    }

    static MeaslesYear year(int year) {
        return between(year, year).getFirst();
    }

    /** Step 1: the years with more measles than the year before, and than the year after. */
    static List<MeaslesYear> peaks(List<MeaslesYear> years) {
        List<MeaslesYear> peaks = new ArrayList<>();
        for (int i = 1; i < years.size() - 1; i++) {
            int reported = years.get(i).reported();
            if (reported > years.get(i - 1).reported() && reported > years.get(i + 1).reported()) {
                peaks.add(years.get(i));
            }
        }
        return peaks;
    }

    /** Step 2: the average of one number, such as the deaths, for these years. */
    static double average(List<MeaslesYear> years, ToDoubleFunction<MeaslesYear> number) {
        double sum = 0;
        for (MeaslesYear year : years) {
            sum += number.applyAsDouble(year);
        }
        return sum / years.size();
    }

    /** Step 3: how many people died of every 1000 with measles, in all these years together? */
    static double deathsPer1000(List<MeaslesYear> years) {
        double reported = 0;
        double deaths = 0;
        for (MeaslesYear year : years) {
            reported += year.reported();
            deaths += year.deaths();
        }
        return 1000 * deaths / reported;
    }

    static void printAverages(int from, int to) {
        List<MeaslesYear> years = between(from, to);
        System.out.printf("%d to %d: %.0f people with measles a year, %.1f deaths, and %.2f deaths of every 1000%n", from, to,
                average(years, MeaslesYear::reported), average(years, MeaslesYear::deaths), deathsPer1000(years));
    }

    /**
     * Step 4: how much more would there have been since the vaccine, if every year had been like the average of these years
     * before it?
     */
    static double prevented(int from, int to, ToDoubleFunction<MeaslesYear> number) {
        List<MeaslesYear> after = between(VACCINE, 2025);
        return (average(between(from, to), number) - average(after, number)) * after.size();
    }

    static double averageBabies(int from, int to) {
        return BIRTHS.stream().filter(births -> births.year() >= from && births.year() <= to).mapToInt(Births::babies).average()
                .orElseThrow();
    }

    /** Step 5: if every child got measles once, which part of them did the doctors report? 0.1 means 10%. */
    static double partReported(int from, int to) {
        return average(between(from, to), MeaslesYear::reported) / averageBabies(from, to);
    }

    /** Step 6: how many of every 100 reports did a test confirm? */
    static double percentConfirmed(List<Tested> years) {
        double reported = 0;
        double confirmed = 0;
        for (Tested year : years) {
            reported += year.reported();
            confirmed += year.confirmed();
        }
        return 100 * confirmed / reported;
    }

    /** Step 6: the years when England alone has more reports than England and Wales together. */
    static List<Tested> impossible(List<Tested> england) {
        List<Tested> impossible = new ArrayList<>();
        for (Tested tested : england) {
            if (tested.reported() > year(tested.year()).reported()) {
                impossible.add(tested);
            }
        }
        return impossible;
    }

    /** Step 6: if the numbers of England are right, how many reports are missing in the impossible years, at least? */
    static int missing(List<Tested> england) {
        int missing = 0;
        for (Tested tested : impossible(england)) {
            missing += tested.reported() - year(tested.year()).reported();
        }
        return missing;
    }

    /** Step 1: the people with measles that doctors reported. */
    static SimpleChart casesChart(int from, int to) {
        SimpleChart chart = new SimpleChart("Measles in England and Wales");
        chart.setXAxis(TIME);
        chart.setYAxis("People with measles that doctors reported (thousands)");
        between(from, to).forEach(year -> chart.addPoint(period(year), year.year() - VACCINE, year.reported() / 1000.0));
        return chart;
    }

    /** Step 3: the people who died of it. */
    static SimpleChart deathsChart(int from, int to) {
        SimpleChart chart = new SimpleChart("Deaths by measles in England and Wales");
        chart.setXAxis(TIME);
        chart.setYAxis("People who died of measles");
        between(from, to).forEach(year -> chart.addPoint(period(year), year.year() - VACCINE, year.deaths()));
        return chart;
    }

    private static String period(MeaslesYear year) {
        return year.year() < VACCINE ? "Before the vaccine" : "Since the vaccine";
    }
}
