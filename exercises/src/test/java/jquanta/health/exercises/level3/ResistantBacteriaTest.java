package jquanta.health.exercises.level3;

import static jquanta.health.exercises.level3.ResistantBacteria.*;
import static org.junit.jupiter.api.Assertions.*;

import jquanta.health.exercises.level3.ResistantBacteria.*;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class ResistantBacteriaTest {

    private final Random random = new Random(1);

    @Test
    void poissonHasTheRightAverage() {
        double sum = 0;
        for (int i = 0; i < 100_000; i++) {
            sum += poisson(2, random);
        }
        assertEquals(2, sum / 100_000, 0.03);
        assertEquals(0, poisson(0, random));
    }

    @Test
    void everyDivisionDoublesTheTotal() {
        assertEquals(FULL, grow(DIVISIONS, Drug.STREPTOMYCIN, random).total());
        assertEquals(134_217_728, FULL);
    }

    @Test
    void step2() {
        List<Infection> days = treat(new Infection(FULL - 10, 10));
        assertEquals(12, fewest(days));
        assertEquals(74_000, days.get(12).total(), 500);
        assertEquals(24, days.size() - 1);
    }

    /** The simulation must give the same as the formula. */
    @Test
    void step3() {
        for (Drug drug : Drug.values()) {
            assertEquals(chanceOfResistance(drug), shareWithResistance(DIVISIONS, drug, 50_000, random), 0.01, drug.name());
        }
        assertEquals(0.98, chanceOfResistance(Drug.STREPTOMYCIN), 0.005);
        assertEquals(0.97, chanceOfResistance(Drug.ISONIAZID), 0.005);
        assertEquals(0.03, chanceOfResistance(Drug.RIFAMPICIN), 0.005);
        assertEquals(0.86, shareWithResistance(DIVISIONS - 1, Drug.STREPTOMYCIN, 50_000, random), 0.01);
    }

    @Test
    void step4() {
        assertEquals(9.9e6, 1 / (FULL * Drug.STREPTOMYCIN.chance * Drug.ISONIAZID.chance), 0.05e6);
        assertEquals(395_000, 1 / chanceOfDoubleResistance(Drug.STREPTOMYCIN, Drug.ISONIAZID), 500);
        assertEquals(0.95, chanceOfResistance(Drug.STREPTOMYCIN) * chanceOfResistance(Drug.ISONIAZID), 0.005);
    }

    @Test
    void step5() {
        assertEquals(8192, FULL / Math.pow(2, 14));
        assertEquals(28, daysUntilGone());
    }

    @Test
    void threeDrugs() {
        // With two drugs, it gives the same as step 4
        assertEquals(395_000, 1 / chanceOfResistanceToAll(Drug.STREPTOMYCIN.chance, Drug.ISONIAZID.chance), 500);
        assertEquals(97e12, 1 / chanceOfResistanceToAll(Drug.STREPTOMYCIN.chance, Drug.ISONIAZID.chance, Drug.RIFAMPICIN.chance),
                0.5e12);
    }

    @Test
    void forgottenWeeks() {
        course(1, 1, 1_280, 31_000, 500);
        course(2, 2, 10, 3_900_000, 50_000);
        course(2, 3, 1_280, 31_000, 500);
        course(2, 4, 163_840, 240, 5);
        assertEquals(0.08, 10.0 / 128, 0.005);
    }

    private static void course(int first, int last, double resistant, double patients, double precision) {
        Course course = forget(first, last);
        assertEquals(resistant, course.mostResistant(), 0.5);
        assertEquals(patients, 1 / course.chanceOfBoth(), precision);
    }

    @Test
    void thePriceOfResistance() {
        assertEquals(67, daysUntilRare(0.9));
    }

    @Test
    void stairsOrACliff() {
        double one = Drug.STREPTOMYCIN.chance;
        double[] stairs = {0.96, 0.94, 0.93};
        double[] cliff = {3.4e5, 6.4e11, 1.4e18};
        double[] atOnce = {1 / chanceOfResistanceToAll(one, one), 1 / chanceOfResistanceToAll(one, one, one),
                1 / chanceOfResistanceToAll(one, one, one, one)};
        for (int i = 0; i < 3; i++) {
            assertEquals(stairs[i], Math.pow(chanceOfResistance(Drug.STREPTOMYCIN), i + 2), 0.005);
            assertEquals(cliff[i], atOnce[i], 0.05 * cliff[i]);
        }
    }
}
