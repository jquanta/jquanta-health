# Why don't you take three pills at once?

**"One pill, three times a day." That's easy to forget. Why not take all three in the morning, and be done with it?**

![Two lines of one day. On the first one, there is a pill at 0, 8 and 16 hours. On the second one, all three pills are at 0 hours. How long do they work?](pills.svg)

Your body gets the same amount of medicine. So what's the difference? You find out with a real medicine, and then you see what happens if you forget a pill.

- **Level:** 1, from about 13 years old
- **Health:** how long a medicine stays in your body, and why a doctor tells you *when* to take it
- **Java:** a power, a loop over a list, and a `while` loop
- **You get:** two real medicines, and a chart

**This is a calculation, and not advice.** Never change how you take a medicine because of a program. Ask a doctor or a pharmacist.

## The science: half, and half again

Amoxicillin is an **antibiotic**: it stops bacteria. If you have an infection of your lungs or your ears, you may get it. Adults often take a pill of 500 milligrams, every 8 hours.

As soon as it's in your blood, your kidneys begin to take it out again. They don't take out the same *amount* every hour, but the same *part*. So the time in which half of it leaves is always the same. That is the **half-life**.

For amoxicillin, the half-life is **61.3 minutes**. After about an hour, you have half. After two hours, a quarter.

**Guess first:** you take three pills at once. How long do they work, compared with one pill: **just as long**, **one and a half times as long** or **three times as long**?

## Step 1: one pill

Open `exercises/src/main/java/jquanta/health/exercises/level1/ThreePillsAtOnce.java`. [`Medicine.AMOXICILLIN`](https://github.com/jquanta/jquanta-health/blob/master/lib/src/main/java/jquanta/health/medicines/Medicine.java#L22-L23) knows its `dose()`, so what is in one pill, and its `halfLife()`.

1. Finish the method `left`. How much is left of an amount, after some time?
2. How much is left after 1, 2, 3 and so on, up to 8 hours?

<details>
<summary>Hint</summary>

How many half-lives fit in the time? After 2 of them, you have ½ × ½ of it. That is `Math.pow(0.5, 2)`. It also works in between.

```java
double halvings = time.divide(medicine.halfLife()).si;
return start.scaleBy(Math.pow(0.5, halvings));
```

</details>

<details>
<summary>The answer</summary>

| After | Left |
|---|---|
| 0 hours | 500 mg |
| 1 hour | 254 mg |
| 2 hours | 129 mg |
| 3 hours | 65 mg |
| 4 hours | 33 mg |
| 8 hours | 2 mg |

When you take the next pill, the last one is as good as gone.

</details>

**Check yourself.** There are tests for your methods in `exercises/src/test/java/jquanta/health/exercises/level1/ThreePillsAtOnceTest.java`. Remove the line with `@Disabled` above a test to switch it on.

## Step 2: all pills together

If you take more pills, you add up what is left of each of them.

1. Finish the method `inBody`. The list `pills` has the time of every pill. Be careful: a pill that you take later doesn't count yet!
2. Draw both plans, for two days:

```java
chart("Three pills a day, or all at once", 48,
        new Plan("Every 8 hours", pill, everyHours(8, 6)),
        new Plan("Three at once", pill, atOnce())).show();
```

<details>
<summary>Hint</summary>

Go over all pills. `pill.le(now)` is true if you have taken it already. Then `now.subtract(pill)` is how long ago that was.

</details>

<details>
<summary>What the chart should look like</summary>

![A chart of two days. One line has six peaks of 500 milligrams. The other has two peaks of 1,500 milligrams, and is at zero for most of the day](pill_chart.png)

</details>

## Step 3: how long does it work?

Bacteria don't care how high the peak is. They stop growing as long as there is **enough** medicine, and after that, they go on. We choose 62.5 milligrams as "enough". That's one eighth of a pill.

1. Finish the method `workingTime`. Start at 0, and add a minute, as long as there is enough left.
2. How long does one pill work? And two, three and eight at once? Try `pill.dose().scaleBy(3)`.

<details>
<summary>Hint</summary>

```java
Duration time = Duration.ZERO;
while (left(medicine, start, time).ge(ENOUGH)) {
    time = time.add(MINUTE);
}
return time;
```

`ge` means "greater than or equal to".

</details>

<details>
<summary>The answer</summary>

| At once | It works for |
|---|---|
| 1 pill | 3 h 4 min |
| 2 pills | 4 h 6 min |
| 3 pills | 4 h 42 min |
| 8 pills | 6 h 8 min |

So three pills don't work three times as long, but only **one and a half times as long**.

Do you see why? Two pills at once give you **one half-life more**. After 61 minutes, half of it is gone, and you are back at one pill. So for every extra hour, you need twice as many pills!

</details>

And a high peak isn't free. With more medicine in your blood, you can get more side effects: things that a medicine does and that you don't want.

## Step 4: which part of the day?

Finish the method `workingPart`: in which part of the time is there enough? Look once in every minute, and count. Compare one pill every 8 hours for a week (`everyHours(8, 21)`, 168 hours) with three pills at once for two days (`atOnce()`, 48 hours).

<details>
<summary>The answer</summary>

| Plan | Enough |
|---|---|
| Every 8 hours | **39%** of the time |
| Three at once | **20%** of the time |

It's the same amount of medicine, but it works only half as long.

</details>

So 39% can be enough to get better. The bacteria don't get the time to recover, and your body fights them as well. For this kind of antibiotic, doctors really look at the *time* with enough medicine, and not at the peak.

## Step 5: one pill a day

But some people get an antibiotic that they take only once a day, for three days. How is that possible?

[`Medicine.AZITHROMYCIN`](https://github.com/jquanta/jquanta-health/blob/master/lib/src/main/java/jquanta/health/medicines/Medicine.java#L26-L27) is another antibiotic. Its half-life isn't one hour, but **68 hours**.

1. Take one pill a day, for three days: `everyHours(24, 3)`. How much is in your body after 0, 1, 2, 3 and 7 days?
2. Draw it for 14 days, so 336 hours.

<details>
<summary>What the chart should look like</summary>

![A chart of two weeks. It goes up in three steps to 1,200 milligrams, and comes down slowly. After two weeks, there is still a bit left](slow_chart.png)

</details>

<details>
<summary>The answer</summary>

| Day | In your body |
|---|---|
| 0 | 500 mg |
| 1 | 891 mg |
| 2 | 1,198 mg |
| 3 | 938 mg |
| 7 | 353 mg |
| 14 | 64 mg |

The pills pile up, because the last one is still there when you take the next one. You stop after three days, but your body doesn't. A week later, there is still more than half a pill.

</details>

## Step 6: you forgot one!

You take the first pill at 0 hours, and the second one at 8 hours. The third one, at 16 hours, you forget. The fourth is at 24 hours.

1. How much amoxicillin is in your body at 17 hours, with and without the third pill?
2. In which part of the first 24 hours is there enough?
3. Now azithromycin: a pill at 0, 24 and 48 hours. You forget the second one. How much do you have at 25 hours, with and without it?

<details>
<summary>Hint</summary>

Make your own list: `List.of(hours(0), hours(8), hours(24))`.

</details>

<details>
<summary>The answer</summary>

1. **255 mg** with it, and **1.1 mg** without it. There is nothing left.
2. **38%** with it, and **26%** without it.
3. **882 mg** with it, and **388 mg** without it. That's less, but far from nothing.

The faster a medicine leaves your body, the worse it is to forget it.

</details>

## What it means for people

So "three times a day" means: spread over the day. The people who make a medicine look for a good half-life. If it's too short, you must take a pill all the time. If it's too long, it stays in your body for days, even if it makes you ill.

And bacteria that survive too little medicine can become a problem for everybody. Read about that in [How do bacteria beat an antibiotic?](../../level-3/2_bacteria_that_beat_a_drug/bacteria_that_beat_a_drug.md)

## How sure is this?

Remember: this is a calculation, and not advice.

- **Exact:** how much is left after some time, if you know the half-life. And twice as much medicine always gives you one half-life more.
- **From real sources:** the half-lives, and how adults usually take these two medicines.
- **Our choice:** 62.5 milligrams as "enough". In real life, it's different for every kind of bacterium, and doctors measure it in the blood and not in the whole body.

**Left out:**

- The way into your blood. A pill needs one or two hours for that, and not all of it gets there. So the real peak is lower, later and rounder.
- The place in your body. Azithromycin hides in your cells, so there is much less of it in your blood than you would think.
- The differences between people. Small children, old people and people with ill kidneys have other half-lives. That's why they get another dose.

So for a real patient, the hours and minutes are different. What you can trust is the difference between the two plans.

## Extra challenges

**Every 6 hours.** Take 28 pills in a week instead of 21. In which part of the time is there enough?

<details>
<summary>The answer</summary>

**52%** of the time, instead of 39%. One pill works for about 3 hours, and now you take it every 6 hours.

</details>

**Slow kidneys.** Suppose that somebody's kidneys work half as fast. How long does one pill of amoxicillin work?

<details>
<summary>The answer</summary>

6 hours and 8 minutes, twice as long. That is the same as with eight pills at once!

</details>

**Coffee at night.** Caffeine also has a half-life. When should you drink your last cup? Find out in [Is your coffee still awake when you go to bed?](https://jquanta.dev/biology/docs/caffeine_at_night.html), in JQuanta Biology.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Amoxicillin:** the [half-life of 61.3 minutes, and when the peak comes](https://www.wikidoc.org/index.php/Amoxicillin_clinical_pharmacology), and [500 mg every 8 hours](https://www.drugs.com/dosage/amoxicillin.html).
- **Azithromycin:** the [half-life of 68 hours](https://www.wikidoc.org/index.php/Azithromycin_clinical_pharmacology), and [500 mg a day for 3 days](https://www.drugs.com/dosage/azithromycin.html).
- **Time matters, and not the peak:** [The pharmacodynamics of beta-lactams](https://pubmed.ncbi.nlm.nih.gov/9675443/) (1998).

**Next:** [How does measles go through a school?](../../level-2/1_measles_at_school/measles_at_school.md), about an illness that jumps from one student to the next.
