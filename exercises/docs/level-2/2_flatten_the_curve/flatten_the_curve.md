# What does flattening the curve change?

**In the spring of 2020, the Netherlands had 1,150 beds in intensive care. How many would it have needed for COVID-19, if everybody had just gone on with their lives?**

![A high wave of patients goes far above the line of all beds. A low and long wave stays below it](curve.svg)

Intensive care is the part of a hospital for people who are so ill that machines have to help them, day and night. In March 2020, nobody could wait to see what the new virus would do. Governments had to choose within days if schools and shops should close. So scientists calculated what could happen, with the little that they knew. Now you do the same, with the same numbers.

- **Level:** 2, from about 15 years old
- **Health:** how an epidemic grows and stops, and what a hospital can do
- **Java:** a `record`, a loop over the days, a function as a parameter, and a chart
- **You get:** an empty file

It helps if you did [Measles at school](../1_measles_at_school/measles_at_school.md) first. There, you followed every student. Here, there are 17.4 million people, so you only count how many there are of each kind.

## The science: three groups

For a new virus, everybody is in one of three groups:

- **Not infected yet.** They can still get it.
- **Contagious.** They have the virus, and can give it to others.
- **Immune.** They had it, and can't get it again for now. In our model, the few who died are here too, because they can't infect anybody either.

People only move from the first group to the second, and from the second to the third. Two scientists from Scotland, Kermack and McKendrick, wrote this down in 1927. It is still the start of almost every calculation about an epidemic.

These are the numbers that scientists in London used in March 2020, when they knew very little about the virus:

| | |
|---|---|
| One person infects, if nobody is immune | 2.4 others |
| Time in which that happens | 6.5 days |
| Infected people who go to a hospital | 4.4% |
| Of those, to intensive care | 30% |
| Days in intensive care | 10 |

**Guess first:** on the worst day, how many beds in intensive care would the Netherlands have needed if nobody had changed anything: **2,000**, **10,000** or **60,000**?

## Step 1: one day later

Start with 1,000 contagious people, and nobody immune. Calculate the next day from today:

- **newly infected** = contagious × 2.4 × (1 day ÷ 6.5 days) × the part of all people that is not infected yet
- **no longer contagious** = contagious × (1 day ÷ 6.5 days)

How many people are contagious after 3 days? And after a week? Then let it run for 150 days, and draw the three groups with `SimpleChart`.

Work in `exercises/src/main/java/jquanta/health/exercises/level2/FlattenTheCurve.java`.

<details>
<summary>Hint: a good design</summary>

Make a `record` for one day, with a method that gives you the next one:

```java
record Day(double notInfected, double contagious, double immune) {

    Day next() {
        // Who moves to which group?
    }
}
```

A record never changes. So you can't mix up today and tomorrow, and you can keep all days in a `List<Day>`.

</details>

<details>
<summary>Hint: 1 day ÷ 6.5 days</summary>

Use a `Duration` for both. Then you can also write one of them in weeks or hours, and it's still right:

```java
double part = DAY.divide(CONTAGIOUS).si;
```

</details>

<details>
<summary>The answer</summary>

Almost **1,800** after 3 days, and about **3,900** after a week. So every week, there are 4 times as many.

</details>

<details>
<summary>What the chart should look like</summary>

![The number of contagious people stays low for 30 days, goes up to 4 million on day 51, and comes down again. In the end, more than 15 million people are immune](curve_groups_chart.png)

</details>

For almost a month, you hardly see anything in the chart. Then, on the worst day, **23%** of all people are contagious at the same time.

Why does it stop, before everybody has had it?

<details>
<summary>The answer</summary>

After a while, most of the people that you meet are immune. When one person infects fewer than one other, the group of contagious people gets smaller. **11%** of all people never get the virus.

</details>

## Step 2: the beds

Now count the beds in intensive care. Add a fourth number to your record:

- **arriving** = no longer contagious × 4.4% × 30%
- **leaving** = in intensive care × (1 day ÷ 10 days)

How many people are in intensive care on the worst day? And which day is that?

<details>
<summary>The answer</summary>

About **62,000**, on day 58. So it's about **60,000**, and that is 54 times as many as there were beds.

Only 1.3% of the infected people need such a bed. But 1.3% of millions of people, in a few weeks, is still far too much.

</details>

## Step 3: flatten it

If people meet fewer others, the virus finds fewer people. Suppose that everybody has 25% fewer contacts, from the first day to the last. Then one person infects 25% fewer others. Do the same for 40% and 50%.

For each of them, find the largest number of people in intensive care, the day on which that happens, and how many people were infected in the end. Draw them in one chart, with a line for the 1,150 beds.

<details>
<summary>Is your last number too low?</summary>

A flat curve is also a long one. With 50% fewer contacts, the epidemic takes more than a year. Let your program run for 1,500 days.

</details>

<details>
<summary>What the chart should look like</summary>

![Four waves. The more contacts people avoid, the lower, later and longer the wave. Even the lowest one, with 50% fewer contacts, goes above the line of the beds](curve_chart.png)

</details>

<details>
<summary>The answer</summary>

| Fewer contacts | Most in intensive care | Day | Infected in the end |
|---|---|---|---|
| 0% | 62,000 | 58 | 89% |
| 25% | 37,200 | 88 | 74% |
| 40% | 17,700 | 136 | 55% |
| 50% | 5,200 | 240 | 31% |

Look at 25%. The peak is 40% lower, but the number of infected people is only 17% lower. That is what *flattening the curve* does best: the same virus, but not everybody at the same time.

And it isn't enough. Even if people have only half of their contacts, there are 4 to 5 patients for every bed.

</details>

How many percent fewer contacts do you need, so that there is a bed for everybody?

<details>
<summary>The answer</summary>

At least **55%** fewer contacts. Then one person infects 2.4 × 0.45 = 1.08 others, so almost exactly one.

The scientists in London found the same with a much larger model. With the mildest plans, the peak was a lot lower, but still far too high for the hospitals. So there are two different goals. You can *slow down* an epidemic, or you can make it *shrink*: then one person must infect fewer than 1 other.

</details>

## Step 4: a week later

Nobody changes their life on the first day of an epidemic that they can't see yet. So now, let people live normally at first. Then, from one day on, they have 70% fewer contacts.

What is the last day on which they can start, if there must always be a bed for everybody? And what happens if they start one week later? Or two?

<details>
<summary>Hint: contacts that change</summary>

The part of the contacts now depends on the day. You can give a function to your method:

```java
static List<Day> epidemic(int days, IntToDoubleFunction contacts)
```

Then you call it with `epidemic(300, day -> day < start ? 1 : 0.3)`. `IntToDoubleFunction` is in `java.util.function`.

</details>

<details>
<summary>The answer</summary>

| Start on day | Most in intensive care |
|---|---|
| 23 | 1,100 |
| 30 | 4,200 |
| 37 | 13,900 |

Day **23** is the last one. One week later, you need almost 4 times as many beds, for the same measures.

Look also at the *day* of the peak. With a start on day 23, it's on day 34. So for 11 days after everybody has changed their life, it still gets worse in the hospital. Those patients were infected before.

</details>

## Step 5: back to normal

Start on day 23. After 60 days, only 200 people are left in intensive care, and everybody goes back to all of their normal contacts. What happens?

<details>
<summary>The answer</summary>

![A very low wave until day 90, and then a wave up to 59,000 people in intensive care on day 133](curve_wave_chart.png)

It all begins again, and the peak is almost as high as without measures: 59,200 people. Only 2% of all people were immune, so for the virus, almost nothing had changed.

So was it useless? That depends on what you do with the time. In that time, doctors can learn how to treat the illness, hospitals can add beds, and scientists can make a vaccine. A vaccine moves people from the first group to the third, without the illness.

</details>

## What really happened

In March 2020, the Netherlands closed schools, restaurants and sports clubs, and people stayed at home. On 7 April, there were **1,424** Dutch COVID-19 patients in intensive care, and some of them were in Germany. That is more than all 1,150 beds from before, and there were also other patients. The hospitals had quickly added beds. After that day, the number went down.

Can you say from your program what would have happened without the measures? Not exactly. But without any change, in the measures or in what people do by themselves, it would have been much more than 1,424.

Your program can't tell you if a measure is a good idea. Closing a school also harms people, and the program doesn't count that. It only shows what happens to the virus and the beds.

## How sure is this?

- **Exact:** nothing. This is a model, and people aren't numbers.
- **Measured:** the 1,150 beds, the 1,424 patients and the 17.4 million people.
- **Estimated in March 2020:** all numbers in the table. The scientists calculated with 2.0 to 2.6 others, and 2.4 was in between. Later, patients turned out to stay in intensive care longer than 10 days: about 2 to 3 weeks on average, in the countries of Europe that were compared.
- **Our choice:** 1,000 contagious people at the start. With another number, the whole curve comes earlier or later, but its height hardly changes.

**Left out:**

- Age. Old people get much more ill than young people.
- Friends and families. You often meet the same people.
- Fear. People change what they do when they see bad news.
- The other patients. The 1,150 beds were not empty: on average, 70% of them were in use.

All of this makes a real peak lower or later than ours. So don't trust the 62,000. Trust that it's far more than 1,150, and that a week matters.

## Extra challenges

**Longer in bed.** Let patients stay in intensive care for 20 days instead of 10. What happens to the peak? Does it double?

<details>
<summary>The answer</summary>

No. It goes from 62,000 to about **92,700**, one and a half times as many, and it comes 4 days later. It would only double if new patients came in at the same speed for a long time. But the wave is over before that.

</details>

**On and off.** Let people have 70% fewer contacts when more than 500 people are in intensive care, and all their contacts when there are fewer than 100. How many times does that happen in two years?

<details>
<summary>The answer</summary>

**9 times**, for the first time on day 23, and then about every three months. There are never more than 1,118 people in intensive care, so they all fit. But after two years, only 14% of the people have been infected. So you would have to go on for years, or find a vaccine.

</details>

**A vaccine.** Start on day 23 with 70% fewer contacts. From day 83 on, vaccinate 100,000 people a day, and let everybody have 45% of their contacts. On which day can they safely go back to normal? Suppose that the vaccine works at once and always, and that you only give it to people who haven't had the virus.

<details>
<summary>The answer</summary>

On day **127**, after 44 days and 4.4 million vaccinations. If they do it one week earlier, a new wave comes, with about 2,600 people in intensive care.

The vaccinations go on after day 127, and that is why it works: the virus needs time to grow, and every day, it finds fewer people. A real vaccine needs some weeks to work, and it doesn't protect everybody. So in real life, it takes longer.

</details>

**Flu.** One person with the flu infects about 1.3 others in an ordinary winter. How many people are infected in the end?

<details>
<summary>The answer</summary>

**43%** of the people who can still get it. Many people can't, because they had almost the same flu before. So in a real winter, it's fewer.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The numbers in the table, and the two goals:** [Report 9: Impact of non-pharmaceutical interventions to reduce COVID-19 mortality and healthcare demand](https://www.imperial.ac.uk/mrc-global-infectious-disease-analysis/disease-areas/covid-19/report-9-impact-of-npis-on-covid-19), Imperial College London (16 March 2020).
- **The people, the beds and the measures:** [The Dutch COVID-19 approach: regional differences in a small country](https://pmc.ncbi.nlm.nih.gov/articles/PMC7450952/) (2020).
- **The patients in April 2020, and the 70%:** [First drop in COVID-19 patients treated in ICU since pandemic began](https://nltimes.nl/2020/04/08/first-drop-covid-19-patients-treated-icu-since-pandemic-began), NL Times. There were 1,408 on 8 April, 16 fewer than the day before.
- **How long patients stayed:** [a comparison of intensive care in countries of Europe](https://pmc.ncbi.nlm.nih.gov/articles/PMC8632742) (2021).
- **The three groups:** [Kermack–McKendrick theory](https://en.wikipedia.org/wiki/Kermack%E2%80%93McKendrick_theory) on Wikipedia.
- **The flu:** [Estimates of the reproduction number for seasonal, pandemic, and zoonotic influenza](https://pmc.ncbi.nlm.nih.gov/articles/PMC4169819/) (2014).

**Next:** [Where do you put five ambulance stations?](../3_ambulance_stations/ambulance_stations.md), about people, water, and what is fair.
