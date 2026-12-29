package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.health.medicines.Medicine;
import org.djunits.quantity.Duration;
import org.djunits.quantity.Mass;

import java.util.ArrayList;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/2_three_pills_at_once.
 */
public class ThreePillsAtOnce {

    /** Less than this in your body is not enough. This is our choice: an eighth of a pill. */
    static final Mass ENOUGH = new Mass(62.5, Mass.Unit.mg);
    /** The program looks at your body once in every minute. */
    static final Duration MINUTE = new Duration(1, Duration.Unit.min);

    public static void main(String[] args) {
        // Step 1
        Medicine pill = Medicine.AMOXICILLIN;
        for (int hour = 0; hour <= 8; hour++) {
            System.out.printf("After %d hours: %.1f mg%n", hour, mg(left(pill, pill.dose(), hours(hour))));
        }

        // Step 2
        chart("Three pills a day, or all at once", 48, new Plan("Every 8 hours", pill, everyHours(8, 6)),
                new Plan("Three at once", pill, atOnce())).show();

        // Step 3
        System.out.println("One pill works for " + shown(workingTime(pill, pill.dose())));
        System.out.println("Two at once: " + shown(workingTime(pill, pill.dose().scaleBy(2))));
        System.out.println("Three at once: " + shown(workingTime(pill, pill.dose().scaleBy(3))));
        System.out.println("Eight at once: " + shown(workingTime(pill, pill.dose().scaleBy(8))));

        // Step 4
        System.out.printf("Every 8 hours: %.0f%% of the day. Three at once: %.0f%%%n",
                100 * workingPart(pill, everyHours(8, 21), 168).value(), 100 * workingPart(pill, atOnce(), 48).value());

        // Step 5
        Medicine slow = Medicine.AZITHROMYCIN;
        chart("One pill a day, for three days", 336, new Plan("Azithromycin", slow, everyHours(24, 3))).show();
        for (int day = 0; day <= 14; day++) {
            System.out.printf("Azithromycin after %d days: %.0f mg%n", day, mg(inBody(slow, everyHours(24, 3), hours(24 * day))));
        }

        // Step 6
        List<Duration> eight = List.of(hours(0), hours(8), hours(24));
        System.out.printf("Amoxicillin at 17 hours: %.0f mg, and %.1f mg if you forget the third pill%n",
                mg(inBody(pill, everyHours(8, 3), hours(17))), mg(inBody(pill, eight, hours(17))));
        System.out.printf("The first day: %.0f%% and %.0f%%%n", 100 * workingPart(pill, everyHours(8, 3), 24).value(),
                100 * workingPart(pill, eight, 24).value());
        System.out.printf("Azithromycin at 25 hours: %.0f mg, and %.0f mg if you forget the second pill%n",
                mg(inBody(slow, everyHours(24, 3), hours(25))), mg(inBody(slow, List.of(hours(0), hours(48)), hours(25))));
    }

    /** Step 1: how much of an amount is left after some time. */
    static Mass left(Medicine medicine, Mass start, Duration time) {
        double halvings = time.divide(medicine.halfLife()).si;
        return start.scaleBy(Math.pow(0.5, halvings));
    }

    /** Step 2: everything in your body at one moment, from all pills that you have taken by then. */
    static Mass inBody(Medicine medicine, List<Duration> pills, Duration now) {
        Mass sum = Mass.ZERO;
        for (Duration pill : pills) {
            if (pill.le(now)) {
                sum = sum.add(left(medicine, medicine.dose(), now.subtract(pill)));
            }
        }
        return sum;
    }

    /** Step 3: how long it takes until there is not enough left. Look once in every minute. */
    static Duration workingTime(Medicine medicine, Mass start) {
        Duration time = Duration.ZERO;
        while (left(medicine, start, time).ge(ENOUGH)) {
            time = time.add(MINUTE);
        }
        return time;
    }

    /** Step 4: in which part of the first hours there is enough. */
    static Probability workingPart(Medicine medicine, List<Duration> pills, int hours) {
        int enough = 0;
        int minutes = hours * 60;
        for (int minute = 0; minute < minutes; minute++) {
            if (inBody(medicine, pills, MINUTE.scaleBy(minute)).ge(ENOUGH)) {
                enough++;
            }
        }
        return new Probability((double) enough / minutes);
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
