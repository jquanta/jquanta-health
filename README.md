# JQuanta Health

**Find out how illness spreads, and how help gets to people, in Java, with real data.** Follow an epidemic across a map, look for a guilty water pump, and find out how long a medicine stays in your body. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Which pump made these people ill?](exercises/docs/level-1/1_which_pump/which_pump.md) | 1 | London, 1854. Hundreds of people die in ten days. One doctor draws a map. |
| [Why don't you take three pills at once?](exercises/docs/level-1/2_three_pills_at_once/three_pills_at_once.md) | 1 | It's the same amount of medicine. So what's the difference? |
| [How does measles go through a school?](exercises/docs/level-2/1_measles_at_school/measles_at_school.md) | 2 | Can the vaccination of others protect you? |
| [What does flattening the curve change?](exercises/docs/level-2/2_flatten_the_curve/flatten_the_curve.md) | 2 | Why does a week matter in an epidemic? |
| [Where do you put five ambulance stations?](exercises/docs/level-2/3_ambulance_stations/ambulance_stations.md) | 2 | Zeeland is full of water, and an ambulance can't swim. Which five places save the most people, and is that fair? |
| [How far is the nearest intensive care?](exercises/docs/level-2/4_the_nearest_icu/the_nearest_icu.md) | 2 | What if it's full? Where do the next patients go? |
| [Did the vaccine stop the measles?](exercises/docs/level-2/5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.md) | 2 | Two charts of the same illness tell two stories. Which one do you believe? |
| [How does an epidemic travel across a country?](exercises/docs/level-3/1_an_epidemic_on_the_map/an_epidemic_on_the_map.md) | 3 | Can you stop it by closing the roads? |
| [How do bacteria beat an antibiotic?](exercises/docs/level-3/2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.md) | 3 | Why do doctors give two drugs at once? |

- **Start:** open `exercises/src/main/java/jquanta/health/exercises/level1/WhichPump.java` and run it. You need Java 25 or newer.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Library:** the folder `lib` knows the three groups of an epidemic, the squares where people live, the way over land and over bridges, and two medicines. [JQuanta Common](https://github.com/jquanta/jquanta-common) draws the maps and the charts.
- **Pages:** the [homepage](https://jquanta.dev/health/) is `index.html`. There is also a page [for teachers](docs/for_teachers.md).
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again.

## Real data

All data are in `exercises/src/main/resources/data`, in a folder for each area, with a folder for each source in it. There, `SOURCE.md` tells where the data come from and what we changed, and `LICENSE.md` what you may do with them.

| Data | Area | Made by | License |
|---|---|---|---|
| [The cholera of 1854](exercises/src/main/resources/data/united-kingdom/john-snow/SOURCE.md) | Soho, London | John Snow, Robin Wilson and mdsr | CC0 |
| [The measles since 1940](exercises/src/main/resources/data/united-kingdom/ukhsa/SOURCE.md) | England and Wales | UK Health Security Agency | Open Government Licence 3.0 |
| [The babies that were born](exercises/src/main/resources/data/united-kingdom/ons/SOURCE.md) | England and Wales | Office for National Statistics | Open Government Licence 3.0 |
| [The people in squares of 500 meters](exercises/src/main/resources/data/netherlands/cbs/SOURCE.md) | The Netherlands | Statistics Netherlands (CBS) | CC BY 4.0 |
| [The hospitals](exercises/src/main/resources/data/netherlands/rivm/SOURCE.md) | The Netherlands | RIVM, and GeoNames for the places | Open data, and CC BY 4.0 |
| [The patients of the first wave of COVID-19](exercises/src/main/resources/data/netherlands/coronawatchnl/SOURCE.md) | The Netherlands | RIVM and CoronaWatchNL | CC0 |
| [Villages, bridges and dams](exercises/src/main/resources/data/netherlands/openstreetmap/SOURCE.md) | The Netherlands | OpenStreetMap | ODbL 1.0 |

The programs that made these files are in `tools`. Other numbers, such as how contagious an illness is, are in the exercises, with their source on the page.

**Nothing here is advice about your own health.** These are calculations to learn from. Are you ill, or do you have a question about a medicine? Ask a doctor or a pharmacist.

## For parents and teachers

There is a solution for every exercise. To make cheating a bit less easy, they are not in this download, but on a separate branch: [`solutions`](https://github.com/jquanta/jquanta-health/tree/solutions/exercises/src/main/java/jquanta/health/exercises).

## Free to use

You may use, change and share the code and the texts under the [BSD 3-Clause license](LICENSE). The data have their own licenses, see the table above.
