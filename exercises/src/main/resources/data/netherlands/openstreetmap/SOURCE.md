# OpenStreetMap

- **What:** the villages and towns of Zeeland, `villages_zeeland.csv`, four ways over the water in Zeeland, `bridges_zeeland.csv`, and twelve in the whole country, `crossings.csv`
- **Made by:** the contributors of [OpenStreetMap](https://www.openstreetmap.org), a map of the world that everybody can help to make
- **License:** Open Database License (ODbL) 1.0. The full text is in [LICENSE.md](LICENSE.md)
- **How to thank them:** "© OpenStreetMap contributors", with a link to [openstreetmap.org/copyright](https://www.openstreetmap.org/copyright)
- **From:** the [Overpass API](https://overpass-api.de), a program that answers questions about the map, on 26 December 2026
- **What we changed:** the program [villages.py](../../../../../../../tools/villages.py) keeps the villages and towns that lie on a square of our map of Zeeland. We wrote down the ends of the ways over the water ourselves, on the closest land.
- **Good to know:** two names are there twice, Driewegen and Serooskerke, because Zeeland has two villages with each of these names. The real roads over the water have bends. Ours are straight lines. Smaller bridges are not in the file: a river that is narrower than a square doesn't stop anybody on our map. So we have too few bridges over wide water, and too many over the rivers.
