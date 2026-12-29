package jquanta.health.care;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.health.Resources;
import org.djunits.quantity.Length;

import java.util.ArrayList;
import java.util.List;

/// A square of 500 by 500 meters, with the number of people who live there. Statistics Netherlands (CBS) counts the people in
/// all squares of the Netherlands.
///
/// @param corner the corner in the southwest. Its x and its y are a multiple of 500 meters
/// @param people the number of residents, 0 if nobody lives there
public record PopulationCell(DutchGrid corner, int people) {

    /// The side of a square: 500 meters.
    public static final Length SIDE = new Length(500, Length.Unit.m);

    /// Makes a square.
    ///
    /// @throws IllegalArgumentException if the corner is not a multiple of 500 meters, or if there are less than 0 people
    public PopulationCell {
        if (corner.x() % SIDE.si != 0 || corner.y() % SIDE.si != 0) {
            throw new IllegalArgumentException("The corner of a square is a multiple of 500 meters, and " + corner + " is not.");
        }
        if (people < 0) {
            throw new IllegalArgumentException("A square can't have " + people + " people.");
        }
    }

    /// Reads the squares of a whole country from a file with rows, see [Region#ofRows].
    ///
    /// @throws IllegalArgumentException if the file doesn't exist
    public static List<PopulationCell> ofRows(String file) {
        List<PopulationCell> cells = new ArrayList<>();
        double y = 618_000;
        for (String row : Resources.lines(file)) {
            double x = 10_000;
            for (String part : row.split(" ")) {
                if (part.startsWith("n")) {
                    x += SIDE.si * Integer.parseInt(part.substring(1));
                } else {
                    cells.add(new PopulationCell(new DutchGrid(x, y), Integer.parseInt(part)));
                    x += SIDE.si;
                }
            }
            y -= SIDE.si;
        }
        return cells;
    }

    /// The middle of the square.
    public GeoPlace center() {
        return new DutchGrid(corner.x() + SIDE.si / 2, corner.y() + SIDE.si / 2).toPlace();
    }
}
