# Which pump made these people ill?

**In September 1854, hundreds of people died in one small part of London, in ten days. Where did the illness come from? You get the numbers of a doctor who was there.**

![A map without streets. Hundreds of red dots, for people who died, lie around one of the blue pumps](pumps.svg)

The illness was cholera. It gives you such bad diarrhea that your body dries out, sometimes within a day. Most doctors believed that it came from bad air. John Snow, a doctor who lived close by, had another idea: it's in the water. He asked the families of the people who had died where they got their water. Later, he drew a map for his book. You get the addresses on that map, and you find out if he was right.

- **Level:** 1, from about 13 years old
- **Health:** how an illness spreads, and how you find out where it comes from
- **Java:** loops that count, a method that finds the smallest, and dates
- **You get:** the addresses of 489 people who died, eight pumps, and a map

## The science: ask where

In 1854, most houses in London had no tap. You took a bucket to a pump in the street. Under it was a well: a deep hole with water in it.

A doctor looks at one patient, and asks: *what* does this person have? Snow looked at all of them together, and asked: *where* do they live, *when* did they fall ill, and *what did they do* that others didn't? That is called **epidemiology**. It is still how people find out which food made a whole school ill.

**Guess first:** on 8 September 1854, one of the pumps was closed. Of all the people who fell ill, how many were ill already before that day: **1 of 10**, **half of them** or **9 of 10**?

## Step 1: count the people

Open `exercises/src/main/java/jquanta/health/exercises/level1/WhichPump.java`. [`ADDRESSES`](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/john-snow/deaths.csv) is a list with every address where people died. Each one has a `place()`, and `deaths()`: how many people died there.

1. Finish the method `allDeaths`.
2. How many addresses are there? How many people died at the worst one?

<details>
<summary>Hint</summary>

```java
int deaths = 0;
for (CholeraAddress address : ADDRESSES) {
    deaths += address.deaths();
}
return deaths;
```

</details>

<details>
<summary>The answer</summary>

**489 people**, at 250 addresses. At one address, 15 people died.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level1/WhichPumpTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: the nearest pump

Nobody carries a bucket of water farther than needed. So most people used the pump that was closest to them.

1. Finish the method `distance`. A place can tell you how far it is to another one: `distanceTo`.
2. Finish the method `nearest`. Start with the first pump as the best one. Then look at all others. Is one closer? Then that is the best one now.

<details>
<summary>Hint</summary>

`a.lt(b)` is true if length `a` is less than length `b`.

```java
if (distance(address, pump).lt(distance(address, best))) {
    best = pump;
}
```

</details>

## Step 3: which pump?

1. Finish the method `deathsNear`: how many people died at the addresses that are closest to this pump?
2. Print it for all eight pumps.
3. Show the map, with `pumpMap().show()`. Every address has the color of its nearest pump.

<details>
<summary>The answer</summary>

| Pump | People who died closest to it |
|---|---|
| **Broad Street** | **340** |
| Crown Chapel | 65 |
| South Soho | 40 |
| Bridle Street | 27 |
| Warwick Street | 12 |
| Great Marlborough Street | 5 |
| Dean Street | 0 |
| Coventry Street | 0 |

Of every 10 people who died, 7 lived closest to the pump in **Broad Street**.

</details>

<details>
<summary>What the map should look like</summary>

![A map of Soho. Most circles are red, and lie around the pump in Broad Street. To the west, there are blue ones, and in the south gray and orange ones](pump_map.png)

This is the map of today. Some streets have another name now: Broad Street is Broadwick Street.

</details>

Is that enough to close the pump? Not yet. Maybe there are just more houses around Broad Street.

## Step 4: closer is worse

If the water of this pump made people ill, there must be many deaths close to it, and few far away. Finish the method `deathsWithin`, and try it for the pump in Broad Street, with 50, 100, 150, 200, 250 and 300 meters.

<details>
<summary>The answer</summary>

| Within | People who died |
|---|---|
| 50 m | 60 |
| 100 m | 197 |
| 150 m | 339 |
| 200 m | 451 |
| 250 m | 483 |
| 300 m | 488 |

92% of all deaths are within 200 meters. Farther than 300 meters away, there is only one. And London was much larger than that!

</details>

## Step 5: the people who did *not* fall ill

A good detective also looks for the opposite: somebody who should have been ill, and wasn't. Snow found two groups, right next to the pump.

- **The workhouse:** a home for poor people, with 535 of them. Only 5 died. The streets around it were hit so hard that Snow expected more than 100.
- **The brewery:** a factory for beer, with more than 70 workers. None of them got seriously ill.

1. Finish the method `part`. Which part of the people in the workhouse died? And which part is 100 of 535?
2. If the brewery had been as bad as those streets, how many of the 70 workers would have died?
3. What did these two groups do differently? Think, before you look.

<details>
<summary>Is your answer 0?</summary>

`5 / 535` is 0 in Java, because both are whole numbers. Make one of them a `double`: `(double) deaths / people`.

</details>

<details>
<summary>The answer</summary>

1. **0.9%**, and not 18.7%.
2. About **13**.
3. The workhouse had its **own well**. And the workers in the brewery got **free beer**. Their boss thought that they never drank water at all. The brewery also had its own well.

They breathed the same air as everybody else, but they drank something else. So it was probably the water, and not the air.

</details>

And there was the opposite too. A woman of 59, far away in Hampstead, died of cholera. Snow visited her son. He said that she liked the water of the pump in Broad Street best, so a cart took a large bottle of it to her house. A niece who visited her drank it as well. The niece went home, to another part of London, and died there.

## Step 6: did it help?

On 7 September, Snow told his story to the men who looked after that part of town. The next day, they took the **handle** off the pump. Without it, nobody could get water.

That's the end of the story that people often tell. But you have the numbers of every day, in [`DAYS`](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/john-snow/days.csv).

1. Show the chart, with `dayChart().show()`. On which day did the most people fall ill? What happened after 8 September?
2. Finish the method `illBefore`. How many people had fallen ill before the handle was off? How many on that day or later?

<details>
<summary>What the chart should look like</summary>

![A chart with two high peaks. On 1 September, 143 people fell ill, and the next day the most people died. When the handle comes off, on day 8, both lines are low already](day_chart.png)

</details>

<details>
<summary>The answer</summary>

1. On **1 September**, 143 people fell ill. On 8 September, there were only 12.
2. **516** before, and only **55** from that day on. Of 45 others, Snow didn't know the first day.

So **9 of 10** were ill already, and it was almost over. Many people had run away: Snow wrote that in the worst streets, more than three-quarters of them had left.

</details>

Snow saw that himself. He wrote that the illness had gone down so much *before* the handle was off, that "it is impossible to decide" if it helped. A good scientist also tells you what the numbers do *not* show.

But maybe it stopped a second wave. A priest, Henry Whitehead, first wanted to prove that Snow was wrong. He talked to hundreds of people, and found out that Snow was right. He also found the start: a baby at Broad Street 40, who fell ill at the end of August. The mother washed the baby's clothes, and threw the water away. It went into a pit in front of the house. The wall of the pit was broken, and the well of the pump was right next to it.

## What it means for people

Many people didn't believe Snow at first. The handle even came back when the cholera was gone. But some years later, London built [large sewers](https://en.wikipedia.org/wiki/London_sewer_system), so that dirty water didn't go into the drinking water anymore.

It isn't gone from the world. Cholera still comes where people don't have clean water, for example after a war or a flood. It's easy to treat if you're in time: with clean water, sugar and salt. But it's better if nobody gets ill, and for that, you need a tap with clean water.

## How sure is this?

- **Exact:** which pump is the nearest, in a straight line.
- **From real sources:** the addresses and the pumps on Snow's map, and the numbers in his book.
- **Our choice:** the straight line. Snow did it better: he looked at how far you had to *walk*, around the houses. He drew a line on his map through the places where two pumps were equally far. If there is no street in between, a pump that looks close can be far away.

**Left out:**

- Some of the people. The map has 489 deaths, but Snow's table has 616. He couldn't find every address.
- How many people lived in every house. Where many people live, many people die, of anything.

So a map alone isn't a proof. That is why step 5 is so strong: the same place, but other water.

## Extra challenges

**Without Broad Street.** Suppose that the pump in Broad Street isn't on your map. Take it away from the list. Which pump gets the most deaths now? Would you close the wrong one?

<details>
<summary>The answer</summary>

Crown Chapel gets the most: 172, or 35% of all deaths. South Soho has 145, and Bridle Street 121. So there is no clear winner anymore, and you would probably close the wrong pump. A map can fool you if something is missing on it.

</details>

**Per address.** Is the *average* number of deaths at one address also much larger around Broad Street than around Crown Chapel?

<details>
<summary>The answer</summary>

No, hardly: it's 2.0 around Broad Street, and 1.8 around Crown Chapel. There weren't many more deaths in each house, but there were many more houses with deaths.

</details>

**The middle.** Calculate the average latitude and longitude of all people who died. How far is that from the pump in Broad Street?

<details>
<summary>The answer</summary>

Only **19 meters**. Don't forget to count an address with 5 deaths five times.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The book:** John Snow, [On the Mode of Communication of Cholera](https://www.gutenberg.org/ebooks/72894), 1855. The workhouse, the brewery, the woman in Hampstead, the table with the days, and "it is impossible to decide".
- **The map:** [Robin Wilson](https://blog.rtwilson.com/john-snows-cholera-data-in-more-formats/) put it on the computer, and the package [mdsr](https://github.com/mdsr-book/mdsr) shares it.
- **Snow had his idea before he had his map:** [Map-making and myth-making in Broad Street](https://doi.org/10.1016/S0140-6736(00)02442-9), The Lancet (2000).
- **The baby, the pit and the priest:** [the outbreak at Broad Street](https://epi-snow.ph.ucla.edu/Stream2_BSPoutbreak_f.html), University of California, Los Angeles, and [John Snow hunts the blue death](https://sciencehistory.org/distillations/john-snow-hunts-the-blue-death), Science History Institute.
- **Cholera today:** the [World Health Organization](https://www.who.int/news-room/fact-sheets/detail/cholera).

**Next:** [Why don't you take three pills at once?](../2_three_pills_at_once/three_pills_at_once.md), about a medicine that leaves your body faster than you think.
