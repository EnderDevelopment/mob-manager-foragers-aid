# Villager Workers – Minecraft Forge Mod

Villager Workers is a Minecraft Forge mod for Minecraft 1.21.11 that turns villagers into automated resource workers. Using a capture net you can grab villagers, baby villagers and farm animals and carry them around, then assign jobs to villagers with contract items: the miner contract makes them mine stone and ores nearby, the lumberjack contract makes them chop logs, and the farmer contract makes them harvest and replant fully-grown crops. Workers collect their loot in an internal sack and deposit it into chests you mark as deposit points, and hitting a working villager speeds up its work, stacking up to ten times.

## Install

1. Install Minecraft Forge 1.21.11 (loader version 61.2.5 or newer).
2. Copy the built `villagerworkers-1.0.0.jar` into your `.minecraft/mods` folder.
3. Launch the game with the Forge profile.

## Use

1. **Capture a mob:** Craft a Capture Net (6 string in a U shape with a slime ball in the middle of the bottom row). Right-click a villager, baby villager or farm animal (cow, sheep, pig, chicken, goat) to make it ride on you. Right-click a block or the ground to release it. Captured state persists through save/load.
2. **Assign a job:** Craft a Miner, Lumberjack or Farmer Contract (1 paper + 1 iron pickaxe/axe/hoe, paper on top). Right-click a villager with a contract to assign that job. The villager is renamed to show its job.
3. **Mark a deposit chest:** Right-click (or sneak-right-click) a chest while holding a contract. Workers with that job will deposit their loot into the nearest marked chest within 16 blocks. Loot is deposited when the worker's sack holds 16 items or on its next work action; if no chest is in range, the worker keeps its loot until one is marked.
4. **Let them work:** Workers automatically walk to nearby work sites within 12 blocks:
   - Miner: breaks overworld stone and coal/iron/gold/diamond ores (including deepslate variants) and collects the drops.
   - Lumberjack: breaks nearby logs and collects the drops.
   - Farmer: harvests fully-grown crops, resets them to age 0 for regrowth, and collects the drops.
5. **Speed boost:** Hit an assigned worker with no damage intent — each hit increases its work speed by one level, up to 10x (shorter action interval and faster walking). A message shows the current speed level.

Notes: Only villagers can be assigned jobs, and only workers that are not currently captured will work. Capture net usage damages the net item slightly per capture.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/b5756088-fa20-4960-96fc-6b3face399ce?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=b5756088-fa20-4960-96fc-6b3face399ce
