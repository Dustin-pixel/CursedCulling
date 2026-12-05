# Cursed Culling

A NeoForge 1.21.1 mod: cursed energy, reinforcement, cursed energy output, Reverse Cursed Technique and curses that haunt villages.

## Getting started

1. Install **JDK 21** and **IntelliJ IDEA** (Community is fine).
2. Unzip this folder and open it in IntelliJ (File → Open → pick the folder). Let the Gradle import finish; the first one downloads Minecraft and NeoForge and takes a while.
3. Run the `runClient` Gradle task (Gradle panel → Tasks → mod development → runClient), or `./gradlew runClient` from a terminal.
4. In-game, `/cursedculling level 15` lets you test late-game powers right away (cheats on).

Build a jar with `./gradlew build`; it lands in `build/libs/`.

## Controls (rebindable under Options → Controls → Cursed Culling)

| Key | Action |
|-----|--------|
| V (hold) | **Channel**: regenerate CE 5× faster, but you're slowed while focusing |
| G | **Reinforcement** toggle: CE flows through your body for attack, armor, speed, jump and fall resistance. Drains CE; scales with level |
| R | **Output**: a short cone burst. Once your max CE reaches 350 (level 10) it fires a 32-block beam; sneak for the burst |
| H (hold) | **Reverse Cursed Technique**: heals you at a CE cost |
| J | **RCT output** (RCT level 5): a beam of positive energy that heals whoever it hits, and annihilates curses and undead |

## Progression

- **Mastery level** rises from mastery XP, which you earn by spending CE, channeling, exorcising curses and absorbing Cursed Remnants (right-click). Each level adds 30 max CE.
- **Grades**: Grade 4 (lv 1), Grade 3 (lv 5), Grade 2 (lv 10), Grade 1 (lv 15), Special Grade (lv 25).
- **RCT** awakens when max CE reaches 500 (level 15). It levels up from HP actually healed:
  - Levels 1–5 heal faster and cost less CE per HP
  - Level 3+ also purges harmful effects
  - Level 5 unlocks RCT output

## Curses

Curses spawn 16–40 blocks from players who are near a village. They're far more common at night and gather in shadow during the day. They come in grades 4 → 1, and higher grades are bigger, tougher and rarer. They hunt players and villagers.

Mundane weapons deal only 20% damage to curses. Full damage comes from cursed energy: output, RCT output, reinforced punches, and any damage type in the tag `cursedculling:exorcising`. Curses drop **Cursed Remnants** when killed by a player.

## Where things are

- `Balance.java`: every number (costs, damage, XP curves, spawn rates). Tune here.
- `energy/`: player data, ability logic, leveling.
- `entity/`: the curse, its grades, the village spawner.
- `api/CursedEnergyAPI.java`: **the stable API for Create: Cursed**. Read and spend CE, grant XP, make cursed-energy damage.
- `client/`: keybinds, HUD, renderer.

Textures are generated placeholders. Replace `assets/cursedculling/textures/...` with your own art; a custom curse model can be made in Blockbench and swapped into `CurseRenderer`.

## Using this from Create: Cursed

Run `./gradlew publishToMavenLocal` here, then in Create: Cursed's `build.gradle`:

```groovy
repositories { mavenLocal() }
dependencies { implementation "com.cursedculling:cursedculling:0.1.0" }
```

and declare `cursedculling` as a required dependency in its `neoforge.mods.toml`. To make Create: Cursed damage exorcise curses, add its damage types to `data/cursedculling/tags/damage_type/exorcising.json` inside Create: Cursed.
