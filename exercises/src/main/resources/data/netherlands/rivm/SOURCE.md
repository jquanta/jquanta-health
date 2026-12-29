# National Institute for Public Health and the Environment (RIVM)

- **What:** the 76 places in the Netherlands with an emergency department that is open day and night, in 2026: `hospitals.csv`
- **Made by:** [RIVM](https://www.rivm.nl/en), the Dutch institute for public health. The places of the postcodes were made by [GeoNames](https://www.geonames.org)
- **License:** RIVM gives this list on its website as [open data](https://www.vzinfo.nl), without the name of a license. The postcodes of GeoNames are CC BY 4.0. Read more in [LICENSE.md](LICENSE.md)
- **How to thank them:** "Source: RIVM, and GeoNames for the places."
- **From:** the file [Locaties-SEH-AV-2026-RIVM.xlsx](https://www.vzinfo.nl/sites/default/files/2026-07/Locaties-SEH-AV-2026-RIVM.xlsx) on VZinfo.nl, a website of RIVM, downloaded on 29 December 2026
- **What we changed:** the program [health.py](../../../../../../../tools/health.py) keeps the hospitals that are open day and night. It puts every one in the middle of the area with the same four digits in its postcode, and makes some names clearer.
- **Good to know:** the place can be a kilometer or so from the real building. There is no free list of the hospitals with intensive care. That is why the exercise uses this one: an emergency department that is open at night can nearly always reach intensive care in the same building.
