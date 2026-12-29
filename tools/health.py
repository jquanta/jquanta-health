"""Makes the data about hospitals, the first wave of COVID-19, and the cholera of 1854, in exercises/src/main/resources/data.

    pip install openpyxl rdata pyproj
    python3 tools/health.py

It downloads everything first, to tools/.cache. SOURCE.md in every folder tells who made the data, and what we changed.
"""
import csv
import io
import json
import pathlib
import urllib.request
import warnings
import zipfile

import numpy
import openpyxl
import rdata
from pyproj import Transformer

HERE = pathlib.Path(__file__).parent
CACHE = HERE / ".cache"
DATA = HERE.parent / "exercises/src/main/resources/data"
GITHUB = "https://raw.githubusercontent.com/"
HOSPITALS = "https://www.vzinfo.nl/sites/default/files/2026-07/Locaties-SEH-AV-2026-RIVM.xlsx"
POSTCODES = GITHUB + "zauberware/postal-codes-json-xml-csv/master/data/NL.zip"
PROVINCES = GITHUB + "cartomap/nl/gh-pages/rd/provincie_2020.geojson"
ADMISSIONS = GITHUB + "J535D165/CoronaWatchNL/master/data-geo/data-provincial/RIVM_NL_provincial.csv"
DEATHS = GITHUB + "mdsr-book/mdsr/master/data/CholeraDeaths.rda"
PUMPS = GITHUB + "mdsr-book/mdsr/master/data/CholeraPumps.rda"

# Names that are clearer for somebody who doesn't live there
NAMES = {"Hilversum": "Tergooi MC Hilversum", "MST Enschede": "Medisch Spectrum Twente Enschede",
         "Dijklander Ziekenhuis": "Dijklander Ziekenhuis Purmerend", "Franciscus Gasthuis": "Franciscus Gasthuis Rotterdam",
         "Saxenburgh Medisch Centrum": "Saxenburgh Medisch Centrum Hardenberg", "Laurentis Ziekenhuis Roermond": "Laurentius Ziekenhuis Roermond",
         "Ommelander Ziekenhuis Groningen loc Scheemda": "Ommelander Ziekenhuis Scheemda",
         "IJsselland Ziekenhuis Capelle aan de Ijssel": "IJsselland Ziekenhuis Capelle aan den IJssel",
         "Groene Hart Ziekenhuis Bleulandweg Gouda": "Groene Hart Ziekenhuis Gouda",
         "Amphia Ziekenhuis Breda Molengracht": "Amphia Ziekenhuis Breda"}
# In the order of the file. We found the names by laying the thirteen pumps on the map of Snow over these eight
PUMP_NAMES = ["Broad Street", "Crown Chapel", "Great Marlborough Street", "Dean Street", "South Soho", "Bridle Street",
              "Coventry Street", "Warwick Street"]


def download(address):
    CACHE.mkdir(exist_ok=True)
    file = CACHE / address.split("/")[-1]
    if not file.exists():
        file.write_bytes(urllib.request.urlopen(address).read())
    return file


def write(folder, name, lines):
    (DATA / folder).mkdir(parents=True, exist_ok=True)
    (DATA / folder / name).write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, len(lines))


def hospitals():
    with zipfile.ZipFile(download(POSTCODES)) as archive:
        rows = csv.DictReader(io.StringIO(archive.read("zipcodes.nl.csv").decode("utf-8")))
        places = {row["zipcode"]: (float(row["latitude"]), float(row["longitude"])) for row in rows}
    sheet = openpyxl.load_workbook(download(HOSPITALS))["Locaties 2026"]
    lines = ["# The hospitals with an emergency department that is open day and night, in 2026. From RIVM: see SOURCE.md.",
             "# latitude, longitude, name. The place is the middle of the area with the same four digits in its postcode."]
    found = []
    for row in sheet.iter_rows(values_only=True):
        if row[10] == 1:
            name = NAMES.get(row[3], row[3]).replace(", locatie", "").replace(" locatie", "")
            latitude, longitude = places[row[6][:4]]
            found.append(f"{latitude:.4f}, {longitude:.4f}, {name}")
    write("netherlands/rivm", "hospitals.csv", lines + sorted(found, key=lambda line: line.split(", ")[2]))


def inside(x, y, rings):
    odd = False
    for ring in rings:
        for (x1, y1), (x2, y2) in zip(ring, ring[1:]):
            if (y1 > y) != (y2 > y) and x < (x2 - x1) * (y - y1) / (y2 - y1) + x1:
                odd = not odd
    return odd


def residents():
    """The people of every province, from the squares of CBS. A square on the border goes to the province with its middle."""
    shapes = []
    for feature in json.loads(download(PROVINCES).read_text(encoding="utf-8"))["features"]:
        geometry = feature["geometry"]
        parts = geometry["coordinates"] if geometry["type"] == "MultiPolygon" else [geometry["coordinates"]]
        shapes.append((feature["properties"]["statnaam"], [ring for part in parts for ring in part]))
    result = dict.fromkeys((name for name, _ in shapes), 0)
    y = 618_250
    for line in (DATA / "netherlands/cbs/people.txt").read_text().splitlines():
        if line.startswith("#"):
            continue
        x = 10_250
        for part in line.split():
            if part.startswith("n"):
                x += 500 * int(part[1:])
                continue
            if int(part) > 0:
                name = next((name for name, rings in shapes if inside(x, y, rings)), None)
                if name:
                    result[name] += int(part)
            x += 500
        y -= 500
    return result


def admissions():
    people = residents()
    lines = ["# Patients with COVID-19 who had been in a hospital up to that day, for every province. From RIVM and CoronaWatchNL: see",
             "# SOURCE.md. province, residents, date, patients since the start"]
    for row in csv.DictReader(open(download(ADMISSIONS), encoding="utf-8")):
        if (row["Type"] == "Ziekenhuisopname" and row["Provincienaam"] and row["AantalCumulatief"]
                and "2020-03-13" <= row["Datum"] <= "2020-04-30"):
            name = {"Fryslân": "Friesland"}.get(row["Provincienaam"], row["Provincienaam"])
            count = people.get(name, people.get("Fryslân"))
            lines.append(f"{name}, {count}, {row['Datum']}, {int(float(row['AantalCumulatief']))}")
    write("netherlands/coronawatchnl", "admissions.csv", lines)


def cholera():
    warnings.filterwarnings("ignore")
    to_degrees = Transformer.from_crs(27700, 4326, always_xy=True)

    def read(address, name):
        table = rdata.conversion.convert(rdata.parser.parse_file(download(address)))[name]
        for row in table.itertuples():
            longitude, latitude = to_degrees.transform(*numpy.asarray(row.geometry, float))
            yield f"{latitude:.6f}, {longitude:.6f}", row

    write("united-kingdom/john-snow", "deaths.csv",
          ["# The addresses where people died of cholera in Soho, London, in 1854, from the map of John Snow: see SOURCE.md.",
           "# latitude, longitude, deaths"] + [f"{place}, {row.Count}" for place, row in read(DEATHS, "CholeraDeaths")])
    write("united-kingdom/john-snow", "pumps.csv",
          ["# Eight water pumps on the map of John Snow: see SOURCE.md. latitude, longitude, name"]
          + [f"{place}, {name}" for (place, _), name in zip(read(PUMPS, "CholeraPumps"), PUMP_NAMES)])


if __name__ == "__main__":
    hospitals()
    admissions()
    cholera()
