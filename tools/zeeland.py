"""Makes the squares of Zeeland for the exercise about the ambulance stations, in
exercises/src/main/resources/data/netherlands/cbs/squares_zeeland.csv.

    python3 tools/zeeland.py

It downloads the squares of 500 by 500 meters of Statistics Netherlands (CBS) with the number of residents, and the outlines
of the provinces. Both have the license CC BY 4.0. You need Python 3.9 or newer, and nothing else.
"""
import hashlib
import io
import json
import pathlib
import sqlite3
import tempfile
import urllib.request
import zipfile

SQUARES = ("https://download.cbs.nl/vierkant/500/2026-cbs_vk500_2023_vol.zip",
           "ffed6fc6806d85bd75bbf90874d072d818818cfdc424598a38efa526f3fc31f0")
PROVINCES = ("https://service.pdok.nl/cbs/gebiedsindelingen/2023/wfs/v1_0?request=GetFeature&service=WFS&version=2.0.0"
             "&typeNames=gebiedsindelingen:provincie_gegeneraliseerd&outputFormat=application/json",
             "685ad0137c142edfce6a88507e2e553c1f6924a0ebdf19a8d794d83b30b3821e")
FILE = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/netherlands/cbs/squares_zeeland.csv"

SIDE = 500


def download(source):
    address, sha_256 = source
    with urllib.request.urlopen(address) as answer:
        data = answer.read()
    if hashlib.sha256(data).hexdigest() != sha_256:
        raise SystemExit("This is another file than the one we used. Look at it first: " + address)
    return data


def residents(archive):
    """The residents of every square. The name of a square, such as E0320N3915, is its corner in the southwest."""
    with tempfile.TemporaryDirectory() as folder:
        file = pathlib.Path(folder) / "squares.gpkg"
        with zipfile.ZipFile(io.BytesIO(archive)) as content:
            file.write_bytes(content.read("cbs_vk500_2023_vol.gpkg"))
        database = sqlite3.connect(file)
        rows = database.execute("select crs28992res500m, aantal_inwoners from cbs_vk500_2023").fetchall()
        database.close()
    result = {}
    for name, people in rows:
        x, y = name[1:].split("N")
        # Fewer than five people is a secret, and the number is less than 0
        result[(int(x) * 100, int(y) * 100)] = max(people, 0)
    return result


def crossings(rings, y):
    """Where the line from west to east at this height goes in and out of an area."""
    found = []
    for ring in rings:
        for (x1, y1), (x2, y2) in zip(ring, ring[1:]):
            if (y1 > y) != (y2 > y):
                found.append((x2 - x1) * (y - y1) / (y2 - y1) + x1)
    return sorted(found)


def parts(rings, bounds):
    """How much of every square is in this area: from 0 to 100, for 10 by 10 places in it."""
    west, south, east, north = bounds
    result = {}
    step = SIDE // 10
    for y in range(south, north, step):
        found = crossings(rings, y + step / 2)
        for start, end in zip(found[::2], found[1::2]):
            for x in range(max(west, int(start // step) * step), min(east, int(end) + step), step):
                if start <= x + step / 2 < end:
                    corner = (x // SIDE * SIDE, y // SIDE * SIDE)
                    result[corner] = result.get(corner, 0) + 1
    return result


def without_empty_islands(rows):
    """Only the pieces of land with people. Two squares belong together if they are next to each other, or like a knight's move."""
    left = {(x, y): here for x, y, here in rows}
    result = []
    while left:
        start = next(iter(left))
        piece, waiting = {start: left.pop(start)}, [start]
        while waiting:
            x, y = waiting.pop()
            for i in range(-2, 3):
                for j in range(-2, 3):
                    corner = (x + i * SIDE, y + j * SIDE)
                    if abs(i) + abs(j) < 4 and (abs(i) < 2 or abs(j) == 1) and (abs(j) < 2 or abs(i) == 1) and corner in left:
                        piece[corner] = left.pop(corner)
                        waiting.append(corner)
        if sum(piece.values()) > 0:
            result += [(x, y, here) for (x, y), here in piece.items()]
    return sorted(result)


def main():
    people = residents(download(SQUARES))
    provinces = {}
    for feature in json.loads(download(PROVINCES))["features"]:
        rings = [ring for part in feature["geometry"]["coordinates"] for ring in part]
        provinces[feature["properties"]["statnaam"]] = rings
    corners = [place for ring in provinces["Zeeland"] for place in ring]
    bounds = [int(min(x for x, y in corners) // SIDE * SIDE), int(min(y for x, y in corners) // SIDE * SIDE),
              int(max(x for x, y in corners) // SIDE + 1) * SIDE, int(max(y for x, y in corners) // SIDE + 1) * SIDE]
    own = parts(provinces["Zeeland"], bounds)
    others = [parts(rings, bounds) for name, rings in provinces.items() if name != "Zeeland"]

    rows = []
    for corner, part in sorted(own.items()):
        here = people.get(corner, 0)
        # Half of the square is land of Zeeland. If people live there, less land is also enough, as long as another
        # province doesn't have more of it
        if part >= 50 or here > 0 and all(part >= other.get(corner, 0) for other in others):
            rows.append((corner[0], corner[1], here))
    rows = without_empty_islands(rows)
    lines = ["# All squares of 500 by 500 meters on the land of Zeeland, with the number of residents on 1 January 2023, by",
             "# Statistics Netherlands (CBS): see SOURCE.md. The first two numbers are the corner in the southwest, in the Dutch",
             "# grid, in meters. The third one is the number of people."]
    lines += [f"{x}, {y}, {here}" for x, y, here in rows]
    FILE.parent.mkdir(parents=True, exist_ok=True)
    FILE.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(len(rows), "squares,", sum(row[2] > 0 for row in rows), "with residents,", sum(row[2] for row in rows),
          "people,", FILE.stat().st_size, "bytes")


if __name__ == "__main__":
    main()
