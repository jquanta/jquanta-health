# What changed

Every version of JQuanta Health, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version, with epidemics, hospitals and medicines, in nine exercises. Five of them are new, and four come from JQuanta Biology and JQuanta Geography.

### The exercises

- [Which pump made these people ill?](https://jquanta.dev/health/exercises/docs/level-1/1_which_pump/which_pump.html): find the source of the cholera of 1854 with the map of John Snow, and find out if his measure helped.
- [Why don't you take three pills at once?](https://jquanta.dev/health/exercises/docs/level-1/2_three_pills_at_once/three_pills_at_once.html): compare two real medicines, and see what happens if you forget one.
- [How far is the nearest intensive care?](https://jquanta.dev/health/exercises/docs/level-2/4_the_nearest_icu/the_nearest_icu.html): divide the Netherlands over its hospitals, close one, and fill a whole region.
- [Did the vaccine stop the measles?](https://jquanta.dev/health/exercises/docs/level-2/5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.html): find the answer in 86 years of numbers from England and Wales, and find the years that can't be true.
- [How does an epidemic travel across a country?](https://jquanta.dev/health/exercises/docs/level-3/1_an_epidemic_on_the_map/an_epidemic_on_the_map.html): let a virus travel over a map with a slider, close the roads, and compare it with the spring of 2020.
- From JQuanta Biology: [How does measles go through a school?](https://jquanta.dev/health/exercises/docs/level-2/1_measles_at_school/measles_at_school.html), [What does flattening the curve change?](https://jquanta.dev/health/exercises/docs/level-2/2_flatten_the_curve/flatten_the_curve.html) and [How do bacteria beat an antibiotic?](https://jquanta.dev/health/exercises/docs/level-3/2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.html)
- From JQuanta Geography: [Where do you put five ambulance stations?](https://jquanta.dev/health/exercises/docs/level-2/3_ambulance_stations/ambulance_stations.html)
- All nine exercises are easier to read. Each one begins with a guess, says how sure the answer is, and has an answer for every extra challenge.

### The website

- [The homepage](https://jquanta.dev/health/) shows all exercises.
- [For teachers](https://jquanta.dev/health/docs/for_teachers.html) shows which topics the exercises cover, what they build on, and helps you choose an exercise, do it for real, and discuss it.
- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.

### The library

- `SirState` has the three groups of an epidemic, and knows the next day. `District` is a square of 10 kilometers with its people.
- `CholeraAddress` and `OutbreakDay` have the numbers of John Snow, `Admissions` the patients of 2020, and `MeaslesYear` the measles of one year.
- `Region` knows how far it is if you can't go through the water, for the squares of `PopulationCell`, and which squares you can reach within a distance. `ServicePoint` is a place where people get help, such as a hospital.
- `Medicine` knows how much of it is left in your body.

### Uses

- Java 25, DJUnits 6.1.0, and JQuanta Common 0.7.0 for the charts, maps and chances.
