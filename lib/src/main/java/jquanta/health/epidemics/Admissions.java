package jquanta.health.epidemics;

import jquanta.health.Resources;

import java.time.LocalDate;
import java.util.List;

/// How many patients with COVID-19 had been in a hospital, in one Dutch province, up to one day in the spring of 2020.
///
/// @param province such as "Limburg"
/// @param people   everybody who lives there
/// @param day      the day
/// @param patients all patients since the start of the epidemic, not only the ones of that day
public record Admissions(String province, int people, LocalDate day, int patients) {

    /// Reads a list from a file in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<Admissions> fromResource(String file) {
        return Resources.parts(file, 4).stream().map(parts -> new Admissions(parts[0], Integer.parseInt(parts[1]),
                LocalDate.parse(parts[2]), Integer.parseInt(parts[3]))).toList();
    }

    /// The patients for every 100,000 people. With this, you can compare a large province with a small one.
    public double per100000() {
        return 100_000.0 * patients / people;
    }
}
