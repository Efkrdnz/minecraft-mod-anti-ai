# Where to look when the guides have no answer

In this order. Do not take an answer from memory: most code in memory is for another version.

1. **The game's own code of this version**, on the user's disk. `python scripts/api.py PORT CLASS [WORD]` prints the methods of a class. The readable source is in `build/moddev/artifacts/` after the first build (a `...-sources.jar` or `...-merged.jar`). How vanilla does the same thing is the best example there is.
2. **NeoForge docs for 1.21.1**: https://docs.neoforged.net/docs/1.21.1/gettingstarted/ . The page without a version in its address is for the newest game.
3. **NeoForge's release posts**, each with the changes for mod authors:
   - https://neoforged.net/news/20.2eventbus-changes/ (30 Oct 2023), https://neoforged.net/news/20.2registry-rework/ (19 Nov 2023)
   - https://neoforged.net/news/20.3capability-rework/ and https://neoforged.net/news/20.3release/ (5 Dec 2023)
   - https://neoforged.net/news/20.4networking-rework/ (31 Dec 2023)
   - https://neoforged.net/news/20.5release/ (23 Apr 2024), https://neoforged.net/news/21.0release/ (13 June 2024)
4. **Primers**, what changed in the game itself from version to version: https://github.com/neoforged/.github/tree/main/primers (1.20.5, 1.20.6, 1.21, 1.21.1), by ChampionAsh5357, CC BY 4.0.
5. **NeoForge source**, branch `1.21.1`: https://github.com/neoforged/NeoForge/tree/1.21.1 . Its `tests/` folder uses nearly every part once.
6. **Forge 1.20.1 docs**, for what the old code meant: https://docs.minecraftforge.net/en/1.20.1/

The rules in `scripts/` were checked against the full method lists of Forge 47.4.0 and NeoForge 21.1.269, made from their jars on 30 Dec 2026.
