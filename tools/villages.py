"""Makes the list of villages and towns for the exercise about the ambulance stations, in
exercises/src/main/resources/data/netherlands/openstreetmap/villages_zeeland.csv.

    python3 tools/villages.py

It asks OpenStreetMap for all villages and towns in and around Zeeland, as they were on 26 December 2026, and keeps the ones on
a square of squares_zeeland.csv: run zeeland.py first. The data of OpenStreetMap have the license ODbL 1.0.
You need Python 3.9 or newer, and nothing else.
"""
import json
import pathlib
import urllib.parse
import urllib.request

SERVER = "https://overpass-api.de/api/interpreter"
QUESTION = """[out:json][timeout:60][date:"2026-12-26T16:00:00Z"];
node["place"~"^(city|town|village)$"](51.18,3.33,51.78,4.30);
out;"""
FOLDER = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/netherlands"


def dutch_grid(latitude, longitude):
    """The place in the Dutch grid, in meters: the same formulas as DutchGrid in JQuanta Common."""
    a = 0.36 * (latitude - 52.15517440)
    b = 0.36 * (longitude - 5.38720621)
    x = (155000 + 190094.945 * b - 11832.228 * a * b - 114.221 * a ** 2 * b - 32.391 * b ** 3 - 0.705 * a
         - 2.340 * a ** 3 * b - 0.608 * a * b ** 3 - 0.008 * b ** 2 + 0.148 * a ** 2 * b ** 3)
    y = (463000 + 309056.544 * a + 3638.893 * b ** 2 + 73.077 * a ** 2 - 157.984 * a * b ** 2 + 59.788 * a ** 3
         + 0.433 * b - 6.439 * a ** 2 * b ** 2 - 0.032 * a * b + 0.092 * b ** 4 - 0.054 * a * b ** 4)
    return x, y


def main():
    squares = set()
    for line in (FOLDER / "cbs/squares_zeeland.csv").read_text(encoding="utf-8").splitlines():
        if not line.startswith("#"):
            x, y, _ = line.split(", ")
            squares.add((int(x), int(y)))
    question = urllib.parse.urlencode({"data": QUESTION}).encode()
    request = urllib.request.Request(SERVER, question, {"User-Agent": "education-exercise-builder/1.0"})
    with urllib.request.urlopen(request) as answer:
        places = json.load(answer)["elements"]
    lines = ["# The villages and towns of Zeeland, from OpenStreetMap on 26 December 2026: see SOURCE.md. On every line the latitude,",
             "# the longitude and the name."]
    for place in sorted(places, key=lambda place: place["tags"]["name"]):
        x, y = dutch_grid(place["lat"], place["lon"])
        if (int(x // 500) * 500, int(y // 500) * 500) in squares:
            lines.append(f"{place['lat']:.4f}, {place['lon']:.4f}, {place['tags']['name']}")
    file = FOLDER / "openstreetmap/villages_zeeland.csv"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(len(lines) - 2, "villages and towns,", file.stat().st_size, "bytes")


if __name__ == "__main__":
    main()
