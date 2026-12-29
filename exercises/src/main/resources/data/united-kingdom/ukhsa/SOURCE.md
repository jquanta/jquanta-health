# UK Health Security Agency (UKHSA)

- **What:** the measles that doctors reported in England and Wales, and the people who died of it, for every year from 1940 to 2025: `measles_england_wales.csv`. And for England only, how many of the reports a laboratory confirmed, from 2012 to 2025: `measles_tests_england.csv`
- **Made by:** the [UK Health Security Agency](https://www.gov.uk/government/organisations/uk-health-security-agency). The deaths were counted by the [Office for National Statistics](https://www.ons.gov.uk)
- **License:** Open Government Licence v3.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Contains public sector information licensed under the Open Government Licence v3.0. Source: UK Health Security Agency."
- **From:** the page [Measles: historic confirmed cases, notifications and deaths](https://www.gov.uk/government/publications/measles-historic-confirmed-cases-notifications-and-deaths/measles-historic-confirmed-cases-notifications-and-deaths), as it was after the update of 6 October 2026, downloaded on 29 December 2026
- **What we changed:** the program [measles.py](../../../../../../../tools/measles.py) turns three tables of the page into two files. We left out 2026, because that year wasn't finished. We also left out the ages, the regions, and the descriptions of single deaths, because those are about one person. We didn't correct any number.
- **Good to know:**
  - A report is what a doctor thought. Before 1994, there was usually no test. In 2012 to 2025, a laboratory confirmed 10,453 of the 46,554 reports in England.
  - Not everybody goes to a doctor, and not every doctor reports it.
  - A death counts in the year when it was registered, if measles was the cause or one of the causes. Some people die many years after they had measles.
  - The reports of 2021 to 2025 are a provisional estimate, because of a problem with collecting the data.
  - Something is wrong in 2019, 2021, 2022 and 2023: England alone has more reports than England and Wales together. The page doesn't say why, and we don't know which of the two is right.
