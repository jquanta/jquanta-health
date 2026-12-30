package jquanta.health.care;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import jquanta.health.Resources;
import org.djunits.quantity.Length;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToDoubleFunction;

/// A part of the Netherlands in squares of 500 by 500 meters, with the people who live there. It knows how far it is from one
/// place to another if you can't go through the water.
///
/// ```
/// Region zeeland = Region.fromResources("/data/.../squares_zeeland.csv", "/data/.../bridges_zeeland.csv");
/// for (PopulationCell cell : zeeland.cells()) {
///     Length distance = zeeland.overLand(station.place(), cell);
/// }
/// ```
///
/// It doesn't know the streets. The way over land goes from square to square, in sixteen directions, and over the water only on a
/// bridge. A real road has more bends, so it is longer.
public final class Region {

    private static final double SIDE = PopulationCell.SIDE.si;
    /// To the eight neighbors, and in between them like a knight in chess.
    private static final int[][] STEPS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1},
            {1, 2}, {2, 1}, {-1, 2}, {2, -1}, {1, -2}, {-2, 1}, {-1, -2}, {-2, -1}};
    /// So far from the land, a place is in the water.
    private static final double MAX_FROM_LAND = 1_500;

    /// A way over the water, such as a bridge, a dam or a tunnel.
    ///
    /// @param name such as "Zeelandbrug"
    /// @param from a place on land at one end
    /// @param to   a place on land at the other end
    public record Bridge(String name, GeoPlace from, GeoPlace to) {
    }

    /// One step from a square to another one.
    private record Step(int to, double meters) {
    }

    private record Reached(int cell, double meters) {
    }

    private final List<PopulationCell> cells;
    private final Map<DutchGrid, Integer> numbers = new HashMap<>();
    private final List<List<Step>> steps = new ArrayList<>();
    private final Map<GeoPlace, Integer> numbersOfPlaces = new ConcurrentHashMap<>();
    /// For every start that somebody asked for, the distance to all squares. A map can ask for it at the same time as your program.
    private final Map<Integer, float[]> distances = new ConcurrentHashMap<>();

    /// Makes a region.
    ///
    /// @param cells   all squares on the land, also the ones without people
    /// @param bridges the ways over the water
    /// @throws IllegalArgumentException if there are no squares, if a square is there twice, or if a bridge doesn't end on land
    public Region(List<PopulationCell> cells, List<Bridge> bridges) {
        if (cells.isEmpty()) {
            throw new IllegalArgumentException("A region needs at least one square.");
        }
        this.cells = List.copyOf(cells);
        for (int i = 0; i < cells.size(); i++) {
            if (numbers.put(cells.get(i).corner(), i) != null) {
                throw new IllegalArgumentException("The square at " + cells.get(i).corner() + " is there twice.");
            }
        }
        for (PopulationCell cell : cells) {
            List<Step> own = new ArrayList<>();
            for (int[] step : STEPS) {
                Integer to = number(cell.corner().x() + step[0] * SIDE, cell.corner().y() + step[1] * SIDE);
                if (to != null) {
                    own.add(new Step(to, Math.hypot(step[0], step[1]) * SIDE));
                }
            }
            steps.add(own);
        }
        for (Bridge bridge : bridges) {
            int from = number(bridge.from());
            int to = number(bridge.to());
            double meters = bridge.from().distanceTo(bridge.to()).si;
            steps.get(from).add(new Step(to, meters));
            steps.get(to).add(new Step(from, meters));
        }
    }

    /// Reads a region from two files in the folder src/main/resources of your project. Lines that start with # are skipped.
    ///
    /// @param squares a file with for every square on the land a line with the x and the y of its corner in the southwest, in the
    ///                Dutch grid, and its number of people
    /// @param bridges a file with for every way over the water a line with the latitude and the longitude of both ends, and a name
    /// @throws IllegalArgumentException if a file doesn't exist, or if a line has another number of parts
    public static Region fromResources(String squares, String bridges) {
        List<PopulationCell> cells = Resources.parts(squares, 3).stream()
                .map(parts -> new PopulationCell(new DutchGrid(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])),
                        Integer.parseInt(parts[2]))).toList();
        return new Region(cells, bridges(bridges));
    }

    private static List<Bridge> bridges(String file) {
        return Resources.parts(file, 5).stream().map(parts -> new Bridge(parts[4],
                new GeoPlace(Double.parseDouble(parts[0]), Double.parseDouble(parts[1])),
                new GeoPlace(Double.parseDouble(parts[2]), Double.parseDouble(parts[3])))).toList();
    }

    /// Reads a region with all its squares in rows, such as the whole Netherlands.
    ///
    /// @param people  a file with one line for every row of squares, from north to south, and a row goes from west to east. Every
    ///                number is the people in one square, and `n120` is 120 squares that are not land. The first square has its
    ///                corner in the southwest at x = 10,000 and y = 618,000 in the Dutch grid
    /// @param bridges a file with for every way over the water a line with the latitude and the longitude of both ends, and a name
    /// @throws IllegalArgumentException if a file doesn't exist, or if a line has another number of parts
    public static Region ofRows(String people, String bridges) {
        return new Region(PopulationCell.ofRows(people), bridges(bridges));
    }

    /// All squares on the land, also the ones without people.
    public List<PopulationCell> cells() {
        return cells;
    }

    /// The number of people in all squares together.
    public int people() {
        return cells.stream().mapToInt(PopulationCell::people).sum();
    }

    /// The square with this place in it. If the place is just in the water, the closest square on the land.
    ///
    /// @throws IllegalArgumentException if the place is not in this region
    public PopulationCell cellAt(GeoPlace place) {
        return cells.get(number(place));
    }

    /// How far it is from a place to the middle of a square, without going through the water. The way starts in the middle of the
    /// square with this place, so it is 0 if both are in the same square.
    ///
    /// @throws IllegalArgumentException if one of the two is not in this region, or if there is no way between them
    public Length overLand(GeoPlace from, PopulationCell to) {
        Integer end = numbers.get(to.corner());
        if (end == null) {
            throw new IllegalArgumentException("The square at " + to.corner() + " is not in this region.");
        }
        float meters = distances.computeIfAbsent(number(from), this::distancesFrom)[end];
        if (Float.isInfinite(meters)) {
            throw new IllegalArgumentException("There is no way over land from " + from + " to the square at " + to.corner() + ".");
        }
        return new Length(meters, Length.Unit.m);
    }

    /// Is there a way over land from this place to this square? To an island without a bridge, there is none.
    ///
    /// @throws IllegalArgumentException if one of the two is not in this region
    public boolean isConnected(GeoPlace from, PopulationCell to) {
        Integer end = numbers.get(to.corner());
        if (end == null) {
            throw new IllegalArgumentException("The square at " + to.corner() + " is not in this region.");
        }
        return !Float.isInfinite(distances.computeIfAbsent(number(from), this::distancesFrom)[end]);
    }

    /// All squares that you can reach over land within this distance, the closest one first. The first one is the square with this
    /// place in it. This is much quicker than asking the distance to every square, because it stops looking when it is too far.
    ///
    /// @param most the longest way that is still all right
    /// @throws IllegalArgumentException if the place is not in this region
    public List<PopulationCell> within(GeoPlace from, Length most) {
        List<PopulationCell> reached = new ArrayList<>();
        distancesFrom(number(from), (float) most.si, reached);
        return List.copyOf(reached);
    }

    /// A grid for on the map, with one value for every square. A place without a square, such as the water, has no color.
    ///
    /// @param value the value of a square, or Double.NaN for no color
    public GeoGrid grid(ToDoubleFunction<PopulationCell> value) {
        double west = cells.stream().mapToDouble(cell -> cell.corner().x()).min().orElseThrow();
        double east = cells.stream().mapToDouble(cell -> cell.corner().x()).max().orElseThrow();
        double south = cells.stream().mapToDouble(cell -> cell.corner().y()).min().orElseThrow();
        double north = cells.stream().mapToDouble(cell -> cell.corner().y()).max().orElseThrow();
        // The first row is the north
        double[][] values = new double[(int) ((north - south) / SIDE) + 1][(int) ((east - west) / SIDE) + 1];
        for (double[] row : values) {
            Arrays.fill(row, Double.NaN);
        }
        for (PopulationCell cell : cells) {
            int row = (int) ((north - cell.corner().y()) / SIDE);
            int column = (int) ((cell.corner().x() - west) / SIDE);
            values[row][column] = value.applyAsDouble(cell);
        }
        return GeoGrid.ofDutchGrid(new DutchGrid(west, south), PopulationCell.SIDE, values);
    }

    /// The outline of a group of squares, without the lines between them.
    ///
    /// @throws IllegalArgumentException if there are no squares
    public static GeoPolygon outline(List<PopulationCell> squares) {
        // Every side, with the square on the left. Two squares next to each other have the same side, in opposite directions
        Map<DutchGrid, List<DutchGrid>> sides = new LinkedHashMap<>();
        for (PopulationCell square : squares) {
            double x = square.corner().x();
            double y = square.corner().y();
            List<DutchGrid> corners = List.of(square.corner(), new DutchGrid(x + SIDE, y), new DutchGrid(x + SIDE, y + SIDE),
                    new DutchGrid(x, y + SIDE));
            for (int i = 0; i < 4; i++) {
                DutchGrid from = corners.get(i);
                DutchGrid to = corners.get((i + 1) % 4);
                List<DutchGrid> back = sides.get(to);
                if (back == null || !back.remove(from)) {
                    sides.computeIfAbsent(from, key -> new ArrayList<>()).add(to);
                } else if (back.isEmpty()) {
                    sides.remove(to);
                }
            }
        }
        List<GeoPolygon.Ring> rings = new ArrayList<>();
        while (!sides.isEmpty()) {
            List<DutchGrid> ring = new ArrayList<>();
            DutchGrid start = sides.keySet().iterator().next();
            DutchGrid here = start;
            do {
                ring.add(here);
                List<DutchGrid> next = sides.get(here);
                DutchGrid to = next.removeLast();
                if (next.isEmpty()) {
                    sides.remove(here);
                }
                here = to;
            } while (!here.equals(start));
            rings.add(new GeoPolygon.Ring(ring.stream().map(DutchGrid::toPlace).toList(), area(ring) < 0));
        }
        return new GeoPolygon(rings);
    }

    /// More than 0 if the corners go against the clock.
    private static double area(List<DutchGrid> ring) {
        double sum = 0;
        for (int i = 0; i < ring.size(); i++) {
            DutchGrid from = ring.get(i);
            DutchGrid to = ring.get((i + 1) % ring.size());
            sum += from.x() * to.y() - to.x() * from.y();
        }
        return sum / 2;
    }

    /// The algorithm of Dijkstra: always go on from the closest square that isn't finished.
    private float[] distancesFrom(int start) {
        double[] shortest = distancesFrom(start, Float.POSITIVE_INFINITY, new ArrayList<>());
        // A program can ask for hundreds of starts. A float takes half the memory, and is still right to a centimeter
        float[] result = new float[shortest.length];
        for (int i = 0; i < result.length; i++) {
            result[i] = (float) shortest[i];
        }
        return result;
    }

    /// Looks for the shortest ways, and stops after this many meters. The squares that it reaches are added to the list.
    private double[] distancesFrom(int start, float most, List<PopulationCell> reached) {
        double[] shortest = new double[cells.size()];
        Arrays.fill(shortest, Double.POSITIVE_INFINITY);
        shortest[start] = 0;
        PriorityQueue<Reached> queue = new PriorityQueue<>(Comparator.comparingDouble(Reached::meters));
        queue.add(new Reached(start, 0));
        while (!queue.isEmpty()) {
            Reached here = queue.remove();
            if (here.meters() > shortest[here.cell()]) {
                continue;
            }
            if ((float) here.meters() > most) {
                break;
            }
            reached.add(cells.get(here.cell()));
            for (Step step : steps.get(here.cell())) {
                double meters = here.meters() + step.meters();
                if (meters < shortest[step.to()]) {
                    shortest[step.to()] = meters;
                    queue.add(new Reached(step.to(), meters));
                }
            }
        }
        return shortest;
    }

    private Integer number(double x, double y) {
        // Outside the grid, there are no squares
        return x < 0 || x > 300_000 || y < 300_000 || y > 630_000 ? null : numbers.get(new DutchGrid(x, y));
    }

    private int number(GeoPlace place) {
        return numbersOfPlaces.computeIfAbsent(place, this::find);
    }

    private int find(GeoPlace place) {
        DutchGrid grid = DutchGrid.of(place);
        Integer own = number(Math.floor(grid.x() / SIDE) * SIDE, Math.floor(grid.y() / SIDE) * SIDE);
        if (own != null) {
            return own;
        }
        int closest = -1;
        double best = MAX_FROM_LAND;
        for (int i = 0; i < cells.size(); i++) {
            DutchGrid corner = cells.get(i).corner();
            double meters = Math.hypot(corner.x() + SIDE / 2 - grid.x(), corner.y() + SIDE / 2 - grid.y());
            if (meters < best) {
                best = meters;
                closest = i;
            }
        }
        if (closest < 0) {
            throw new IllegalArgumentException(place + " is not in this region, or it is in the water.");
        }
        return closest;
    }
}
