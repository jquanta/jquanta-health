# Where do you put five ambulance stations?

**Zeeland is a province full of islands. You may build five ambulance stations there. Where do they save the most people?**

![A map of the two shores of the Westerschelde. A dashed red line of 6 kilometers goes from Vlissingen over the water to Breskens. A blue line makes a long way around over land, through a tunnel](two_shores.svg)

In Breskens, somebody's heart stops. There is an ambulance in Vlissingen, only 6 kilometers away. You can see the town from the beach, on the other side of the water.

But there is no bridge. The ambulance has to go around, through a tunnel in the east. On the map, a station can be close, and still be much too far away. And you have only five of them, for a whole province. In this exercise, you choose the places, and then you let the computer try to beat you.

- **Level:** 2, from about 15 years old
- **Health:** where people live, how far they are from help, and why water is in the way
- **Java:** a method that takes a method, searching for the best one, and averages with weights
- **You get:** a map of Zeeland in squares, with [the people in every square](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/netherlands/cbs/squares_zeeland.csv), [132 villages and towns](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/netherlands/openstreetmap/villages_zeeland.csv), and the way over land

It helps if you did [The long way around Africa](https://jquanta.dev/geography/exercises/docs/level-1/1_around_africa/around_africa.html) in JQuanta Geography first. There, a ship has to go around the land. Here, an ambulance has to go around the water.

## The science: twelve minutes

In the Netherlands, an ambulance should be with somebody in great danger within 15 minutes. The phone call and getting into the ambulance take about 3 minutes of that. So **12 minutes** are left for the drive. The stations have to be in such places that an ambulance can reach 97% of the people in that time.

How do you know where the people are? Statistics Netherlands, CBS for short, divides the whole country into squares of 500 by 500 meters, and counts the people in each one. In Zeeland, people live in 2,820 of these squares.

Our ambulance drives **60 kilometers per hour**, on average, with its siren on. That's easy to calculate with: one kilometer a minute.

**Guess first:** you build one station in every part of Zeeland. How many of the 387,220 people can an ambulance reach in time: **about half**, **about 4 of 5** or **nearly all**?

## Step 1: choose five places

Open `exercises/src/main/java/jquanta/health/exercises/level2/AmbulanceStations.java` and run it. You see where the people of Zeeland live, and one station, in Middelburg.

Look at the map, and choose five villages or towns. Put their names in `BY_HAND`:

```java
static final List<ServicePoint> BY_HAND =
        villages("Middelburg", "Goes");
```

Where do most people live? And who would be alone, if you only look at the big towns?

<details>
<summary>What the map should look like</summary>

![A map of Zeeland with a yellow, green or purple square everywhere people live. The towns Middelburg, Vlissingen, Goes, Terneuzen and Zierikzee stand out. In between, there are many villages and a lot of empty land](people_map.png)

</details>

<details>
<summary>Our choice</summary>

Middelburg, Goes, Terneuzen, Zierikzee and Oostburg. That's a town in every part of Zeeland. All answers in steps 2, 3 and 4 are for these five. Yours can be better!

</details>

## Step 2: as the crow flies

Who is in time? For now, the ambulance goes in a straight line, like a bird.

1. Finish the method `distance`: from the place of the station to the center of the square.
2. Finish the method `driveTime`: a distance divided by a speed is a time.
3. Finish the method `nearest`: go through all stations, and keep the closest one.
4. Finish the method `timeTo`: the drive from the nearest station.
5. Finish the method `peopleInTime`: add up the people of all squares with a drive of at most `IN_TIME`. Which part of all people is that?

<details>
<summary>Hint: the distance and the time</summary>

```java
return station.place().distanceTo(home.center());
```

```java
return distance.divide(SPEED);
```

</details>

<details>
<summary>Hint: the nearest station</summary>

```java
ServicePoint best = stations.getFirst();
for (ServicePoint station : stations) {
    if (distance(station, home).si < distance(best, home).si) {
        best = station;
    }
}
return best;
```

</details>

<details>
<summary>The answer</summary>

**80.6%** of the people, with our five stations. `ZEELAND.people()` gives you all people, to divide by.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level2/AmbulanceStationsTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 3: an ambulance can't swim

Now the water. `ZEELAND.overLand(place, home)` looks for the shortest way from square to square. It can only cross the water in four places: the Westerscheldetunnel, the Zeelandbrug, the Oosterscheldekering, and two dams in the northeast.

1. How far is it from Vlissingen to Breskens, as the crow flies and over land?
2. Change the method `distance`, so that it uses the way over land. All your other methods still work.
3. How many people are in time now?
4. Finish the method `timeMap`, and look at your map. Where do people wait the longest?

<details>
<summary>Hint: the distance to Breskens</summary>

```java
ServicePoint vlissingen = villages("Vlissingen").getFirst();
ServicePoint breskens = villages("Breskens").getFirst();
PopulationCell home = ZEELAND.cellAt(breskens.place());
```

Now you have a station and a square, so you can use your method `distance`.

</details>

<details>
<summary>Hint: the map</summary>

`ZEELAND.grid` asks your method for a number for every square:

```java
GeoGrid minutes = ZEELAND.grid(cell ->
        timeTo(stations, cell).getInUnit(Duration.Unit.min));
map.addGrid("Drive of the ambulance", minutes,
        ColorScale.of(0, 36, "min"));
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of Zeeland with the drive in colors. It is yellow around the five stations, and green in most other places. Tholen, in the east, is dark purple](time_map.png)

</details>

<details>
<summary>The answer</summary>

1. **5.7 kilometers** in a straight line, and **43.7 kilometers** over land. That's 44 minutes instead of 6.
2. ```java
   return ZEELAND.overLand(station.place(), home);
   ```
3. **79.6%**, so **about 4 of 5**. That's only a bit less than in step 2, because our five stations are spread over all parts of Zeeland. With one station in Vlissingen, the water takes away many more people: from 117,775 to 106,770.
4. On the island of Tholen, in the east. The longest drive is 33 minutes. Zierikzee and Goes look close, but the water is in between.

</details>

## Step 4: who comes from where?

Every square has one station that is the closest. So every station has its own zone.

1. Finish the method `zoneMap`. For every station, collect the squares where it is the nearest one. `Region.outline(zone)` makes an area of them.
2. Finish the method `peopleOf`. Which station has the most people in its zone, and which one the fewest?

<details>
<summary>Hint</summary>

```java
for (int i = 0; i < stations.size(); i++) {
    ServicePoint station = stations.get(i);
    List<PopulationCell> zone = ZEELAND.cells().stream()
            .filter(cell -> nearest(stations, cell)
                    .equals(station)).toList();
    map.addArea("From " + station.name(),
            Region.outline(zone), COLORS.get(i % COLORS.size()));
}
```

</details>

<details>
<summary>What the map should look like</summary>

![A map of Zeeland in five colors, one for each station. The zone of Zierikzee has a part on the other side of the Zeelandbrug, and all of Tholen. The zone of Terneuzen comes out of the tunnel on the other shore](zone_map.png)

</details>

<details>
<summary>The answer</summary>

| Station | People in its zone |
|---|---|
| Middelburg | 124,180 |
| Goes | 96,500 |
| Terneuzen | 82,070 |
| Zierikzee | 61,960 |
| Oostburg | 22,510 |

Look at the bridge and the tunnel: some zones go on at the other side.

</details>

A map like this is called a **Voronoi diagram**. In 1854, the doctor John Snow made something like it in London, for water pumps. Most people who died of cholera lived closer to one pump than to all others. That was one of his clues that the illness came from its water. You can find it yourself in [Which pump made these people ill?](../../level-1/1_which_pump/which_pump.md)

## Step 5: let the computer choose

There are 132 villages and towns. That gives more than 300 million ways to choose five of them. Trying them all takes too long. So we do something simple: first the best place for one station, then the best second one next to it, and so on. This is a **greedy algorithm**: it takes the best piece now, and never thinks ahead.

What is "the best"? That's up to you. So `bestNext` and `greedy` take a `score`: a method that gives a number to a list of stations. The higher, the better. For now, that is `AmbulanceStations::peopleInTime`.

1. Finish the method `bestNext`. Try every village: add it to a copy of the list, and ask for the score with `score.applyAsDouble(plan)`.
2. Finish the method `greedy`.
3. Which places does it choose? Does it beat you?
4. Look at the map of the greedy plan. Who pays the price?

<details>
<summary>Hint: the best next one</summary>

```java
ServicePoint best = null;
double highest = Double.NEGATIVE_INFINITY;
for (ServicePoint village : VILLAGES) {
    List<ServicePoint> plan = new ArrayList<>(stations);
    plan.add(village);
    double points = score.applyAsDouble(plan);
    if (points > highest) {
        highest = points;
        best = village;
    }
}
return best;
```

</details>

<details>
<summary>Hint: greedy</summary>

Start with an empty `ArrayList`. Repeat `count` times: `stations.add(bestNext(stations, score))`.

</details>

<details>
<summary>What the map should look like</summary>

![The map of the greedy plan. Tholen is green now. But the west of Zeeuws-Vlaanderen, around Oostburg, is dark purple](greedy_map.png)

</details>

<details>
<summary>The answer</summary>

| | Station | People in time |
|---|---|---|
| 1 | Arnemuiden | 33.7% |
| 2 | Schore | 53.6% |
| 3 | Zaamslag | 72.0% |
| 4 | Sint Philipsland | 80.1% |
| 5 | Kerkwerve | 86.7% |

It beats our 79.6%. Funny: it doesn't choose any large town. From Arnemuiden, you reach both Middelburg and Vlissingen in time.

But the people around Oostburg pay the price. They now wait up to 39 minutes. There are only about 22,000 of them, so another place gave more points.

</details>

Is this the best plan? No. Try `improve(BY_HAND, AmbulanceStations::peopleInTime)`. It takes away one station at a time, and puts it back in the best place. It gets to **87.2%**. Is that the very best one? We don't know. But a greedy plan is never really bad: mathematicians proved that it always gets at least 63% of the best score.

## Step 6: what is fair?

The computer does what you ask. But did you ask the right question?

1. Finish the method `averageTime`. A square with 1,000 people counts 1,000 times.
2. Finish the method `longestTime`.
3. Ask for two other plans, and compare them:

```java
improve(BY_HAND, stations -> -averageTime(stations).si)
improve(BY_HAND, stations -> -longestTime(stations).si)
```

Why is there a minus sign? And which plan would you choose?

<details>
<summary>Hint: the average</summary>

```java
double sum = 0;
for (PopulationCell home : HOMES) {
    sum += timeTo(stations, home).si * home.people();
}
return new Duration(sum / ZEELAND.people(), Duration.Unit.s);
```

</details>

<details>
<summary>The answer</summary>

A high score is good, but a long time is bad. The minus sign turns it around.

| Plan | In time | Average drive | Longest drive |
|---|---|---|---|
| By hand | 79.6% | 7.8 min | 33 min |
| The most people in time | 87.2% | 8.3 min | 39 min |
| The shortest average | 78.9% | 7.3 min | 28 min |
| Nobody too far away | 61.0% | 10.9 min | 25 min |

Every plan wins at its own game, and loses at the others. If nobody may be too far away, nearly 4 out of 10 people are too late. If most people have to be in time, a few wait very long. The computer can't tell you which one is fair. People have to choose that.

</details>

## What it means for people

This isn't only about ambulances. A fire station, a school, a pharmacy: somebody has to choose where it comes, and somebody else lives far away from it.

A rule such as "97% in time" sounds good. But it also says: 3 out of 100 people may be too late. In a country, these are often the same people, in the places where few people live. That's why it is good to look at the map as well, and not only at the number.

And if you live far away from a station? Then your neighbors are important. If somebody's heart stops, help has to start within 6 minutes. In most places, no ambulance can do that. So in the Netherlands, people who learned how to help get a message on their phone if somebody nearby needs them.

## How sure is this?

- **Exact:** which of your plans is better, for the people and the ways in this exercise.
- **From real sources:** the people in every square on 1 January 2023, the villages and towns, the rule of 12 minutes, and the 97%.
- **Our choice:** 60 kilometers per hour over our way over land. A real road has bends, so the ambulance itself drives faster than that. It matters a lot: with 50 kilometers per hour, our five stations get to 71.5% of the people, and with 70 to 83.9%.

**Left out:**

- The streets. From square to square, Breskens is 44 kilometers from Vlissingen. A route planner says about 62 kilometers.
- Ambulances that are busy. One station can have several ambulances, and in 2024 Zeeland had 37 of them. If they are all on their way, the next one has to come from farther away.
- The neighbors. Near the border, an ambulance can also come from Brabant or from Belgium.
- Lonely houses. If fewer than five people live in a square, CBS keeps the number secret, and here it counts as 0. These are the people who often live the farthest away.

So the percentages can be quite wrong. What you can learn from is the order of the plans.

## Extra challenges

**How many stations?** Go on with `greedy`, for 6, 7, 8 stations and more. How many do you need for more than 97% of the people? Then look up how many the real Zeeland has.

<details>
<summary>The answer</summary>

| Stations | People in time |
|---|---|
| 6 | 92.6% |
| 7 | 94.6% |
| 8 | 95.9% |
| 9 | 97.0% |
| 10 | 98.0% |
| 11 | 98.8% |
| 12 | 99.2% |

With 9, you are just below 97%, so you need **10**. In 2024, the real Zeeland had 10 stations too. That's partly luck, because the speed was our choice.

Every new station helps fewer people than the one before.

</details>

**Eight minutes.** If somebody's heart stops, every minute counts. Which part of the people do you reach in 8 minutes? And with ten stations?

<details>
<summary>The answer</summary>

62.9% with our five stations. With ten stations, chosen for 8 minutes, it's 90.5%.

</details>

**A new bridge.** Add a line to `bridges_zeeland.csv`: a bridge from Vlissingen to Breskens. How much does it help? Does the greedy plan change?

<details>
<summary>The answer</summary>

The greedy plan keeps the same five places, and still 86.7% of the people are in time. Only the longest drive gets shorter, from 39 to 35 minutes.

Such a bridge would help many people on their way to work. But for ambulances, a sixth station helps more: that gives 92.6%.

</details>

**Your own service.** Choose the best places for three swimming pools, or for two hospitals. What do you take as the score?

<details>
<summary>The answer</summary>

There is no single right answer: it depends on your score. We used `improve(greedy(...), ...)`.

- **Three swimming pools, with the shortest average:** Middelburg, Terneuzen and Kloetinge. The average drive is 11.1 minutes, and the longest is 49.
- **Two hospitals, with the shortest average:** Lewedorp and Terneuzen. The average is 15.7 minutes, and the longest is 53.
- **Two hospitals, and nobody too far away:** Hoek and Anna Jacobapolder. The average is 21.0 minutes, and the longest is 40.

Look at the two plans for the hospitals. If nobody may be too far away, the average drive gets a lot longer.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The people in the squares, and the outline of Zeeland:** [Statistics Netherlands (CBS)](https://www.cbs.nl/nl-nl/dossier/nederland-regionaal/geografische-data/kaart-van-500-meter-bij-500-meter-met-statistieken) and Kadaster, with the license CC BY 4.0.
- **The villages, the towns and the ways over the water:** © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), with the license ODbL 1.0.
- **The 15 minutes:** [RIVM](https://www.rivm.nl/acute-zorg/ambulancezorg), the Dutch institute for public health, in Dutch.
- **The 12 minutes and the 97%:** [RIVM, Referentiekader spreiding en beschikbaarheid ambulancezorg 2023](https://rivm.nl/sites/default/files/2023-07/Referentiekader-spreiding-beschikbaarheid-ambulancezorg-2023.pdf), in Dutch.
- **The 10 stations and 37 ambulances of Zeeland:** [Ambulancezorg Nederland, Sectorkompas 2024](https://www.ambulancezorg.nl/static/upload/raw/9bdb21aa-82a3-4566-a7aa-7239c2c667a5/AZN+Sectorkompas+2024.pdf), in Dutch.
- **The 63%:** [Maximum coverage problem](https://en.wikipedia.org/wiki/Maximum_coverage_problem) on Wikipedia.
- **The 6 minutes, and the message on the phone:** [HartslagNu](https://hartslagnu.nl), in Dutch.
- **John Snow and the pump:** [Voronoi diagram](https://en.wikipedia.org/wiki/Voronoi_diagram) on Wikipedia.
- **62 kilometers by road:** the route planner of [OpenStreetMap](https://www.openstreetmap.org/directions), on 26 December 2026.

**Next:** [How far is the nearest intensive care?](../4_the_nearest_icu/the_nearest_icu.md), about the hospitals where the ambulance goes.
