# Did the vaccine stop the measles?

**Two people argue about the same illness. Both have a chart, and both charts are honest. How can they disagree?**

![Two charts next to each other. The deaths by measles were already going down long before the vaccine of 1968. The number of people with measles only went down after it](two_charts.svg)

"The vaccine stopped the measles," says one. "No," says the other, "it was going away already. Look!" You get the real numbers, and you find out who is right.

- **Level:** 2, from about 15 years old
- **Health:** what a vaccine changes, the difference between getting ill and dying, and what a report is worth
- **Java:** records, loops over a list, a function as a parameter, and charts
- **You get:** [86 years of measles](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/ukhsa/measles_england_wales.csv) in England and Wales, [the babies that were born](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/ons/births_england_wales.csv), and the tests of a laboratory

It helps if you did [How does measles go through a school?](../1_measles_at_school/measles_at_school.md) first. There, you see how one child infects the others.

## The science: counting an illness

Measles is one of the most contagious illnesses that we know. Before there was a vaccine, almost every child got it. Most of them got better. Some became very ill, and some died.

In England and Wales, doctors have had to report every patient with measles since 1940. From 1968, children could get a vaccine. At first, many didn't get it. In 1988, a new one came, against three illnesses at once: MMR, for measles, mumps and rubella. Then many more children got it.

So we have three times to compare: before the vaccine, the first twenty years with it, and the years since MMR.

**Guess first:** in a normal year before the vaccine, about 800,000 babies were born in England and Wales. How many people with measles did the doctors report in such a year: **4,000**, **40,000** or **400,000**?

## Step 1: the rhythm

Open `exercises/src/main/java/jquanta/health/exercises/level2/MeaslesVaccine.java` and run it. You see the years before the vaccine. The axis counts from 1968, so -10 is 1958.

1. What do you notice about the line?
2. Finish the method `peaks`: the years with more measles than the year before *and* the year after.
3. Try it with `between(1940, 1968)`. How many years are there between two peaks?

<details>
<summary>Hint</summary>

Start your loop at the second year, and stop before the last one. Those two have only one neighbor.

</details>

<details>
<summary>What the chart should look like</summary>

![A line that goes up and down like the teeth of a saw. From 1951 on, there is a peak every two years. The highest is in 1961](two_years.png)

</details>

<details>
<summary>The answer</summary>

The peaks are in 1941, 1943, 1945, 1948, 1951, 1953, 1955, 1957, 1959, 1961, 1963, 1965 and 1967. From 1951 on, there is one **every two years**. The highest is 1961, with 763,531 people.

After a large epidemic, most children have had measles, and you almost never get it twice. So the virus finds nobody to infect. But every year, new children start school. After two years, there are enough of them for the next epidemic.

So never compare just two years! With 1961 and 1962, you could "prove" that measles was disappearing, six years before the vaccine.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level2/MeaslesVaccineTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: before and after

An average over many years hides the rhythm. That's what we need now.

1. Finish the method `average`. Its second parameter is a function that takes one number from a year. `average(years, MeaslesYear::reported)` is about the people with measles, and `average(years, MeaslesYear::deaths)` is about the deaths.
2. Use `printAverages` for 1958 to 1967, for 1969 to 1987, and for 1989 to 2025. Don't look at the deaths of every 1,000 yet, because that's step 3.
3. Show all years with `casesChart(1940, 2025).show()`.

<details>
<summary>What the chart should look like</summary>

![Until 1967, the line jumps between about 150,000 and 760,000. After that, it gets lower, and from about 1990 on it's almost flat on the axis](cases.png)

</details>

<details>
<summary>The answer</summary>

| Years | People with measles, in a year |
|---|---|
| 1958 to 1967, before the vaccine | **412,094** |
| 1969 to 1987, the first vaccine | **117,911** |
| 1989 to 2025, MMR | **5,172** |

So before the vaccine, it was about **400,000** in a normal year. Of every 80 of them, about one is left.

We left out 1968 and 1988, because in those years something new started.

</details>

## Step 3: the other chart

Now for the person who said that measles was going away already.

1. Show the deaths with `deathsChart(1940, 2025).show()`. When does that line go down?
2. Finish the method `deathsPer1000`: add up all deaths and all people with measles, and then divide.
3. Use `printAverages` for 1940 to 1949, 1950 to 1957, and 1958 to 1967. All of these years are before the vaccine. What went down, and what didn't?

<details>
<summary>What the chart should look like</summary>

![The line starts at about 860 deaths, has its highest peak of 1,145 in 1941, and is already below 200 for most years after 1950. After the vaccine, it goes to almost zero](deaths.png)

</details>

<details>
<summary>The answer</summary>

| Years | People with measles, in a year | Deaths, in a year | Deaths of every 1,000 |
|---|---|---|---|
| 1940 to 1949 | 342,669 | **569** | **1.66** |
| 1950 to 1957 | 444,186 | **158** | **0.36** |
| 1958 to 1967 | 412,094 | **86** | **0.21** |

So the second person has a point. The *deaths* went down long before the vaccine. But the number of people who *got* measles didn't: it even went up a little.

Both charts are honest, but they answer different questions:

- **How many children get ill?** That changed after the vaccine came.
- **How dangerous is it if you're ill?** That changed before. Measles is more dangerous for children without enough good food, and doctors got better medicines against the pneumonia that can follow. Those are likely reasons, but our numbers can't tell you which one counts the most.

After 1968, both worked together: fewer people got ill, so fewer people died.

</details>

## Step 4: without the vaccine

How many people didn't get measles because of the vaccine? You can't count something that didn't happen. But you can calculate it, if you say what you expect without a vaccine.

1. Finish the method `prevented`. Suppose that every year from 1968 to 2025 had been like the average of 1958 to 1967. How many more people would have had measles?
2. How many more would have died?

<details>
<summary>Hint</summary>

`between(VACCINE, 2025)` gives you the 58 years with a vaccine. Take the difference between the two averages, times the number of years.

</details>

<details>
<summary>The answer</summary>

**21.15 million** people more with measles, and **4,494** more deaths.

The UK Health Security Agency says for the whole United Kingdom: at least 20 million people with measles and 4,500 deaths prevented. You just found nearly the same numbers yourself.

But look at what we supposed. Also without the vaccine, doctors would have become better at treating measles, so maybe fewer people would have died than we calculated. An answer about a world that never was is always an estimate.

</details>

## Step 5: how many were there really?

A doctor can only report a patient who comes. Many parents knew measles when they saw it, and stayed at home with their child. So how many people had measles *really*?

There is a trick. Almost every child got measles once. So in a normal year, there must be about as many people with measles as there are babies.

1. `averageBabies(1958, 1967)` gives you the babies in a year. Compare that with the reports.
2. Finish the method `partReported`.

<details>
<summary>The answer</summary>

There were 819,898 babies in a year, and 412,094 reports. So the doctors reported about **50%**, only half of all people with measles.

Scientists found the same in 1985, in a much more careful way: between 40% and 60%.

What does that do to your other answers? The vaccine prevented about twice as many illnesses, around 42 million. And measles was half as dangerous for one person as you thought in step 3, because the same deaths belong to twice as many people.

</details>

## Step 6: can you trust these numbers?

In the past, the reports were too low. What about today? Few doctors have ever seen measles, and other illnesses give you spots too. So now a laboratory tests it. For England only, [`TESTED`](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/ukhsa/measles_tests_england.csv) has the reports and the ones that a test confirmed.

1. Finish the method `percentConfirmed`. Try it with all of `TESTED`.
2. England is a part of England and Wales. So which of the two must have the most reports?
3. Finish the method `impossible`, and see if that's always true.
4. `missing(TESTED)` counts how many reports are missing in those years, at least. Do you have to do the other steps again?

<details>
<summary>The answer</summary>

Only **22%** was confirmed: 10,453 of the 46,554 reports. Not every report was tested, so 22% is the least that it can be.

And four years can't be true:

| Year | England | England *and* Wales |
|---|---|---|
| 2019 | 2,216 | 806 |
| 2021 | 756 | 360 |
| 2022 | 1,345 | 735 |
| 2023 | 2,982 | 1,619 |

Both columns come from the same page of the same agency. It says that there was a problem with collecting the data of 2021 to 2025, but it doesn't say which number is right. So we don't know that either.

What do you do with that?

- **Don't repair it in silence.** If you change a number, somebody else can't see that there was a problem. Leave it, and tell everybody.
- **See if it matters.** At least **3,779** reports are missing. That's a lot for those four years. But next to 21 million, it's nothing: your answer stays the same.
- **See which way it goes.** In the past, there were about twice as many people with measles as reports. Today, there are probably fewer than the reports. So the real fall is even larger than the one in your chart.

</details>

## What it means for people

So who was right? Measles did become less deadly before the vaccine. But it didn't go away: until 1968, almost every child got it. The vaccine changed that.

It isn't gone. In 2024, a test confirmed measles for 2,911 people in England alone. The virus is still in the world, and it finds the places where few people are protected.

And remember this for every chart that you'll ever see. A chart can be completely honest, and still answer another question than the one you asked.

## How sure is this?

- **Exact:** the averages, and what you count with them.
- **From real sources:** the reports, the deaths, the babies and the tests. We didn't change any number.
- **Our choice:** the years 1958 to 1967 as "normal". With other years, you get another answer. Try it below.
- **Not final:** the reports of 2021 to 2025.
- **Careful:** a death counts in the year when somebody registered it. Since 2000, some people died because of measles that they had long before, as a child.

**Left out:**

- How many people live in England and Wales. That number went up.
- How many children got the vaccine in each year.
- Scotland and Northern Ireland.

A chart is no proof: a fall after 1968 could have another cause. But the number of ill people didn't go down in the 28 years before. It went down twice: after the first vaccine, and again after MMR. And we know from research that the vaccine works: one dose protects about 93 of every 100 people, and two doses about 97.

## Extra challenges

**Other normal years.** Do step 4 again with 1950 to 1957 as the normal years. Which answer changes the most, the ill people or the deaths? Why?

<details>
<summary>The answer</summary>

The deaths. The answer goes from 4,494 to **8,639**, almost twice as many. The number of ill people only goes from 21.15 to **23.01 million**.

Measles was already getting less deadly in those years, but not less common. So for the deaths, it matters a lot which years you call normal.

</details>

**The lowest year.** In which year were there the fewest reports? Do you believe it?

<details>
<summary>The answer</summary>

In 2021, with 360. In that year, people met few others because of COVID-19, so few people with measles makes sense. But the number itself can't be true: in step 6, you saw that England alone had 756.

</details>

**A year without a death.** When was the first one? How many are there?

<details>
<summary>The answer</summary>

The first one was **1994**. There are seven: 1994, 1996, 2003, 2005, 2010, 2014 and 2015. In all the years from 1940 to 1993, somebody died of measles.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The measles, the deaths and the tests:** UK Health Security Agency, [Measles: historic confirmed cases, notifications and deaths](https://www.gov.uk/government/publications/measles-historic-confirmed-cases-notifications-and-deaths/measles-historic-confirmed-cases-notifications-and-deaths). [What we changed](https://github.com/jquanta/jquanta-health/blob/master/exercises/src/main/resources/data/united-kingdom/ukhsa/SOURCE.md) is next to the files.
- **The babies:** Office for National Statistics, [Birth summary tables](https://www.ons.gov.uk/peoplepopulationandcommunity/birthsdeathsandmarriages/livebirths/datasets/birthsummarytables).
- **The vaccines of 1968 and 1988, and why a test is needed now:** [the Green Book](https://assets.publishing.service.gov.uk/media/69dcf3806b695d635c34dccc/UKHSA_Green_Book_on_Measles_2_4_26.pdf), the book about vaccines for doctors in the United Kingdom.
- **Every two years:** Fine and Clarkson, [Measles in England and Wales](https://doi.org/10.1093/ije/11.1.5) (1982), and [a study of new children at school](https://pmc.ncbi.nlm.nih.gov/articles/PMC4971216).
- **Between 40% and 60%:** Clarkson and Fine, [The efficiency of measles and pertussis notification in England and Wales](https://doi.org/10.1093/ije/14.1.153) (1985).
- **20 million people and 4,500 deaths:** UK Health Security Agency, [a news story](https://www.gov.uk/government/news/measles-outbreaks-continue-with-risk-of-holidays-causing-surge).
- **Who is in the most danger:** [World Health Organization](https://www.who.int/news-room/fact-sheets/detail/measles).

**Next:** [How does an epidemic travel across a country?](../../level-3/1_an_epidemic_on_the_map/an_epidemic_on_the_map.md)
