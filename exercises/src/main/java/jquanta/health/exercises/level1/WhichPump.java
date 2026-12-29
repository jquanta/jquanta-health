package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoPolygon;
import jquanta.common.maps.SimpleMap;
import jquanta.health.care.ServicePoint;
import jquanta.health.epidemics.CholeraAddress;
import jquanta.health.epidemics.OutbreakDay;
import org.djunits.quantity.Length;

import java.awt.Color;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Exercise: which pump made these people ill?
 *
 * The assignment is in exercises/docs/level-1/1_which_pump. Every method below
 * that says TODO is yours to finish.
 */
public class WhichPump {

    static final List<CholeraAddress> ADDRESSES = CholeraAddress.fromResource("/data/united-kingdom/john-snow/deaths.csv");
    /** Eight pumps in the street. Broad Street is the first one. */
    static final List<ServicePoint> PUMPS = ServicePoint.fromResource("/data/united-kingdom/john-snow/pumps.csv");
    static final List<OutbreakDay> DAYS = OutbreakDay.fromResource("/data/united-kingdom/john-snow/days.csv");
    /** On this day, the handle of the pump in Broad Street was taken off. */
    static final LocalDate HANDLE_OFF = LocalDate.of(1854, 9, 8);

    /** The map gives these colors to the pumps, so the circles get the same ones. */
    private static final Color[] COLORS = {new Color(0xC8452F), new Color(0x1F5FA8), new Color(0x2F8F4E), new Color(0x8E44AD),
            new Color(0xD98200), Color.DARK_GRAY};

    public static void main(String[] args) {
        // Your program starts here
    }

    /** Step 1: how many people died, at all addresses together. */
    static int allDeaths() {
        return 0; // TODO
    }

    /** Step 2: how far it is from this address to this pump, in a straight line. */
    static Length distance(CholeraAddress address, ServicePoint pump) {
        return null; // TODO
    }

    /** Step 2: the pump with the shortest distance. */
    static ServicePoint nearest(CholeraAddress address) {
        return null; // TODO
    }

    /** Step 3: how many people died at the addresses that have this pump as the nearest one. */
    static int deathsNear(ServicePoint pump) {
        return 0; // TODO
    }

    /** Step 4: how many people died at the addresses that are at most this far from a pump. */
    static int deathsWithin(ServicePoint pump, Length farthest) {
        return 0; // TODO
    }

    /** Step 5: which part of a group died. */
    static Probability part(int deaths, int people) {
        return null; // TODO
    }

    /** Step 6: how many people fell ill before this day. */
    static int illBefore(LocalDate day) {
        return 0; // TODO
    }

    static Length meters(double number) {
        return new Length(number, Length.Unit.m);
    }

    /** Step 3: a circle at every address, with the color of its nearest pump. More deaths make a larger circle. */
    static SimpleMap pumpMap() {
        SimpleMap map = new SimpleMap("Soho, London, in September 1854");
        for (int i = 0; i < PUMPS.size(); i++) {
            ServicePoint pump = PUMPS.get(i);
            List<GeoPolygon.Ring> circles = new ArrayList<>();
            for (CholeraAddress address : ADDRESSES) {
                if (nearest(address).equals(pump)) {
                    Length radius = meters(2.5 * Math.sqrt(address.deaths()));
                    circles.addAll(GeoPolygon.circle(address.place(), radius).rings());
                }
            }
            if (!circles.isEmpty()) {
                map.addArea("Nearest: " + pump.name(), new GeoPolygon(circles), COLORS[i % COLORS.length]);
            }
        }
        for (ServicePoint pump : PUMPS) {
            map.addPlace(pump.name(), pump.place());
        }
        map.addSource("Addresses and pumps: John Snow, Robin Wilson and mdsr", "https://github.com/mdsr-book/mdsr");
        return map;
    }

    /** Step 6: how many people fell ill on every day. */
    static SimpleChart dayChart() {
        SimpleChart chart = new SimpleChart("Cholera around Broad Street");
        chart.setXAxis("Day of September 1854");
        chart.setYAxis("People");
        for (OutbreakDay one : DAYS) {
            long day = LocalDate.of(1854, 8, 31).until(one.day(), ChronoUnit.DAYS);
            chart.addPoint("Fell ill, and died later", day, one.ill());
            chart.addPoint("Died", day, one.deaths());
        }
        chart.addPoint("The handle is off", 8, 0);
        chart.addPoint("The handle is off", 8, 150);
        return chart;
    }
}
