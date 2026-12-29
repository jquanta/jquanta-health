package jquanta.health.medicines;

import org.djunits.quantity.Duration;
import org.djunits.quantity.Mass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MedicineTest {

    private static final Mass DOSE = new Mass(500, Mass.Unit.mg);
    private static final Medicine EASY = new Medicine("Easy", DOSE, hours(8), 3, hours(1));

    @Test
    public void testLeft() {
        assertEquals(DOSE.si, EASY.left(DOSE, hours(0)).si, 1e-12);
        assertEquals(DOSE.si / 2, EASY.left(DOSE, hours(1)).si, 1e-12);
        assertEquals(DOSE.si / 8, EASY.left(DOSE, hours(3)).si, 1e-12);
        assertThrows(IllegalArgumentException.class, () -> EASY.left(DOSE, hours(-1)));
    }

    @Test
    public void testTreatments() {
        assertEquals(7 * 24 * 3600, Medicine.AMOXICILLIN.every().si * Medicine.AMOXICILLIN.pills(), 1e-6);
        assertEquals(1.5, Medicine.AZITHROMYCIN.dose().si * Medicine.AZITHROMYCIN.pills() * 1000, 1e-9);
    }

    @Test
    public void testNumbersAboveZero() {
        assertThrows(IllegalArgumentException.class, () -> new Medicine("Bad", DOSE, hours(8), 0, hours(1)));
        assertThrows(IllegalArgumentException.class, () -> new Medicine("Bad", DOSE, hours(8), 3, hours(0)));
    }

    private static Duration hours(double number) {
        return new Duration(number, Duration.Unit.h);
    }
}
