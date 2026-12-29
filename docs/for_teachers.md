# For teachers: choose a health exercise

**Nine exercises in which students answer a question about illness, hospitals and medicines, with real data and a program of their own. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different here](#what-is-different-here) · [What it builds on](#what-it-builds-on) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. That program is almost finished. After that, do Which pump made these people ill?: most methods are one loop.
- **They know some Java:** choose what fits your lesson. Level 2 and 3 don't need level 1.

**The maths:** level 1 needs percentages, distances, and halving again and again. Level 2 needs averages, percentages and chance. Level 3 needs growth in small steps, and very small chances. Java does the hard parts.

## What is different here

**It is about groups, not about one patient.** A doctor asks what somebody has. These exercises ask where people fall ill, when, and what you can do for all of them. That is called public health.

**It can come close.** Students may have lost somebody in the COVID-19 epidemic, or take a medicine every day. Tell them before you start what an exercise is about. In Which pump made these people ill?, a baby dies on the page. Did the vaccine stop the measles? counts people who died of measles. Families think differently about vaccinations: keep to the numbers, and don't ask what a student or their family did.

**It is not advice.** The page about medicines says so at the top. If a student asks about their own medicine, send them to a doctor or a pharmacist.

**A model is not an opinion.** The exercises show what a measure does to a virus. If it's worth what it costs is a question for a discussion, and the pages keep the two apart.

**The data are real.** The deaths of 1854, the measles since 1940, the hospitals of 2026 and the patients of 2020 are in the download, and they don't change: everybody gets the same answers, also next year. [The table on GitHub](https://github.com/jquanta/jquanta-health#real-data) shows who made them, and what you may do with them. Only the streets under the maps need internet.

## What it builds on

Public health isn't on its own. It takes ideas from several subjects and puts them to work for people, so it lies on top of them: see [the three tiers](https://jquanta.dev/docs/architecture.html#three-tiers). Students don't have to do those subjects first. Every exercise explains what it needs. But if an idea is new, this is where to practice it.

| Subject | The ideas that you need | Where |
|---|---|---|
| [Biology](https://jquanta.dev/biology/) | Bacteria and viruses, growth, natural selection. Start with [A billion bacteria](https://jquanta.dev/biology/docs/a_billion_bacteria.html) | How does measles go through a school?, Did the vaccine stop the measles?, How do bacteria beat an antibiotic? |
| [Geography](https://jquanta.dev/geography/) | Maps, where people live, the way around the water. Start with [The long way around Africa](https://jquanta.dev/geography/exercises/docs/level-1/1_around_africa/around_africa.html) | Which pump made these people ill?, the ambulance stations, intensive care, the epidemic on the map |
| [Maths](https://jquanta.dev/maths/) | Percentages, chance, averages, half and half again | All nine exercises |
| [Physics](https://jquanta.dev/physics/) | Speed, and mass | The ambulance stations, intensive care, Why don't you take three pills at once? |

## What it covers

The topics below come back in biology, geography and maths. An exercise shows one part of a topic, and doesn't replace a chapter.

| Topic | Exercises | In the library |
|---|---|---|
| Finding the source of an illness | [Which pump made these people ill?](../exercises/docs/level-1/1_which_pump/which_pump.md) | `CholeraAddress`, `OutbreakDay` |
| Clean water | [Which pump made these people ill?](../exercises/docs/level-1/1_which_pump/which_pump.md) |  |
| Vaccination and herd immunity | [How does measles go through a school?](../exercises/docs/level-2/1_measles_at_school/measles_at_school.md), [Did the vaccine stop the measles?](../exercises/docs/level-2/5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.md) | `MeaslesYear` |
| Can you trust these numbers? | [Did the vaccine stop the measles?](../exercises/docs/level-2/5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.md) |  |
| Epidemics, and what stops them | [What does flattening the curve change?](../exercises/docs/level-2/2_flatten_the_curve/flatten_the_curve.md), [How does an epidemic travel across a country?](../exercises/docs/level-3/1_an_epidemic_on_the_map/an_epidemic_on_the_map.md) | `SirState`, `District`, `Admissions` |
| Medicines in your body | [Why don't you take three pills at once?](../exercises/docs/level-1/2_three_pills_at_once/three_pills_at_once.md) | `Medicine` |
| Antibiotics and resistance | [How do bacteria beat an antibiotic?](../exercises/docs/level-3/2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.md) |  |
| How far people are from help | [Where do you put five ambulance stations?](../exercises/docs/level-2/3_ambulance_stations/ambulance_stations.md), [How far is the nearest intensive care?](../exercises/docs/level-2/4_the_nearest_icu/the_nearest_icu.md) | `Region`, `PopulationCell`, `ServicePoint` |
| **Not yet** | Food, smoking, sports and other causes of long-term illness, mental health, how a new medicine is tested |  |

**In other subjects:** [Is the test right?](https://jquanta.dev/maths/exercises/docs/level-2/3_is_the_test_right/is_the_test_right.html) in maths, about a medical test that is often wrong, and [Is your coffee still awake when you go to bed?](https://jquanta.dev/biology/docs/caffeine_at_night.html) in biology, about caffeine in your body.

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question.

### Level 1: from about 13 years old

| Exercise | Health | Java | Stop after |
|---|---|---|---|
| [1. Which pump made these people ill?](../exercises/docs/level-1/1_which_pump/which_pump.md) | Cholera, a map as evidence, clean water | Loops that count, finding the smallest, dates | Step 3 |
| [2. Why don't you take three pills at once?](../exercises/docs/level-1/2_three_pills_at_once/three_pills_at_once.md) | Half-life, and why the time of a pill matters | A power, a loop over a list, a `while` loop | Step 4 |

### Level 2: from about 15 years old

| Exercise | Health | Java | Stop after |
|---|---|---|---|
| [1. How does measles go through a school?](../exercises/docs/level-2/1_measles_at_school/measles_at_school.md) | Contagion, vaccination, herd immunity | An `enum`, an array, a simulation with chance | Step 3 |
| [2. What does flattening the curve change?](../exercises/docs/level-2/2_flatten_the_curve/flatten_the_curve.md) | Epidemics, contacts, intensive care | A `record`, a list, a function as a parameter, a chart | Step 3 |
| [3. Where do you put five ambulance stations?](../exercises/docs/level-2/3_ambulance_stations/ambulance_stations.md) | Where people live, distance to help, water in the way | A method that takes a method, searching for the best, averages | Step 3 |
| [4. How far is the nearest intensive care?](../exercises/docs/level-2/4_the_nearest_icu/the_nearest_icu.md) | The area of a hospital, and what happens if it's full | A `Map`, streams or loops, sorting | Step 3 |
| [5. Did the vaccine stop the measles?](../exercises/docs/level-2/5_did_the_vaccine_stop_measles/did_the_vaccine_stop_measles.md) | Vaccination, cases and deaths, what a report is worth | Records, loops over a list, a function as a parameter, charts | Step 4 |

### Level 3: from about 17 years old

| Exercise | Health | Java | Stop after |
|---|---|---|---|
| [1. How does an epidemic travel across a country?](../exercises/docs/level-3/1_an_epidemic_on_the_map/an_epidemic_on_the_map.md) | Travelers, measures, a model next to real patients | Arrays of records, a function as a parameter, a map with a slider | Step 4 |
| [2. How do bacteria beat an antibiotic?](../exercises/docs/level-3/2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.md) | Mutations, selection, resistance to antibiotics | A `record`, an `enum` with a value, a simulation with rare events, a chart | Step 3 |

**Do these first:** it helps to do

- How does measles go through a school? before What does flattening the curve change?, and that one before How does an epidemic travel across a country?
- How does measles go through a school? before Did the vaccine stop the measles?
- Where do you put five ambulance stations? before How far is the nearest intensive care?
- A billion bacteria, in JQuanta Biology, before How do bacteria beat an antibiotic?

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Which pump made these people ill? | Everybody puts a dot on a map of the town, where they live, and writes down their nearest supermarket. Can the class see which area belongs to which one? | A printed map, stickers |
| Why don't you take three pills at once? | Fill a glass with water and food coloring. Take out half, fill it up with clean water, and do it again. After how many times can't you see the color anymore? | Glasses, food coloring |
| How does measles go through a school? | Play it with cards: everybody who is sick shows their card to three others. Who has a card that says immune? | A card for every student |
| What does flattening the curve change? | Everybody writes a number on a card. One student is contagious for one round, and draws two numbers: those are contagious in the next round, if they were not before. Count them in each round, and draw the curve. Then do it again, and roll a die for every number: it only counts with 4, 5 or 6 | Cards, a die |
| How do bacteria beat an antibiotic? | Put 100 light beans and 2 dark ones in a bowl. Each round, take away half of the light ones, and double the dark ones. After how many rounds are most of them dark? | 100 light and 100 dark beans |
| Where do you put five ambulance stations? | Choose two places in school for the first aid kit. Walk, and measure who is the farthest away | A map of the school, a stopwatch |
| Did the vaccine stop the measles? | Everybody writes on a card, without a name, how often they had a cold last winter, and how often they went to a doctor for it. If you only ask the doctors, how many colds do you miss? | Cards |
| How far is the nearest intensive care? | Measure the way from school to the nearest hospital, on a map with a ruler, and then with a route planner. How many times longer is it? | A map, a ruler |

**Take care:** use food coloring, and never a real medicine. Illness is private: with the cards about colds, students may also write down a number that they made up.

## Questions to discuss

**Guess, and then be surprised**

- **Why don't you take three pills at once?, step 3:** why does doubling the dose give you only one hour more?
- **How does an epidemic travel across a country?, step 4:** closing the roads doesn't save anybody from the virus. Why do many people think that it does?
- **How far is the nearest intensive care?, step 4:** the hospital with nearly the fewest people is the one that you can miss the least. How is that possible?
- **How do bacteria beat an antibiotic?, step 1:** the resistant bacteria are there before the drug. So why do people say that the drug *makes* bacteria resistant?

**Can you trust the numbers?**

- **Which pump made these people ill?, step 6:** almost every book says that the handle of the pump stopped the cholera. What do the numbers say? Why do people still tell it like that?
- **How does measles go through a school?, step 6:** most of the ill students had been vaccinated. How can you use that to mislead people?
- **How does an epidemic travel across a country?, step 5:** the model is right about the order, and wrong about the height. Is it a good model?
- **Did the vaccine stop the measles?, step 3:** both charts are honest, but they tell different stories. When you see a chart in the news, how do you find out what it doesn't show?
- **Did the vaccine stop the measles?, step 6:** a government agency publishes numbers that can't be true. Do you still trust the other ones? What would you do if you worked there?
- **How does measles go through a school?, step 5:** in many countries, fewer than 95% are vaccinated. Why can it take years before there is an outbreak?

**What would you choose?**

- **Where do you put five ambulance stations?, step 6:** three plans, and each one wins at its own game. Which one is fair? Who should decide?
- **How far is the nearest intensive care?:** many small hospitals, or a few large ones that are better at rare illnesses?
- **What does flattening the curve change?, step 3:** with 25% fewer contacts, the peak is 40% lower, but only 17% fewer people get infected. Is that worth it? What does it depend on?
- **What does flattening the curve change?, step 4:** on the day when people should start, almost nobody is in the hospital yet. How would you convince them?
- **What does flattening the curve change?, what really happened:** the program counts beds, but not what closing a school does to students. What else would you want to count before you decide?
- **How do bacteria beat an antibiotic?, step 5:** for one patient, an antibiotic can be useful, and for everybody together, it's better to use fewer. Who should decide?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-health/tree/solutions/exercises/src/main/java/jquanta/health/exercises), in a folder for each level, [see their tests](https://github.com/jquanta/jquanta-health/tree/solutions/exercises/src/test/java/jquanta/health/exercises), or [download everything](https://github.com/jquanta/jquanta-health/archive/refs/heads/solutions.zip) to run them yourself.

**Tests for students:** the exercises that begin with methods to fill in come with tests, which students switch on themselves. In How does measles go through a school?, What does flattening the curve change? and How do bacteria beat an antibiotic?, students design the program on their own. The tests for those are on the branch `solutions`.
