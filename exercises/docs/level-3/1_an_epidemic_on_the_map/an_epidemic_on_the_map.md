# How does an epidemic travel across a country?

**It starts with 100 contagious people in one town. Can you stop it by closing the roads?**

![Three maps of squares. First one square is red, then the squares around it and one far away, and then all of them](squares.svg)

On 27 February 2020, the Netherlands heard of its first patient with COVID-19, in a hospital in Tilburg. A month later, there were patients in every province. A virus has no legs, so people carried it. You build a country with real numbers, let a virus travel over the map, and then you close the roads.

- **Level:** 3, from about 17 years old
- **Health:** how people take an illness with them, and which measures help
- **Java:** arrays of records, a function as a parameter, and a map with a slider
- **You get:** the people of the Netherlands in squares of 10 kilometers, and the real patients of 2020

It helps if you did [What does flattening the curve change?](../../level-2/2_flatten_the_curve/flatten_the_curve.md) first. There, the whole country was one group of people. Now, the country gets a map.

## The science: near, large, or far away

In every square, there are three groups: people who are not infected yet, contagious people, and immune people. [`SirState`](https://github.com/jquanta/jquanta-health/blob/master/lib/src/main/java/jquanta/health/epidemics/SirState.java) keeps them together.

Most of your contacts are close to home. But some are not: at work, with family, or at a concert. We choose that on a normal day, **10%** of all contacts are outside your own square. Where? Two things matter:

- **How many people live there.** More people go to a city than to a village.
- **How far it is.** Twice as far means four times as few visits.

So the pull of a square is **people ÷ distance²**. It looks like the gravity between two planets, so scientists call it a **gravity model**. It works surprisingly well for travelers.

**Guess first:** from the first day on, people travel 90% less. How many of the people who would get the virus don't get it now: **half of them**, **a tenth of them** or **nobody**?

## Step 1: who goes where?

Open `exercises/src/main/java/jquanta/health/exercises/level3/EpidemicOnTheMap.java`. `DISTRICTS` is a list with all squares where people live. The number of a square is its place in that list.

Finish the method `visits`. For the people of one square, it gives one number for every other square: which part of the contacts away from home is there. Together, they must be 1. Your own square gets 0.

Where do the people of Tilburg go? `index(TILBURG)` gives you the number of the square, and `TOWNS` has some other towns.

<details>
<summary>Hint</summary>

First calculate the pull of every square, in an array. Then divide each number by the sum of all of them.

</details>

<details>
<summary>The answer</summary>

| Town | Part of the visits |
|---|---|
| Eindhoven | 3.06% |
| Rotterdam | 2.19% |
| Amsterdam | 0.84% |
| Maastricht | 0.21% |
| Groningen | 0.05% |

Rotterdam is twice as far as Eindhoven, but many more people live there. And only 1 in 2,000 visits goes to Groningen. Remember that number!

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level3/EpidemicOnTheMapTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: one day

Now it gets tricky. If you visit another square, you don't only meet the people who live there. You also meet the other visitors. And somebody from your own town can bring the virus home.

So do it in two steps.

1. **Who is where?** Finish the method `contagiousPart`. For every square, count the contagious people who are there: `1 - away` of its own people, and `away × VISITS[from][to]` of all others. Count all people in the same way. Then divide.
2. **Who gets infected?** Finish the method `next`. The people of a square spend a part of their contacts at home, and the rest in other squares. Take the average of the contagious parts that they meet. Then the chance to be infected today is

   **2.4 × contacts × (1 day ÷ 6.5 days) × that average**

   With that chance, `SirState.next(chance, CONTAGIOUS)` gives you tomorrow.
3. **All days.** Finish the method `epidemic`. It begins with 100 contagious people in Tilburg. The parameter `rules` is a function: give it a day, and it tells you what people do on that day.

<details>
<summary>Hint: is it right?</summary>

Look at the test `testContagiousPart`. If 20% of the people are contagious in *every* square, then travel can't make a difference. You must find 20% everywhere.

</details>

<details>
<summary>Hint: the loop in contagiousPart</summary>

```java
for (int from = 0; from < today.length; from++) {
    for (int to = 0; to < today.length; to++) {
        double part = from == to
                ? 1 - away
                : away * VISITS[from][to];
        // Which people of from are in to?
    }
}
```

</details>

## Step 3: the map

Let nobody do anything: `epidemic(day -> Rules.NORMAL)`.

1. Show the map with `spreadMap("An epidemic from Tilburg", days).show()`, and move the slider. Where does the virus go first?
2. Finish the method `arrival`: the first day on which 1 in 1,000 people in a square is contagious. When does the virus come to every town?
3. Finish the method `busiestDay`. When are the most people contagious, in the whole country? Then show `townChart(days)`.

<details>
<summary>What the map should look like</summary>

![A map of the Netherlands in squares, on day 45. Around Tilburg it's dark blue, and the farther away, the lighter it gets](spread_map.png)

</details>

<details>
<summary>The answer</summary>

| Town | The virus arrives on day |
|---|---|
| Tilburg | 5 |
| Eindhoven | 24 |
| Maastricht | 29 |
| Rotterdam | 29 |
| Amsterdam | 32 |
| Groningen | 36 |

It takes 19 days to get to Eindhoven, 30 kilometers away. And then only 12 more to get to the other end of the country! At first, there are few people who can carry it. When there are many, the virus is everywhere at once. Even 1 in 2,000 visits is then more than enough.

The busiest day is day **65**. Then 21.9% of all people are contagious. In the end, 88.9% have been infected.

</details>

<details>
<summary>What the chart should look like</summary>

![Three waves. In Tilburg, the wave comes first, and it's the lowest. Rotterdam comes 12 days later, and Groningen 18 days later](town_chart.png)

</details>

## Step 4: close the roads?

`plans()` has five plans. "90% less travel" means that people have the same number of contacts, but almost all of them close to home. "25% fewer contacts" means that they travel as before, but meet fewer people, everywhere.

Which plan do you think is the best? Write it down. Then calculate for each of them the busiest day, how many people are contagious on that day, and how many are infected in the end.

<details>
<summary>The answer</summary>

| Plan | Busiest day | Contagious then | Infected in the end |
|---|---|---|---|
| Nothing | 65 | 21.9% | 88.9% |
| 90% less travel from day 30 | 66 | 21.2% | 88.9% |
| 90% less travel from day 1 | 76 | 20.3% | 88.9% |
| 25% fewer contacts from day 30 | 82 | 11.7% | 74.0% |
| 50% fewer contacts from day 30 | 151 | 1.5% | 31.7% |

Closing the roads on day 30 wins **one day**. On that day, hardly anybody is ill, so it looks early. But the virus is already everywhere.

If you do it on day 1, you win 11 days. Even with 99% less travel, it's only 23 days. And in the end, *just as many* people have been infected: 88.9%. So closing the roads saves **nobody** from the virus.

But if everybody meets a quarter fewer people, the peak is only about half as high, and 15 of every 100 people never get the virus who would get it without a plan.

</details>

<details>
<summary>What the chart should look like</summary>

![Five waves. The three with less travel or no plan are almost equally high. With 25% fewer contacts, the wave is half as high, and with 50% fewer, it's almost flat](plans_chart.png)

</details>

Why is that? Every infected person infects 2.4 others. If you can't go to another town, you infect 2.4 people in your own. Closing the roads changes *where* the virus goes, but not *how fast it grows*.

Scientists looked at 23 studies about influenza, and found the same. Travel restrictions inside a country made the peak about a week and a half later. But they made the number of ill people less than 2% smaller.

Is that useless? No. In 11 days, a hospital can add beds. And for an island, it can be very different, if *nobody* goes there.

## Step 5: the real spring of 2020

[`ADMISSIONS`](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/netherlands/coronawatchnl/admissions.csv) has the real patients in Dutch hospitals, for each province and each day. Does the model look like it?

1. Finish the method `reached`: on which day did every province have at least 5 patients for every 100,000 people?
2. Show `provinceChart()`. What looks like your map? What doesn't?

<details>
<summary>What the chart should look like</summary>

![Five lines from 13 March to 30 April 2020. Limburg and Noord-Brabant are the highest. Groningen stays almost at the bottom](province_chart.png)

</details>

<details>
<summary>The answer</summary>

| Province | 5 for every 100,000 on | On 9 April |
|---|---|---|
| Noord-Brabant, with Tilburg | 17 March | 74 |
| Limburg, with Maastricht | 18 March | 106 |
| Zuid-Holland, with Rotterdam | 24 March | 34 |
| Noord-Holland, with Amsterdam | 24 March | 38 |
| Groningen | 29 March | 9 |

**The same:** the order, from the south to the north. And there are 12 days between Brabant and Groningen. In the model, Groningen is 12 days after Eindhoven.

**Not the same:** in the model, every town gets a wave that is about equally high. In real life, Groningen hardly got one. In the middle of March, schools, restaurants and sports clubs closed in the *whole* country. In the south, the wave was already high by then. In the north, it had only just begun. That is the week that matters.

Also, Limburg got more patients than Brabant. The model has only one start, in Tilburg. In real life, more than one person brought the virus into the country. And in the south, people had just celebrated carnival, close together.

</details>

## What it means for people

In an epidemic, people often want to close a border first. It sounds logical. Your model shows what it can do: it buys time. And it shows what it can't do.

But a model doesn't choose. Fewer contacts also means: no school, no visits to your grandmother, and shops that go bankrupt. A program can tell you what happens to the virus. It can't tell you what that is worth.

## How sure is this?

- **Exact:** nothing. This is a model with averages, and people aren't averages.
- **Measured:** where people live, and the patients of 2020.
- **Estimated in March 2020:** 2.4 others, and 6.5 days.
- **Our choice:** 10% of the contacts away from home, 100 people in Tilburg, and the distance times itself. If you choose 2% instead of 10%, the peak comes about a week later. The conclusion stays the same.

**Left out:**

- Chance. The model can have 0.01 contagious people in a square, and they go on infecting others. In real life, that is nobody at all, or one person. So a real virus arrives later in small places, and sometimes it dies out there.
- Children and old people, and the difference between a city and a village.
- Fear. People change what they do when they see bad news.
- The time between an infection and a hospital: one or two weeks. So the dates of step 5 are later than the days in your model.

Don't trust a single day in this model. Trust the difference between two plans.

## Extra challenges

**Another start.** Begin in Groningen, or in Amsterdam. Does the peak of the country come earlier or later?

<details>
<summary>The answer</summary>

It hardly matters.

| Start | Busiest day | Contagious then |
|---|---|---|
| Amsterdam | 64 | 21.9% |
| Tilburg | 65 | 21.9% |
| Groningen | 68 | 21.4% |

Each time, 88.9% are infected in the end. From a corner of the country, the virus needs only three days more.

</details>

**Only the south.** Let only the people within 60 kilometers of Tilburg have 50% fewer contacts, from day 20 on. Does it help the others?

<details>
<summary>The answer</summary>

It helps the south a lot, and the others hardly.

| Infected in the end | Without a plan | With this plan |
|---|---|---|
| The south | 88.8% | **44.6%** |
| All others | 88.9% | **88.4%** |

For the others, the busiest day comes 3 days later. On day 20, the virus had already left the south.

</details>

**With chance.** Let chance decide for every contagious person, every day: how many others do they infect, and are they still contagious tomorrow? You don't need the map for this. How often does the epidemic die out by itself, if you begin with 1 person? With 3? And with 10?

<details>
<summary>The answer</summary>

With 1 person, it dies out in about **37%** of the runs. With 3 people, in about **5%**, and with 10, almost never.

With 3 people, all three of them must be unlucky for the virus: 0.37 × 0.37 × 0.37 is about 0.05. So with 100 people, as in step 3, you can leave out chance at the start.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The first patient:** [NL Times](https://nltimes.nl/2020/02/27/coronavirus-netherlands-first-positive-case-covid-19-reported), 27 February 2020. **Carnival:** the [Irish Times](https://www.irishtimes.com/news/world/europe/how-dutch-false-sense-of-security-helped-coronavirus-spread-1.4199027), 2020.
- **2.4 others, and 6.5 days:** [Report 9](https://www.imperial.ac.uk/mrc-global-infectious-disease-analysis/disease-areas/covid-19/report-9-impact-of-npis-on-covid-19), Imperial College London (16 March 2020).
- **What travel restrictions do:** [Effectiveness of travel restrictions in the rapid containment of human influenza](https://pmc.ncbi.nlm.nih.gov/articles/PMC4264390/) (2014).
- **The measures of March 2020:** [The Dutch COVID-19 approach](https://pmc.ncbi.nlm.nih.gov/articles/PMC7450952/) (2020).
- **The patients:** RIVM, collected by [CoronaWatchNL](https://github.com/J535D165/CoronaWatchNL).
- **The people:** [Statistics Netherlands](https://www.cbs.nl/nl-nl/dossier/nederland-regionaal/geografische-data/kaart-van-500-meter-bij-500-meter-met-statistieken) (CBS).
- **The gravity model:** [Wikipedia](https://en.wikipedia.org/wiki/Gravity_model_of_migration).

**Next:** [How do bacteria beat an antibiotic?](../2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.md), about an epidemic inside one patient.
