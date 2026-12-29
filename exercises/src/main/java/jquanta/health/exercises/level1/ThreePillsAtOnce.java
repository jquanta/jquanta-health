package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.health.medicines.Medicine;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Mass;

import java.util.ArrayList;
import java.util.List;

/**
 * Exercise: why don't you take three pills at once?
 *
 * The assignment is in exercises/docs/level-1/2_three_pills_at_once. Every method below
 * that says TODO is yours to finish.
 */
public class ThreePillsAtOnce {

    /** Less than this in your body is not enough. This is our choice: an eighth of a pill. */
    static final Mass ENOUGH = new Mass(62.5, Mass.Unit.mg);
    /** The program looks at your body once in every minute. */
    static final Duration MINUTE = new Duration(1, Duration.Unit.min);

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how much of an amount is left after some time. */
    static Mass left(Medicine medicine, Mass start, Duration time) {
        return null; // TODO
    }

    /** Step 2: everything in your body at one moment, from all pills that you have taken by then. */
    static Mass inBody(Medicine medicine, List<Duration> pills, Duration now) {
        return null; // TODO
    }

    /** Step 3: how long it takes until there is not enough left. Look once in every minute. */
    static Duration workingTime(Medicine medicine, Mass start) {
        return null; // TODO
    }

    /** Step 4: in which part of the first hours there is enough. */
    static Probability workingPart(Medicine medicine, List<Duration> pills, int hours) {
        return null; // TODO
    }

    /** The moments of the pills, if you take one in every so many hours. */
    static List<Duration> everyHours(double hours, int pills) {
        List<Duration> moments = new ArrayList<>();
        for (int i = 0; i < pills; i++) {
            moments.add(hours(i * hours));
        }
        return moments;
    }

    /** Three pills in the morning, on two days. */
    static List<Duration> atOnce() {
        return List.of(hours(0), hours(0), hours(0), hours(24), hours(24), hours(24));
    }

    static Duration hours(double number) {
        return new Duration(number, Duration.Unit.h);
    }

    static double mg(Mass mass) {
        return mass.getInUnit(Mass.Unit.mg);
    }

    /** One line in the chart. */
    record Plan(String name, Medicine medicine, List<Duration> pills) {
    }

    /** Step 2: what is in your body, once in every 5 minutes. */
    static SimpleChart chart(String title, int hours, Plan... plans) {
        SimpleChart chart = new SimpleChart(title);
        chart.setXAxis("Time (hours)");
        chart.setYAxis("In your body (mg)");
        for (Plan plan : plans) {
            for (int minute = 0; minute <= hours * 60; minute += 5) {
                chart.addPoint(plan.name(), minute / 60.0, mg(inBody(plan.medicine(), plan.pills(), MINUTE.scaleBy(minute))));
            }
        }
        if (plans.length > 1) {
            chart.addPoint("Enough", 0, mg(ENOUGH));
            chart.addPoint("Enough", hours, mg(ENOUGH));
        }
        return chart;
    }

    /** Such as "3 h 4 min". */
    static String shown(Duration time) {
        long minutes = Math.round(time.getInUnit(Duration.Unit.min));
        return minutes / 60 + " h " + minutes % 60 + " min";
    }
}
