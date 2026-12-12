# PvP Mastery — Minecraft Java Edition 26.3

Learn a kit, rehearse the controls, then fight **Rook** in a private arena. The Fabric coach shows your actual keybinds, explains the next move and tracks your progress in the Academy world. **You control every action.**

## Install and activate

**Fabric — one download**

1. Use Java 25 and [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1 or newer** for **Minecraft Java 26.3**. Use a separate game directory for practice.
2. Download [pvp-mastery-mc26.3-4.0.0.jar](https://github.com/Waldas1981/modidkwhattodo/releases/download/v4.0.0/pvp-mastery-mc26.3-4.0.0.jar). Put the JAR **as-is** in that installation's `mods` folder. The world and required Fabric API modules are inside. Remove any older PvP Warmup JAR first; the mod ID is unchanged.
3. Launch Fabric and click **PvP Mastery** in the top left of the title screen. Click **Install Academy** once. This copies the bundled world into `saves/PvP Mastery Academy` without overwriting an existing folder.
4. Leave **Coach: ON** for feedback. Click it to hide the coaching panel; click **Activate coach** to bring it back. Pick a kit, cycle **Arena**, **Rival**, **Difficulty** and **Style**, then click **Start duel**. **Open Academy** takes you to the lobby instead.

In the Academy press **K** or use **Esc → PvP Mastery** to change kit, restart a fight or return to the lobby. Rebind **Open PvP Mastery** in **Options → Controls**. The switch changes the Fabric overlay, not the world's own chat, action bar or NPC. Its preference is stored in `config/pvp-mastery-coach.txt`.

**Vanilla — optional world-only download**

No Fabric? Extract [pvp-mastery-academy-mc26.3-4.0.0.zip](https://github.com/Waldas1981/modidkwhattodo/releases/download/v4.0.0/pvp-mastery-academy-mc26.3-4.0.0.zip) once under `saves`. Check for `saves/PvP Mastery Academy/level.dat`, then choose **Singleplayer → PvP Mastery Academy**. The same duels, drills and scorekeeping work in vanilla. Open chat and click an arena, a difficulty and a kit, or step onto a labelled side pad. Front gates start lessons. The Fabric menu, overlay and key rehearsals require the JAR.

**Upgrading or troubleshooting:** Install a fresh v4 world, not an older Academy. Keep old worlds if you want to preserve their records. If the installer reports an existing folder, check that the ZIP wasn't extracted twice. Back up any save before moving it. A renamed Academy can still be opened via Singleplayer. Don't copy the data pack into another world: it manages the practice world's inventory, game modes, arena blocks and respawns. Use [release assets](https://github.com/Waldas1981/modidkwhattodo/releases/tag/v4.0.0), not GitHub's source archives or the Gradle wrapper.

## From a first move to a match

**Kit guide → Practise keys** works even before installing the world. Watch four highlighted steps. Enter the mapped keys or click in the guide area. `+` means hold the keys together; `/` means choose either. Release a block before attacking and release a drawn bow to shoot. The guide checks order, not aim or precise timing. A `Bind …` label means an action needs assigning in Controls.

| Kit | Loadout and first focus |
| --- | --- |
| Diamond | Diamond sword, axe and shield. Practise blocking during recovery and attacking on a full meter. |
| Spear | Iron spear and sword. Compare a tap for a jab with a held, sprinting charge. |
| Mace | Wind charges in slot 1, mace in slot 2. Practise the airborne swap and wait for the fall. |
| Crystal | Obsidian, End Crystals, sword and a totem. Try an empty dark tile. Resistance helps but crystals can still hurt you. |
| Axe | Diamond axe, sword and shield. Switch between their different cooldowns. |
| Bow | Bow, 64 arrows and iron sword. Draw, release and move between cover. |
| Netherite | Netherite armour, sword and axe, totem and splash healing in slots 3 and 5. Practise switching back after healing. |
| Freestyle | Open your inventory on gold. Arrange the supplied items, including spare gear, then step off gold to start. The arrangement lasts one match. |

All kits start with three golden apples in slot 4. **Citadel** has wide sight lines, **Grove** has trees and **Forge** has low cover. The arena rebuilds from a clean template on each start. Crystal and Freestyle allow survival building in the sealed room; the other kits use Adventure mode.

Rook is a **real AI player**, not a mob: a second player with a skin and tab-list entry that plays by the same vanilla combat rules as you — no inflated damage or health, diamond armour for diamond armour. Rook jumps, strafes, sprints, times attacks on the cooldown meter, raises a shield, dodges after a hit, eats golden apples, draws the bow in Bow and places crystals in Crystal. Rook also misses: swings whiff, blocks come late and pressure makes the bot careless.

Pick the opponent in the duel menu. **Rookie, Skilled and Master** (the rival rank) set your progression badges and, when left on **Auto**, derive the bot's difficulty. **Difficulty** selects one of seven tunings — Beginner, Easy, Intermediate, Advanced, Expert, Master or Custom — from reaction time and aim error to how often Rook blocks, dodges and misses. **Style** selects one of eleven fighting personalities — Rusher, Defensive, Combo, Strafe, Axe, Sword, Crystal, Bow, Tactical, Unpredictable and Adaptive — each with its own preferred range, strafing and aggression. **Auto** keeps the kit's fitting default. Custom reads individual overrides from `config/pvp-mastery-bot.properties` (`speed`, `reaction`, `accuracy`, `miss`, `block`, `dodge`, `aggression`, `health`); missing keys fall back to Expert.

- Watch the four-second demo, then play at the chime. A match lasts up to **90 seconds**. Defeating Rook wins, dying loses, and running out the clock draws.
- Review the result and coaching tip. The save keeps wins, losses, streak, best streak and the highest tier beaten with each kit. Try the next tier after a win. Changing settings or restarting abandons the current attempt.
- To replay, use **K → Start duel** or the **[Rematch]** chat link. To leave, use **K → Lobby** or **[Leave]**. The chat commands are `/trigger pwa_again` and `/trigger pwa_exit`.

## Technique lessons

Walk onto a front pad. Watch the demo before the chime, then earn three clean reps. The little animated diagram is an example, not a live target tracker. During your turn the keycaps light up when held. Misses cost time; demos, automatic resets and results don't. A missed approach resets the kit, and an idle attempt resets after 16 seconds. In these lessons, **hold Sneak for 1.5 seconds** to leave.

| Pad | Lesson | What counts | Gold for 3 |
| --- | --- | --- | ---: |
| 1 · Lime | Tempo | Track the moving mannequin. Only strong iron sword hits (at least 5.5 damage) score. It speeds up each rep. | 4.50 s |
| 2 · Blue | Spear jab | Tap Attack from the blue band. Keep the iron spear's 2–4.5 block range in mind. A held charge doesn't count. | 5.50 s |
| 3 · Orange | Spear charge | Hold Use through the wind-up and sprint along the runway. The game must register a spear hit, held use and at least two blocks sprinted. | 10.00 s |
| 4 · Purple | Mace drop | Walk off the platform. Land a mace smash while falling, not an ordinary grounded hit. Fall damage is disabled. | 7.00 s |
| 5 · Pink | Wind swap | Use a wind charge at the launch tile, swap to the mace in the air and land a smash in the same attempt. | 10.00 s |
| 6 · Yellow | Circuit | Finish all five sets in order. Restart resets the whole circuit. | 15 reps |

Times are stored in game ticks (20 per second at normal speed). Earn gold at the target time, silver up to 1.5× that time and bronze for finishing. Review the last correction or slowest rep. The lobby recommends unplayed lessons first, then the largest proportional gap to gold, then the circuit.

### Aim drills

**PvP Mastery → Aim drills** on the title screen offers three 20-second rounds with a three-second countdown. Use your Attack binding with the pointer (left click if unbound); Esc cancels. Flick changes targets on a hit, Strafe moves the target, and Tempo has 32 beats 625 ms apart with a ±75 ms window. Results include accuracy, best streak and average hit time or beat offset. These are 2D exercises, not simulations of in-world sensitivity or latency. Their scores last one round.

## Scope and privacy

The coach checks for the Academy's seal and scores, a private integrated server and one player. It is inactive in ordinary worlds, on remote servers and when opened to LAN. The menu requests a lesson lobby or NPC match using the Academy's own selection scores. The mod doesn't aim, click, steer, select items or fight on your behalf. Use a clean installation on servers and check their rules. No mod can guarantee a ban-free experience.

## Build and test

Use JDK 25 and the Gradle wrapper (`gradlew.bat` on Windows). The first build downloads Minecraft and Fabric dependencies. Game tests need a working Vulkan client; CI uses Mesa on Linux.

```sh
./gradlew build        # Unit tests and base mod (no world) in build/libs/
./gradlew academyZip   # Client GameTest, export and standalone ZIP in build/world/
./gradlew masteryJar   # Full one-download JAR in build/release/
./gradlew runClient    # Interactive development client
./gradlew testVanillaWorld testInstalledMod  # Production launch checks
```

`academy/` is the vanilla 26.3 data pack. Test code builds a disposable flat world, strips player state and exports terrain, settings and the pack. It opens a copy for input, lesson, scoring and NPC checks. Neither the generator nor the scripted inputs ship in the mod. Production checks open the standalone ZIP in stock Minecraft and exercise **Install Academy → Start duel** in a fresh Fabric instance with only the bundled JAR and a test observer.

[GitHub Actions](https://github.com/Waldas1981/modidkwhattodo/actions) tests pushes and pull requests. A matching `v*` tag publishes the tested JAR, ZIP and SHA-256 files. Earlier releases: [v2 Academy](https://github.com/Waldas1981/modidkwhattodo/releases/tag/v2.0.0) · [1.21.11 menu drills](https://github.com/Waldas1981/modidkwhattodo/releases/tag/v1.0.0).
