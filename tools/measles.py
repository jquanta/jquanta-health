"""Makes the data for the exercise about the measles vaccine, in exercises/src/main/resources/data/united-kingdom:

- ukhsa/measles_england_wales.csv: the measles that doctors reported in England and Wales, and the deaths, from 1940 to 2025
- ukhsa/measles_tests_england.csv: how many of the reports in England a laboratory confirmed, from 2012 to 2025
- ons/births_england_wales.csv: the babies that were born in England and Wales, from 1940 to 1967

    python3 tools/measles.py

You need Python 3.9 or newer, and nothing else.
"""
import html.parser
import io
import pathlib
import re
import urllib.request
import zipfile

DATA = pathlib.Path(__file__).parent.parent / "exercises/src/main/resources/data/united-kingdom"
MEASLES = ("https://www.gov.uk/government/publications/measles-historic-confirmed-cases-notifications-and-deaths/"
           "measles-historic-confirmed-cases-notifications-and-deaths")
BIRTHS = ("https://www.ons.gov.uk/file?uri=/peoplepopulationandcommunity/birthsdeathsandmarriages/livebirths/datasets/"
          "birthsummarytables/2022/birthssummary2022refreshedpopulations.xlsx")
# 2026 wasn't finished when we made the files
LAST_YEAR = 2025


def download(address):
    request = urllib.request.Request(address, headers={"User-Agent": "education-exercise-builder/1.0"})
    with urllib.request.urlopen(request) as answer:
        return answer.read()


class Tables(html.parser.HTMLParser):
    """All tables of a web page, as lists of rows."""

    def __init__(self, page):
        super().__init__()
        self.tables, self.cell = [], None
        self.feed(page)

    def handle_starttag(self, tag, attributes):
        if tag == "table":
            self.tables.append([])
        elif tag == "tr" and self.tables:
            self.tables[-1].append([])
        elif tag in ("td", "th"):
            self.cell = ""

    def handle_data(self, data):
        if self.cell is not None:
            self.cell += data

    def handle_endtag(self, tag):
        if tag in ("td", "th") and self.cell is not None:
            self.tables[-1][-1].append(self.cell.strip())
            self.cell = None


def number(text):
    """Such as 3728 for "3,728 [note 3]"."""
    return int(re.sub(r"\[.*?]", "", text).replace(",", ""))


def years(table):
    """The rows that begin with a year. Some years have a note behind them."""
    rows = [(re.sub(r"\[.*?]", "", row[0]).strip(), row[1:]) for row in table if row]
    return {int(year): cells for year, cells in rows if re.fullmatch(r"\d{4}", year) and int(year) <= LAST_YEAR}


def totals(table):
    """The last line of a table with a column for every year."""
    return {number(title): number(cell) for title, cell in zip(table[0][1:-1], table[-1][1:])}


def write(name, title, columns, rows):
    file = DATA / name
    file.parent.mkdir(parents=True, exist_ok=True)
    lines = [f"# {title}: see SOURCE.md.", f"# On every line: {columns}."]
    lines += [", ".join(map(str, row)) for row in rows]
    file.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(name, len(rows), "years,", file.stat().st_size, "bytes")


def measles():
    tables = Tables(download(MEASLES).decode("utf-8")).tables
    long = next(table for table in tables if 1940 in years(table))
    rows = [(year, number(cells[0]), number(cells[1])) for year, cells in sorted(years(long).items())]
    assert [row[0] for row in rows] == list(range(1940, LAST_YEAR + 1)), "A year is missing"
    write("ukhsa/measles_england_wales.csv", "Measles in England and Wales, by the UK Health Security Agency",
          "the year, the people with measles that doctors reported, and the people who died of it", rows)

    # Two tables with the regions of England: first the cases that a laboratory confirmed, and then the reports
    confirmed, reported = [totals(table) for table in tables if table[0][0] == "Region"]
    assert all(confirmed[year] <= reported[year] for year in reported), "The two tables are the other way around"
    write("ukhsa/measles_tests_england.csv", "Measles in England only, by the UK Health Security Agency",
          "the year, the people with measles that doctors reported, and those of whom a test confirmed it",
          [(year, reported[year], confirmed[year]) for year in sorted(reported)])


def births():
    """Reads the first table of the file. An xlsx file is a zip file with texts in it."""
    with zipfile.ZipFile(io.BytesIO(download(BIRTHS))) as file:
        texts = [re.sub("<[^>]*>", "", text) for text in
                 re.findall(r"<si>(.*?)</si>", file.read("xl/sharedStrings.xml").decode("utf-8"), re.S)]
        sheet = file.read("xl/worksheets/sheet4.xml").decode("utf-8")
    found = {}
    for row in re.findall(r"<row .*?</row>", sheet, re.S):
        cells = []
        for attributes, content in re.findall(r"<c ([^>]*?)(?:/>|>(.*?)</c>)", row, re.S):
            value = re.search(r"<v>(.*?)</v>", content)
            cells.append("" if not value else texts[int(value[1])] if 't="s"' in attributes else value[1])
        if cells and re.fullmatch(r"\d{4}", cells[0]):
            found[int(cells[0])] = int(cells[1])
    write("ons/births_england_wales.csv", "Babies born alive in England and Wales, by the Office for National Statistics",
          "the year, and the babies", [(year, found[year]) for year in range(1940, 1968)])


if __name__ == "__main__":
    measles()
    births()
