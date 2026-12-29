package jquanta.health.care;

import jquanta.common.maps.GeoPlace;
import jquanta.health.Resources;

import java.util.List;

/// A place where people get help or service, or where it comes from: an ambulance station, a hospital or a pharmacy.
///
/// ```
/// ServicePoint goes = new ServicePoint("Goes", new GeoPlace(51.504, 3.889));
/// ```
///
/// @param name  the name on the map
/// @param place where it is
public record ServicePoint(String name, GeoPlace place) {

    /// Reads a list of places from a file in the folder src/main/resources of your project, with on every line the latitude, the
    /// longitude and the name. Lines that start with # are skipped.
    ///
    /// @throws IllegalArgumentException if the file doesn't exist, or if a line has another number of parts
    public static List<ServicePoint> fromResource(String name) {
        return Resources.parts(name, 3).stream().map(parts -> new ServicePoint(parts[2],
                new GeoPlace(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])))).toList();
    }
}
