package jquanta.health.epidemics;

import jquanta.health.Resources;

import java.util.List;

/// The measles of one year, in one country.
///
/// @param year     the year
/// @param reported how many people with measles the doctors reported. Not everybody goes to a doctor, so there were more
/// @param deaths   how many people died of it
public record MeaslesYear(int year, int reported, int deaths) {

    /// Reads a list from a file in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<MeaslesYear> fromResource(String file) {
        return Resources.parts(file, 3).stream().map(parts -> new MeaslesYear(Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1]), Integer.parseInt(parts[2]))).toList();
    }
}
