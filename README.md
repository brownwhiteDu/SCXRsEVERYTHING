# SCXRs Everything (Forge 1.20.1)

Requires Minecraft 1.20.1 and Forge 47.x. Drop `scxrs_everything-1.0.0.jar` into your `mods` folder.

## Progression
1. Mine **Scxrite Ore** (Overworld y -48..48, and common in the Scxr Realm) and smelt Raw Scxrite into Scxrite Ingots.
2. Craft **Scxrite Frames** (2 ingots + 2 obsidian, diagonal, makes 4). Build a frame at least 2 wide x 3 tall inside (like a Nether portal; corners not needed).
3. Craft a **Scxr Spark** (ingot + shockite crystal + flint) and right-click inside the frame.
4. Stand in the portal for 3 seconds. You arrive in the **Scxr Realm** (permanent dusk) with a return portal. Coordinates are 1:1.
5. Mine **Shockite Ore** for Shockite Crystals. The rare **Scxrity Oreity** needs a Scxrite pickaxe or better and drops a **Scxrity Gem**.

## Items
- Scxrite tools and armor.
- **Shock Collar** (headwear): zaps melee attackers, makes you immune to lightning (and gives Strength II + Speed II when struck), constant Speed I.
- **Scxrity Blade**: chain lightning on hit, right-click Static Dash.
- **Voltcrusher Hammer**: stuns on hit, right-click Shockwave Slam.
- **Static Staff**: right-click piercing lightning beam, sneak + right-click calls a real lightning strike.

## Biomes in the Scxr Realm
Neon Plains, Storm Forest, Volt Desert.

## Admin
`/scxr ignite <pos>` lights a portal in a valid frame (op level 2).

## Building from source
JDK 17 required. `./gradlew build` produces `build/libs/scxrs_everything-1.0.0.jar`; `./gradlew runClient` launches a dev client.
