# MinetorioGear

A small Paper plugin that makes Minetorio's assemblers and crafters accept tools and weapons crafted
with [ValhallaMMO](https://github.com/Athlaeos/ValhallaMMO).

Minetorio only counts an ingredient if it equals the vanilla item exactly. ValhallaMMO puts stats on every
crafted tool, so a crafted golden pickaxe never counted for an Auto Miner.

Twice a second the plugin looks at each crafting machine with such a tool in it. Once everything else for
the selected recipe is there, it swaps the tool for the plain one inside the machine, and Minetorio uses it up the next
time it runs. Until then the tool stays as it is and can be taken out again. If there are several, the lowest
quality goes first.

**Not accepted:**
- enchanted, renamed or worn tools (Minetorio refuses those in vanilla too)
- ValhallaMMO's extra weapons, such as daggers and rapiers, which are golden swords underneath

Chestplates for the Modular Power Armor were always accepted and keep their stats; Minetorio does that itself.

No config and no commands. Needs Minetorio 1.0.5 and Paper 26.3. It contains no Minetorio code: it
reaches it by reflection. Build: `./gradlew build`.
