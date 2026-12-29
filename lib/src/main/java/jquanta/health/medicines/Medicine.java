package jquanta.health.medicines;

import org.djunits.quantity.*;

/// A medicine that you swallow, with how adults usually take it.
///
/// ```
/// Medicine pill = Medicine.AMOXICILLIN;
/// Mass left = pill.left(pill.dose(), new Duration(2, Duration.Unit.h));
/// ```
///
/// These numbers are for calculating, not for taking a medicine: only a doctor or a pharmacist knows what you need.
///
/// @param name     what it is called
/// @param dose     how much of it is in one pill
/// @param every    the time from one pill to the next one
/// @param pills    how many pills there are in one treatment
/// @param halfLife the time in which half of it leaves your body
public record Medicine(String name, Mass dose, Duration every, int pills, Duration halfLife) {

    /// An antibiotic with a short half-life: a pill of 500 mg every 8 hours. Often for 7 days, so 21 pills.
    public static final Medicine AMOXICILLIN = new Medicine("Amoxicillin", new Mass(500, Mass.Unit.mg),
            new Duration(8, Duration.Unit.h), 21, new Duration(61.3, Duration.Unit.min));

    /// An antibiotic with a long half-life: a pill of 500 mg every day, for 3 days.
    public static final Medicine AZITHROMYCIN = new Medicine("Azithromycin", new Mass(500, Mass.Unit.mg),
            new Duration(24, Duration.Unit.h), 3, new Duration(68, Duration.Unit.h));

    /// Makes a medicine.
    ///
    /// @throws IllegalArgumentException if a number is not more than 0
    public Medicine {
        if (!(dose.si > 0) || !(every.si > 0) || pills <= 0 || !(halfLife.si > 0)) {
            throw new IllegalArgumentException("A medicine needs a dose, a time between the pills, pills and a half-life above 0.");
        }
    }

    /// How much of an amount is left in your body after some time.
    ///
    /// @throws IllegalArgumentException if the time is less than 0
    public Mass left(Mass start, Duration time) {
        if (time.si < 0) {
            throw new IllegalArgumentException("A medicine can't leave your body before you take it.");
        }
        return start.scaleBy(Math.pow(0.5, time.divide(halfLife).si));
    }
}
