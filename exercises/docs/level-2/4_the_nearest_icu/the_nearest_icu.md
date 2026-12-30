# How far is the nearest intensive care?

**Somebody has a bad accident, and needs intensive care. The nearest hospital is 25 minutes away. What if it's full?**

![Hospital A is close to your home, but on the other side of the water, without a bridge. Hospital B is farther away on your own side](two_hospitals.svg)

In intensive care, machines and people watch every breath of a patient, day and night. Not every hospital can do that. So the question is: how far is it from where *you* live? You find that out, and then you close a hospital and see who has to drive longer.

- **Level:** 2, from about 15 years old
- **Health:** how far people are from help, what a hospital does for its area, and what happens if it's full
- **Java:** a `Map`, streams or loops, and sorting by distance
- **You get:** [76 hospitals](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/netherlands/rivm/hospitals.csv), all people of the Netherlands in squares of 500 meters, and the ways over the water

It helps if you did [Where do you put five ambulance stations?](../3_ambulance_stations/ambulance_stations.md) first. There, *you* chose the places. Here, they are already there.

## The science: every hospital has an area

If everybody goes to the nearest hospital, you can color the map: each hospital gets its own area. Scientists call that a **catchment area**, like the land that a river gets its water from.

There is no free list of all places with intensive care. So we use the 76 hospitals with an emergency department that is open day and night. All of them say that they can reach a doctor for intensive care at any time.

An ambulance doesn't fly. It drives over land, and over the water only where there is a bridge, a dam or a tunnel. `COUNTRY.overLand(from, square)` knows that way. Like in the exercise with the stations, we calculate with 60 kilometers per hour.

**Guess first:** how many of all people in the Netherlands live within 15 minutes of such a hospital: **half of them**, **three quarters** or **9 of 10**?

## Step 1: your own home

Open `exercises/src/main/java/jquanta/health/exercises/level2/NearestIcu.java`.

1. Finish the methods `time` and `nearest`.
2. What is the nearest hospital to `HOME`? That's the Dam square in Amsterdam. Then fill in your own place. Do you live in another country? Take a place where you would like to go.
3. Try Cadzand too, on the coast in the far southwest: `new GeoPlace(51.368, 3.408)`.

<details>
<summary>Hint</summary>

A `Length` divided by a `Speed` is a `Duration`, and Java knows it. `COUNTRY.cellAt(HOME)` gives you the square with your home.

</details>

<details>
<summary>The answer</summary>

From the Dam, it's OLVG Oost, **2.5 minutes** away. From Cadzand, it's Terneuzen, **32.5 minutes** away.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level2/NearestIcuTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the whole country

1. Finish the method `plan`: a `Map` with the nearest hospital for every square in `SQUARES`. It takes about ten seconds, because your computer looks for the shortest way to more than 100,000 squares, 76 times.
2. Show it with `timeMap("How far?", plan).show()`. Where is it far?
3. Finish `partWithin` and `farthest`. Which part of the people lives within 15 minutes? Within 30? Who has the longest drive?

<details>
<summary>What the map should look like</summary>

![A map of the Netherlands. Around every hospital is a yellow spot. It's green in between, and blue in the Noordoostpolder and in the far southwest](icu_map.png)

</details>

<details>
<summary>The answer</summary>

**91.1%** of the people live within 15 minutes, so about **9 of 10**. And **99.7%** live within 30.

The longest drive is from **Urk**, about 40 minutes to Zwolle. Urk was an island until 1939.

And 23,885 people aren't in this answer at all. They live on an island without a bridge, such as Texel or Terschelling. For them, a helicopter comes.

</details>

## Step 3: who belongs to which hospital?

1. Finish the method `peopleOf`: how many people live in the area of every hospital?
2. Which area has the most people? Which one has the fewest? What do you think: is it in a city, or in the countryside?
3. Show the areas with `areaMap(plan).show()`.

<details>
<summary>Hint</summary>

`people.merge(hospital, home.people(), Integer::sum)` adds people to a hospital in your map, also if it isn't there yet.

</details>

<details>
<summary>What the map should look like</summary>

![A map of the Netherlands in 76 areas, each with its own color. They are small in the cities in the west, and large in the north and the east](area_map.png)

</details>

<details>
<summary>The answer</summary>

The most is **HMC Westeinde** in The Hague, with 454,020 people. The fewest is the **Anna Ziekenhuis** in Geldrop, with 94,155. Eindhoven, with two other hospitals, is right next to it.

So the largest numbers of people, and the smallest, are both in or near a city. A large area on the map doesn't have to be a busy one.

</details>

## Step 4: closed

One hospital has no bed left. Or it closes forever, because there aren't enough nurses. Where do its people go?

1. Finish the method `instead`. For everybody who went to the full hospital, find the nearest one of all others: `without(full)`.
2. Finish the method `extraTime`: add up how much longer everybody drives. Divide it by the number of people, to get the average.
3. Try Goes, Terneuzen, Den Helder, Emmen and Delft. `hospital("Goes")` finds the one with that word in its name. Where does it hurt the most?
4. For which hospital is the *sum* of all extra minutes the largest?

<details>
<summary>The answer</summary>

| Full | People | Longer, on average |
|---|---|---|
| Den Helder | 97,265 | **21.7 min** |
| Terneuzen | 102,365 | 20.5 min |
| Emmen | 167,165 | 19.1 min |
| Goes | 240,835 | 12.3 min |
| Delft | 307,985 | 3.4 min |

In Den Helder and Terneuzen, there is water on almost every side. In Delft, there is another hospital around the corner.

The sum is the largest for **Breda**: 421,620 people, who drive 11.5 minutes longer.

So which hospital do we need the most? That depends on your question. Den Helder has fewer people than nearly all others. If you only look at numbers of patients, you would close it first. But nobody would lose as much time.

</details>

## Step 5: a full region

In March 2020, the first wave of COVID-19 hit the province of Noord-Brabant. The hospitals there filled up in days. So ambulances and helicopters brought patients to the other side of the country.

Before COVID-19, there were 1,150 beds in intensive care. If we spread them evenly over our 76 hospitals, each has 15. Suppose that all beds are free, and that all patients come from Tilburg.

1. Finish the method `bedFor`. The first 15 patients stay in Tilburg. Number 16 goes to the next hospital, and so on.
2. Where do patients 1, 16, 100, 300, 600 and 1,000 go? How far is it?

<details>
<summary>Hint</summary>

Sort the hospitals by their distance from the town. Then the patient's number, divided by the number of beds, is the place in that list. Be careful with patient 15 and 16.

</details>

<details>
<summary>The answer</summary>

| Patient | Hospital | Distance |
|---|---|---|
| 1 | Tilburg | 0 km |
| 16 | 's-Hertogenbosch | 21 km |
| 100 | Gorinchem | 35 km |
| 300 | Nijmegen | 61 km |
| 600 | Leiden | 83 km |
| 1,000 | Den Helder | 163 km |

And patient 1140 goes to Scheemda, close to Germany, 225 kilometers from home. The next one has nowhere to go.

</details>

In real life, it was worse: most beds were *not* free, because there are always other patients. So the country started one center that knew where every free bed was, and that sent patients there by ambulance and by helicopter. Some went to Germany.

## What it means for people

Every country has to choose: many small hospitals that are close by, or a few large ones that are farther away. A large hospital sees more patients with the same rare illness, so its doctors get better at it. But the way there is longer.

In the Netherlands, there is a rule for the way there. If people need a hospital to get to an emergency department **within 45 minutes**, it can't just close that department. RIVM, the Dutch institute for public health, calculates that every year, much like you did.

## How sure is this?

- **Exact:** which hospital is the nearest, over our way over land.
- **From real sources:** the hospitals, the people, and the 1,150 beds.
- **Our choice:** 60 kilometers per hour everywhere, and the same number of beds in every hospital. A large hospital has many more than a small one.
- **Checked:** RIVM calculated the same with all real roads. By car, 99.4% of the people are at such a hospital within 30 minutes, and 100,835 people are not. With our straight ways and one speed, we found 99.7%, without the islands. That's close!

**Left out:**

- The time before the drive. We only count the way to the hospital. For the rule of 45 minutes, RIVM also counts the time until the ambulance is with you and leaves again. It finds that about 56,000 people, 0.3%, can't be there in time.
- Hospitals in Belgium and Germany, and traffic jams.
- The choice of the ambulance team. With a very bad injury, they drive past the nearest hospital, to one that is specialized in it.
- The exact address. A hospital is in the middle of its postcode area here, and that can be a kilometer off.

So for one home, the answer can be some minutes wrong. For the whole country, it's close.

## Extra challenges

**A new hospital.** Where would you build number 77, so that the most people come within 15 minutes?

<details>
<summary>The answer</summary>

In Flevoland, about 4 kilometers northwest of the village of Biddinghuizen, at 52.481 north and 5.648 east. Then **127,620** people more live within 15 minutes, and the 91.1% becomes 91.9%.

Funny: nobody lives in that square. It lies between Lelystad, Dronten and Biddinghuizen, close enough to all three. If you build it in one of those towns, you reach fewer people: 89,520 more from Lelystad, for example.

Is your program slow? A way over land is never shorter than a straight line. So first count the people in a circle around every square, which is quick. Then look for the way over land only for the best circles. `COUNTRY.within(place, distance)` does that quickly: it gives all squares that you can reach, and stops looking when it is too far.

</details>

**At night.** The roads are empty, and the ambulance drives 80 kilometers per hour. How many people are within 15 minutes now?

<details>
<summary>The answer</summary>

**97.3%** instead of 91.1%. You don't have to calculate every way again: 15 minutes at 80 kilometers per hour is as far as 20 minutes at 60.

</details>

**From another town.** Let all patients of step 5 come from Groningen. Where does number 600 go?

<details>
<summary>The answer</summary>

To the Zaans Medisch Centrum in Zaandam, **167 kilometers** away. From Tilburg, it was only 83. Tilburg has many hospitals around it, and Groningen is in a corner of the country.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The hospitals:** RIVM, [the places with an emergency department in 2026](https://www.vzinfo.nl/acute-zorg/regionaal/seh), in Dutch.
- **The 45 minutes, the 30 minutes, and the people who live farther away:** RIVM, [the yearly calculation](https://www.vzinfo.nl/acute-zorg/regionaal/seh), in Dutch.
- **The people:** [Statistics Netherlands](https://www.cbs.nl/nl-nl/dossier/nederland-regionaal/geografische-data/kaart-van-500-meter-bij-500-meter-met-statistieken) (CBS).
- **The beds:** [The Dutch COVID-19 approach: regional differences in a small country](https://pmc.ncbi.nlm.nih.gov/articles/PMC7450952/) (2020). **The patients who went to other hospitals:** [a study of these transfers](https://pmc.ncbi.nlm.nih.gov/articles/PMC8897726) (2022), and [NL Times](https://nltimes.nl/2020/04/08/first-drop-covid-19-patients-treated-icu-since-pandemic-began), about Germany.
- **Which hospitals have intensive care:** in 2021, there were 81 of them, in [this study](https://pmc.ncbi.nlm.nih.gov/articles/PMC8381710/).

**Next:** [Did the vaccine stop the measles?](../5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.md), with 86 years of numbers.
