package jquanta.health.care;

import jquanta.common.maps.DutchGrid;
import jquanta.common.maps.GeoGrid;
import jquanta.common.maps.GeoPlace;
import jquanta.common.maps.GeoPolygon;
import org.djunits.quantity.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RegionTest {

    private static final Region ISLANDS = Region.fromResources("/care/squares.csv", "/care/bridges.csv");

    @Test
    public void testReadTheFiles() {
        assertEquals(6, ISLANDS.cells().size());
        assertEquals(100, ISLANDS.people());
        assertEquals(new PopulationCell(new DutchGrid(100_000, 400_000), 10), ISLANDS.cells().getFirst());
        assertThrows(IllegalArgumentException.class, () -> Region.fromResources("/care/none.csv", "/care/bridges.csv"));
        assertThrows(IllegalArgumentException.class, () -> Region.fromResources("/care/bridges.csv", "/care/bridges.csv"));
        assertEquals(List.of("Mill", "Old Harbor"),
                ServicePoint.fromResource("/care/places.csv").stream().map(ServicePoint::name).toList());
    }

    @Test
    public void testThePlaceInASquare() {
        assertEquals(20, ISLANDS.cellAt(place(101_499, 400_001)).people());
        // Just in the water: the closest square
        assertEquals(30, ISLANDS.cellAt(place(99_800, 401_600)).people());
        assertThrows(IllegalArgumentException.class, () -> ISLANDS.cellAt(place(103_300, 400_250)));
    }

    /** From north to east, a car goes around the corner, or a bit less around with a knight's move. */
    @Test
    public void testOverLand() {
        GeoPlace north = ISLANDS.cells().get(4).center();
        assertEquals(0, ISLANDS.overLand(north, ISLANDS.cells().get(4)).si, 0.01);
        assertEquals(1_000, ISLANDS.overLand(north, ISLANDS.cells().getFirst()).si, 0.01);
        double knight = Math.hypot(500, 1_000);
        assertEquals(500 + knight, ISLANDS.overLand(north, ISLANDS.cells().get(2)).si, 0.01);
        // The bridge goes straight over the water
        double bridge = new GeoPlace(51.58859, 4.61160).distanceTo(new GeoPlace(51.58896, 4.66931)).si;
        assertEquals(4_000, bridge, 20);
        double all = ISLANDS.overLand(north, ISLANDS.cells().get(2)).si + bridge;
        assertEquals(all, ISLANDS.overLand(north, ISLANDS.cells().getLast()).si, 0.01);
        assertEquals(all, ISLANDS.overLand(ISLANDS.cells().getLast().center(), ISLANDS.cells().get(4)).si, 0.01);
    }

    /** The squares within a distance are the ones that overLand gives the same or a shorter way to. */
    @Test
    public void testWithin() {
        GeoPlace north = ISLANDS.cells().get(4).center();
        assertEquals(List.of(ISLANDS.cells().get(4)), ISLANDS.within(north, new Length(499, Length.Unit.m)));
        // Exactly as far as the way itself still counts
        assertTrue(ISLANDS.within(north, new Length(1, Length.Unit.km)).contains(ISLANDS.cells().getFirst()));
        for (int meters = 0; meters <= 7_000; meters += 250) {
            Length most = new Length(meters, Length.Unit.m);
            List<PopulationCell> reached = ISLANDS.within(north, most);
            assertEquals(ISLANDS.cells().stream().filter(cell -> ISLANDS.overLand(north, cell).le(most)).count(), reached.size());
            assertTrue(reached.stream().allMatch(cell -> ISLANDS.overLand(north, cell).le(most)));
        }
        // Over the bridge too, and the farthest one last
        assertEquals(6, ISLANDS.within(north, new Length(7, Length.Unit.km)).size());
        assertEquals(ISLANDS.cells().getLast(), ISLANDS.within(north, new Length(7, Length.Unit.km)).getLast());
        assertThrows(IllegalArgumentException.class, () -> ISLANDS.within(place(103_300, 400_250), new Length(1, Length.Unit.km)));
    }

    @Test
    public void testNoWay() {
        Region alone = new Region(ISLANDS.cells(), List.of());
        PopulationCell last = alone.cells().getLast();
        assertThrows(IllegalArgumentException.class, () -> alone.overLand(alone.cells().getFirst().center(), last));
        PopulationCell other = new PopulationCell(new DutchGrid(200_000, 400_000), 1);
        assertThrows(IllegalArgumentException.class, () -> alone.overLand(last.center(), other));
    }

    @Test
    public void testTheGrid() {
        GeoGrid people = ISLANDS.grid(PopulationCell::people);
        assertEquals(3, people.rows());
        assertEquals(11, people.columns());
        assertEquals(30, people.value(0, 0));
        assertEquals(40, people.value(2, 10));
        assertTrue(Double.isNaN(people.value(0, 1)));
    }

    @Test
    public void testTheOutline() {
        GeoPolygon islands = Region.outline(ISLANDS.cells());
        assertEquals(2, islands.rings().size());
        // The Dutch grid and a round Earth differ by less than half a percent
        assertEquals(1.5, islands.area().getInUnit(Area.Unit.km2), 0.0075);
        // Eight squares around a pond
        List<PopulationCell> around = List.of(cell(0, 0), cell(1, 0), cell(2, 0), cell(0, 1), cell(2, 1), cell(0, 2), cell(1, 2),
                cell(2, 2));
        GeoPolygon pond = Region.outline(around);
        assertEquals(2, pond.rings().size());
        assertEquals(1, pond.rings().stream().filter(GeoPolygon.Ring::hole).count());
        assertEquals(2, pond.area().getInUnit(Area.Unit.km2), 0.01);
        assertFalse(pond.contains(place(100_750, 400_750)));
    }

    @Test
    public void testWrongSquares() {
        assertThrows(IllegalArgumentException.class, () -> new Region(List.of(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Region(List.of(cell(0, 0), cell(0, 0)), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new PopulationCell(new DutchGrid(100_100, 400_000), 1));
        assertThrows(IllegalArgumentException.class, () -> new PopulationCell(new DutchGrid(100_000, 400_000), -99_997));
    }

    private static PopulationCell cell(int column, int row) {
        return new PopulationCell(new DutchGrid(100_000 + 500 * column, 400_000 + 500 * row), 5);
    }

    private static GeoPlace place(double x, double y) {
        return new DutchGrid(x, y).toPlace();
    }
}
