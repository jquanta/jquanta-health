# CoronaWatchNL

- **What:** how many patients with COVID-19 had been in a hospital, for each of the 12 provinces of the Netherlands, on every day from 13 March to 30 April 2020: `admissions.csv`
- **Made by:** [CoronaWatchNL](https://github.com/J535D165/CoronaWatchNL), a group of volunteers around Jonathan de Bruin of Utrecht University. They wrote down the numbers that [RIVM](https://www.rivm.nl/en) published every day. The residents of each province are from [Statistics Netherlands](https://www.cbs.nl) (CBS), in the map files of [cartomap](https://github.com/cartomap/nl)
- **License:** CC0, so you may do anything with it. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** you don't have to, but we do: "RIVM and CoronaWatchNL."
- **From:** [RIVM_NL_provincial.csv](https://github.com/J535D165/CoronaWatchNL/blob/master/data-geo/data-provincial/RIVM_NL_provincial.csv), downloaded on 29 December 2026
- **What we changed:** the program [health.py](../../../../../../../tools/health.py) keeps the patients in a hospital in the first wave, and adds the number of residents.
- **Good to know:** a patient counts in the province where they live, and on the day when RIVM heard about it. That can be some days after they came to the hospital.
