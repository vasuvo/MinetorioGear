# What MinetorioGear changes in Minetorio

MinetorioGear is our own plugin. It changes how Minetorio behaves while the server runs; the author's jar stays
untouched. Minetorio is a paid plugin without public source, so it must not be copied or published.

Before updating Minetorio, run `python tools/fork.py hooks MinetorioGear --jar <new jar>` in the ATDisc workspace. It checks that
everything this plugin reaches into is still there. How it works: `plugins/MODIFYING.md` in the workspace.

## C1: ValhallaMMO gear as an ingredient

- **What:** Assemblers (crude, basic, advanced) and the Crafter accept tools, weapons and bows crafted with ValhallaMMO where a recipe needs the vanilla one. Enchanted, renamed and worn ones aren't accepted, nor are daggers, rapiers and the like.
- **Why:** Minetorio only counts items that equal the vanilla item exactly, and all gear crafted by players has ValhallaMMO's stats on it.
- **Since:** 1.0.0
- **Status:** active
- **When updating:** Check `now take ValhallaMMO gear` in the log, and craft an Auto Miner with a crafted golden pickaxe.

## Updates from the author

| Date | Author's version | Our version | Notes |
| :--- | :--- | :--- | :--- |
| 2026-12-14 | 1.0.5 | 1.0.0 | First version |
