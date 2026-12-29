package jquanta.health.epidemics;

import org.djunits.quantity.Duration;

/// The people of one place on one day of an epidemic, in three groups: not infected yet, contagious and immune. Scientists call
/// this the SIR model, after *susceptible*, *infectious* and *recovered*.
///
/// The numbers don't have to be whole. They are what you expect on average.
///
/// ```
/// SirState today = SirState.start(17_400_000, 1000);
/// SirState tomorrow = today.next(0.01, new Duration(6.5, Duration.Unit.day));
/// ```
///
/// @param notInfected the people who can still get it
/// @param contagious  the people who can give it to others
/// @param immune      the people who had it. The few who died are here too, because they can't infect anybody either
public record SirState(double notInfected, double contagious, double immune) {

    private static final Duration DAY = new Duration(1, Duration.Unit.day);

    /// Makes a day.
    ///
    /// @throws IllegalArgumentException if a group has less than 0 people
    public SirState {
        if (!(notInfected >= 0) || !(contagious >= 0) || !(immune >= 0)) {
            throw new IllegalArgumentException("A group can't have less than 0 people.");
        }
    }

    /// The first day, when nobody is immune.
    ///
    /// @param people     everybody
    /// @param contagious how many of them are contagious already
    public static SirState start(double people, double contagious) {
        return new SirState(people - contagious, contagious, 0);
    }

    /// Everybody together. This number never changes.
    public double people() {
        return notInfected + contagious + immune;
    }

    /// Which part of the people is contagious, from 0 to 1.
    public double contagiousPart() {
        return contagious / people();
    }

    /// The next day.
    ///
    /// @param chance the chance that somebody who is not infected yet gets it on this day. More than 1 counts as 1
    /// @param period how long somebody is contagious, on average
    /// @throws IllegalArgumentException if somebody is contagious for less than a day
    public SirState next(double chance, Duration period) {
        if (period.si < DAY.si) {
            throw new IllegalArgumentException("Steps of a day are too large for an illness of " + period + ".");
        }
        double infected = notInfected * Math.min(chance, 1);
        double noLongerContagious = contagious * DAY.divide(period).si;
        return new SirState(notInfected - infected, contagious + infected - noLongerContagious, immune + noLongerContagious);
    }
}
