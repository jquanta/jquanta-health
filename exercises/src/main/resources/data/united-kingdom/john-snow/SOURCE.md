# John Snow's map

- **What:** 250 addresses in Soho, London, where 489 people died of cholera in 1854, `deaths.csv`, eight pumps, `pumps.csv`, and how many people fell ill and died on every day, `days.csv`
- **Made by:** John Snow, a doctor, who went from door to door. In 2013, Robin Wilson, a scientist in England, [put the map on the computer](https://blog.rtwilson.com/john-snows-cholera-data-in-more-formats/). The R package [mdsr](https://github.com/mdsr-book/mdsr) of Benjamin Baumer, Daniel Kaplan and Nicholas Horton has these places
- **License:** CC0 for the package mdsr, so you may do anything with it. The full text is in [LICENSE.md](LICENSE.md). The table with the days is from 1855, so nobody owns it anymore
- **How to thank them:** you don't have to, but we do: "John Snow, Robin Wilson and mdsr."
- **From:** [CholeraDeaths.rda and CholeraPumps.rda](https://github.com/mdsr-book/mdsr/tree/master/data), downloaded on 29 December 2026, and Table I in John Snow's book [On the Mode of Communication of Cholera](https://www.gutenberg.org/ebooks/72894), second edition, 1855
- **What we changed:** the program [health.py](../../../../../../../tools/health.py) turns the British grid into latitude and longitude, and adds the names of the pumps. We typed the table of the days ourselves.
- **Good to know:** in the table, Snow counts 616 people who died, and of 45 of them he didn't know when they fell ill. On the map, there are 489 people. He couldn't find the address of everybody, and some died in a hospital.
