package jquanta.health.epidemics;

import jquanta.health.Resources;

import java.time.LocalDate;
import java.util.List;

/// One day of an outbreak.
///
/// @param day    the day
/// @param ill    the people who fell ill on this day, and died of it on that day or later
/// @param deaths the people who died on this day
public record OutbreakDay(LocalDate day, int ill, int deaths) {

    /// Reads a list from a file in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<OutbreakDay> fromResource(String file) {
        return Resources.parts(file, 3).stream().map(parts -> new OutbreakDay(LocalDate.parse(parts[0]),
                Integer.parseInt(parts[1]), Integer.parseInt(parts[2]))).toList();
    }
}
