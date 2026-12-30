package jquanta.health.exercises.level1;

import jquanta.common.Probability;
import jquanta.common.charts.SimpleChart;
import jquanta.common.maps.GeoPlace;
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
import java.util.Comparator;
import java.util.List;

/**
 * Solution of the exercise in exercises/docs/level-1/1_which_pump.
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
        // Step 1
        System.out.println(allDeaths() + " deaths at " + ADDRESSES.size() + " addresses");

        // Step 2 and 3
        for (ServicePoint pump : PUMPS) {
            System.out.println(pump.name() + ": " + deathsNear(pump));
        }
        pumpMap().show();

        // Step 4
        for (int meters : new int[] {50, 100, 150, 200, 250, 300, 400}) {
            System.out.println("Within " + meters + " m of Broad Street: " + deathsWithin(PUMPS.getFirst(), meters(meters)));
        }

        // Step 5
        System.out.printf("Workhouse: %s. The same part of 70 brewers: %.1f%n", part(5, 535), 70 * part(5, 535).value());

        // Step 6
        dayChart().show();
        System.out.println("Fell ill before the handle was off: " + illBefore(HANDLE_OFF) + ", from that day on: "
                + (illBefore(LocalDate.MAX) - illBefore(HANDLE_OFF)));

        // Extra challenges
        List<ServicePoint> others = PUMPS.subList(1, PUMPS.size());
        for (ServicePoint pump : others) {
            System.out.println("Without Broad Street, " + pump.name() + ": " + deaths(addressesNear(pump, others)));
        }
        for (ServicePoint pump : PUMPS.subList(0, 2)) {
            System.out.printf("%s: %.1f deaths at an address%n", pump.name(), averageDeaths(pump));
        }
        System.out.printf("From the middle to the pump: %.0f m%n", middle().distanceTo(PUMPS.getFirst().place()).si);
    }

    /** Step 1: how many people died, at all addresses together. */
    static int allDeaths() {
        int deaths = 0;
        for (CholeraAddress address : ADDRESSES) {
            deaths += address.deaths();
        }
        return deaths;
    }

    /** Step 2: how far it is from this address to this pump, in a straight line. */
    static Length distance(CholeraAddress address, ServicePoint pump) {
        return address.place().distanceTo(pump.place());
    }

    /** Step 2: the pump with the shortest distance. */
    static ServicePoint nearest(CholeraAddress address) {
        ServicePoint best = PUMPS.getFirst();
        for (ServicePoint pump : PUMPS) {
            if (distance(address, pump).lt(distance(address, best))) {
                best = pump;
            }
        }
        return best;
    }

    /** Step 3: how many people died at the addresses that have this pump as the nearest one. */
    static int deathsNear(ServicePoint pump) {
        int deaths = 0;
        for (CholeraAddress address : ADDRESSES) {
            if (nearest(address).equals(pump)) {
                deaths += address.deaths();
            }
        }
        return deaths;
    }

    /** Step 4: how many people died at the addresses that are at most this far from a pump. */
    static int deathsWithin(ServicePoint pump, Length farthest) {
        int deaths = 0;
        for (CholeraAddress address : ADDRESSES) {
            if (distance(address, pump).le(farthest)) {
                deaths += address.deaths();
            }
        }
        return deaths;
    }

    /** Step 5: which part of a group died. */
    static Probability part(int deaths, int people) {
        return new Probability((double) deaths / people);
    }

    /** Step 6: how many people fell ill before this day. */
    static int illBefore(LocalDate day) {
        int ill = 0;
        for (OutbreakDay one : DAYS) {
            if (one.day().isBefore(day)) {
                ill += one.ill();
            }
        }
        return ill;
    }

    /** Extra challenge: the addresses that have this pump as the nearest one, if there are only these pumps. */
    static List<CholeraAddress> addressesNear(ServicePoint pump, List<ServicePoint> pumps) {
        return ADDRESSES.stream().filter(address -> pumps.stream()
                .min(Comparator.comparing(one -> distance(address, one).si)).orElseThrow().equals(pump)).toList();
    }

    static int deaths(List<CholeraAddress> addresses) {
        return addresses.stream().mapToInt(CholeraAddress::deaths).sum();
    }

    /** Extra challenge: how many people died at one address around this pump, on average. */
    static double averageDeaths(ServicePoint pump) {
        List<CholeraAddress> addresses = addressesNear(pump, PUMPS);
        return (double) deaths(addresses) / addresses.size();
    }

    /** Extra challenge: the average place of all people who died. */
    static GeoPlace middle() {
        double latitude = 0;
        double longitude = 0;
        for (CholeraAddress address : ADDRESSES) {
            latitude += address.deaths() * address.place().latitude();
            longitude += address.deaths() * address.place().longitude();
        }
        return new GeoPlace(latitude / allDeaths(), longitude / allDeaths());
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
