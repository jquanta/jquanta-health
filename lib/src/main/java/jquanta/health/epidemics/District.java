package jquanta.health.epidemics;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.health.care.PopulationCell;
import org.djunits.quantity.Length;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToDoubleFunction;

/// A square of 10 by 10 kilometers in the Netherlands, with the people who live there. For an epidemic, the small squares of
/// [PopulationCell] are too many: people meet others far outside their own one.
///
/// @param corner the corner in the southwest. Its x and its y are a multiple of 10 kilometers
/// @param people the number of residents, more than 0
public record District(DutchGrid corner, int people) {

    /// The side of a square: 10 kilometers.
    public static final Length SIDE = new Length(10, Length.Unit.km);

    /// Makes a district.
    ///
    /// @throws IllegalArgumentException if the corner is not a multiple of 10 kilometers, or if nobody lives there
    public District {
        if (corner.x() % SIDE.si != 0 || corner.y() % SIDE.si != 0) {
            throw new IllegalArgumentException("The corner of a district is a multiple of 10 km, and " + corner + " is not.");
        }
        if (people <= 0) {
            throw new IllegalArgumentException("A district needs people.");
        }
    }

    /// Puts small squares together to districts. A district without people is left out.
    public static List<District> of(List<PopulationCell> cells) {
        Map<Double, Map<Double, Integer>> rows = new TreeMap<>();
        for (PopulationCell cell : cells) {
            if (cell.people() > 0) {
                rows.computeIfAbsent(down(cell.corner().y()), y -> new TreeMap<>())
                        .merge(down(cell.corner().x()), cell.people(), Integer::sum);
            }
        }
        return rows.entrySet().stream().flatMap(row -> row.getValue().entrySet().stream()
                .map(cell -> new District(new DutchGrid(cell.getKey(), row.getKey()), cell.getValue()))).toList();
    }

    private static double down(double meters) {
        return Math.floor(meters / SIDE.si) * SIDE.si;
    }

    /// The middle of the square.
    public GeoPlace center() {
        return new DutchGrid(corner.x() + SIDE.si / 2, corner.y() + SIDE.si / 2).toPlace();
    }

    /// Is this place in the square?
    public boolean contains(GeoPlace place) {
        DutchGrid grid = DutchGrid.of(place);
        return down(grid.x()) == corner.x() && down(grid.y()) == corner.y();
    }

    /// A grid for on the map, with one value for every district. A place without a district has no color.
    ///
    /// @param value the value of a district, or Double.NaN for no color
    public static GeoGrid grid(List<District> districts, ToDoubleFunction<District> value) {
        double west = districts.stream().mapToDouble(district -> district.corner().x()).min().orElseThrow();
        double east = districts.stream().mapToDouble(district -> district.corner().x()).max().orElseThrow();
        double south = districts.stream().mapToDouble(district -> district.corner().y()).min().orElseThrow();
        double north = districts.stream().mapToDouble(district -> district.corner().y()).max().orElseThrow();
        // The first row is the north
        double[][] values = new double[(int) ((north - south) / SIDE.si) + 1][(int) ((east - west) / SIDE.si) + 1];
        for (double[] row : values) {
            Arrays.fill(row, Double.NaN);
        }
        for (District district : districts) {
            values[(int) ((north - district.corner().y()) / SIDE.si)][(int) ((district.corner().x() - west) / SIDE.si)] =
                    value.applyAsDouble(district);
        }
        return GeoGrid.ofDutchGrid(new DutchGrid(west, south), SIDE, values);
    }
}
