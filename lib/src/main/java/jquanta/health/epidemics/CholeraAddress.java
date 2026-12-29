package jquanta.health.epidemics;

import jquanta.common.maps.GeoPlace;
import jquanta.health.Resources;

import java.util.List;

/// An address on the map of the doctor John Snow, where people died of cholera in 1854.
///
/// @param place  where it is
/// @param deaths how many people died there
public record CholeraAddress(GeoPlace place, int deaths) {

    /// Reads a list from a file in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<CholeraAddress> fromResource(String file) {
        return Resources.parts(file, 3).stream().map(parts -> new CholeraAddress(
                new GeoPlace(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])), Integer.parseInt(parts[2]))).toList();
    }
}
