package jquanta.health.exercises.level3;

import jquanta.common.charts.SimpleChart;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Solution of the exercise in exercises/docs/level-3/2_bacteria_that_beat_a_drug.
 */
public class ResistantBacteria {

    /** An antibiotic, with the chance that a bacterium becomes resistant to it when it divides. */
    enum Drug {
        STREPTOMYCIN(2.95e-8), ISONIAZID(2.56e-8), RIFAMPICIN(2.25e-10);

        final double chance;

        Drug(double chance) {
            this.chance = chance;
        }
    }

    /** The bacteria in one patient, for one drug. */
    record Infection(double sensitive, double resistant) {

        double total() {
            return sensitive + resistant;
        }

        /** Every bacterium divides. Some of the sensitive ones get a resistant child. */
        Infection divide(Drug drug, Random random) {
            long mutations = poisson(sensitive * drug.chance, random);
            return new Infection(2 * sensitive - mutations, 2 * resistant + mutations);
        }

        /** One day with the drug: half of the sensitive bacteria are left, and the resistant ones divide. */
        Infection dayWithDrug() {
            return new Infection(sensitive / 2, 2 * resistant);
        }
    }

    /** From 1 to 134 million bacteria. */
    static final int DIVISIONS = 27;
    static final double FULL = Math.pow(2, DIVISIONS);

    public static void main(String[] args) {
        Random random = new Random();

        // Step 1
        for (int patient = 1; patient <= 10; patient++) {
            System.out.printf("Patient %d: %.0f resistant bacteria%n", patient, grow(DIVISIONS, Drug.STREPTOMYCIN, random).resistant());
        }

        // Step 2
        SimpleChart chart = new SimpleChart("One drug against 134 million bacteria");
        chart.setXAxis("Time with the drug (days)");
        chart.setYAxis("Bacteria (powers of ten)");
        Infection start = new Infection(FULL - 10, 10);
        List<Infection> days = treat(start);
        for (int day = 0; day < days.size(); day++) {
            Infection now = days.get(day);
            chart.addPoint("All bacteria", day, Math.log10(now.total()));
            if (now.sensitive() >= 1) {
                chart.addPoint("Sensitive", day, Math.log10(now.sensitive()));
            }
            chart.addPoint("Resistant", day, Math.log10(now.resistant()));
        }
        chart.show();
        int best = fewest(days);
        System.out.printf("Fewest on day %d: %.0f. As many as before on day %d%n", best, days.get(best).total(), days.size() - 1);

        // Step 3
        for (int divisions : new int[] {DIVISIONS, DIVISIONS - 1}) {
            for (Drug drug : Drug.values()) {
                System.out.printf("%.0f million bacteria, %s: %.1f%% of the patients have a resistant one%n",
                        Math.pow(2, divisions) / 1e6, drug, 100 * shareWithResistance(divisions, drug, 100_000, random));
            }
        }

        // Step 4
        double quick = FULL * Drug.STREPTOMYCIN.chance * Drug.ISONIAZID.chance;
        double together = chanceOfDoubleResistance(Drug.STREPTOMYCIN, Drug.ISONIAZID);
        System.out.printf("Two drugs together, quick estimate: 1 in %.0f. One mutation after the other: 1 in %.0f%n", 1 / quick, 1 / together);
        double afterEachOther = chanceOfResistance(Drug.STREPTOMYCIN) * chanceOfResistance(Drug.ISONIAZID);
        System.out.printf("One drug after the other: %.0f%% of the patients%n", 100 * afterEachOther);

        // Step 5
        double left = FULL / Math.pow(2, 14);
        System.out.printf("After 14 days: %.0f left. Fewer than 1 after %d days%n", left, daysUntilGone());

        // Extra challenges
        double three = chanceOfResistanceToAll(Drug.STREPTOMYCIN.chance, Drug.ISONIAZID.chance, Drug.RIFAMPICIN.chance);
        System.out.printf("Three drugs: 1 in %,.0f patients%n", 1 / three);
        for (int[] forgotten : new int[][] {{1, 1}, {2, 2}, {2, 3}, {2, 4}}) {
            Course course = forget(forgotten[0], forgotten[1]);
            System.out.printf("Forgotten in week %d to %d: at most %,.0f resistant to one drug, to both in 1 of %,.0f patients%n",
                    forgotten[0], forgotten[1], course.mostResistant(), 1 / course.chanceOfBoth());
        }
        System.out.println("Only 1% resistant after " + daysUntilRare(0.9) + " days");
        for (int steps = 2; steps <= 4; steps++) {
            double[] mutations = new double[steps];
            Arrays.fill(mutations, Drug.STREPTOMYCIN.chance);
            System.out.printf("%d mutations: on stairs %.0f%%, at once 1 in %.2g%n", steps,
                    100 * Math.pow(chanceOfResistance(Drug.STREPTOMYCIN), steps), 1 / chanceOfResistanceToAll(mutations));
        }
    }

    /**
     * Extra challenge: the chance that somewhere in the lung is a bacterium with all these mutations, before the drugs start. There
     * is one group for every combination of mutations. In the number of a group, bit i is 1 if it has mutation i.
     */
    static double chanceOfResistanceToAll(double... chances) {
        int all = (1 << chances.length) - 1;
        double[] groups = new double[all + 1];
        groups[0] = 1;
        double sum = 0;
        for (int division = 0; division < DIVISIONS; division++) {
            double[] next = new double[all + 1];
            for (int group = 0; group < all; group++) {
                next[group] += 2 * groups[group];
                for (int i = 0; i < chances.length; i++) {
                    if ((group >> i & 1) == 0) {
                        double mutations = groups[group] * chances[i];
                        if ((group | 1 << i) == all) {
                            sum += mutations;
                        } else {
                            next[group | 1 << i] += mutations;
                        }
                    }
                }
            }
            groups = next;
        }
        // The average number of times that it happens. For something so rare, that is the chance
        return sum;
    }

    /** What happened in 28 days with two drugs. */
    record Course(double mostResistant, double chanceOfBoth) {
    }

    /** Extra challenge: a patient takes two drugs, and forgets the second one from the first to the last of these weeks. */
    static Course forget(int firstWeek, int lastWeek) {
        double sensitive = FULL;
        double toFirst = 10;
        double toSecond = 10;
        double most = toFirst;
        double both = 0;
        for (int day = 0; day < 28; day++) {
            int week = day / 7 + 1;
            boolean onlyFirst = week >= firstWeek && week <= lastWeek;
            sensitive /= 2;
            toSecond /= 2;
            if (onlyFirst) {
                // These bacteria divide, so they can get the other mutation too
                both += toFirst * Drug.ISONIAZID.chance;
                toFirst *= 2;
            } else {
                toFirst /= 2;
            }
            most = Math.max(most, toFirst);
        }
        return new Course(most, both);
    }

    /** Extra challenge: half of the bacteria are resistant, and they divide less often. After how many days is it only 1%? */
    static int daysUntilRare(double divisionsPerDay) {
        double sensitive = 1;
        double resistant = 1;
        int days = 0;
        while (resistant / (sensitive + resistant) > 0.01) {
            sensitive *= 2;
            resistant *= Math.pow(2, divisionsPerDay);
            days++;
        }
        return days;
    }

    /** From one bacterium that is not resistant to a full lung. */
    static Infection grow(int divisions, Drug drug, Random random) {
        Infection infection = new Infection(1, 0);
        for (int i = 0; i < divisions; i++) {
            infection = infection.divide(drug, random);
        }
        return infection;
    }

    /** Every day with the drug, until there are as many bacteria as at the start. */
    static List<Infection> treat(Infection start) {
        List<Infection> days = new ArrayList<>(List.of(start));
        Infection now = start.dayWithDrug();
        while (now.total() < start.total()) {
            days.add(now);
            now = now.dayWithDrug();
        }
        days.add(now);
        return days;
    }

    /** The day with the fewest bacteria. */
    static int fewest(List<Infection> days) {
        int best = 0;
        for (int day = 1; day < days.size(); day++) {
            if (days.get(day).total() < days.get(best).total()) {
                best = day;
            }
        }
        return best;
    }

    static double shareWithResistance(int divisions, Drug drug, int patients, Random random) {
        int with = 0;
        for (int i = 0; i < patients; i++) {
            with += grow(divisions, drug, random).resistant() > 0 ? 1 : 0;
        }
        return (double) with / patients;
    }

    /** The same as the simulation, with a formula: the chance that not all divisions go without a mutation. */
    static double chanceOfResistance(Drug drug) {
        return 1 - Math.exp(-(FULL - 1) * drug.chance);
    }

    /** The chance that a patient has a bacterium that is resistant to both, before the drugs start. */
    static double chanceOfDoubleResistance(Drug one, Drug two) {
        double all = 1;
        double onlyOne = 0;
        double onlyTwo = 0;
        double chance = 0;
        for (int i = 0; i < DIVISIONS; i++) {
            chance += onlyOne * two.chance + onlyTwo * one.chance;
            onlyOne = 2 * onlyOne + all * one.chance;
            onlyTwo = 2 * onlyTwo + all * two.chance;
            all = 2 * all;
        }
        return chance;
    }

    /** How many days it takes until less than one bacterium is left, if none of them is resistant. */
    static int daysUntilGone() {
        double left = FULL;
        int days = 0;
        while (left >= 1) {
            left /= 2;
            days++;
        }
        return days;
    }

    /** How often something rare happens, if this is the average: 0, 1, 2 or more times. */
    static long poisson(double average, Random random) {
        double limit = Math.exp(-average);
        double product = random.nextDouble();
        long times = 0;
        while (product > limit) {
            product *= random.nextDouble();
            times++;
        }
        return times;
    }
}
