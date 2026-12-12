# PvP Warmup Academy — Java Edition 26.3

An offline training world and an optional Fabric coach. **You play every move.** The coach shows a short animated example, reads your current Controls bindings and gives you the next action. The world supplies the practice kit, runs the challenges and saves your times.

## Install

Use a separate Minecraft **26.3** installation and game directory for practice. The [Releases page](https://github.com/Waldas1981/modidkwhattodo/releases) hosts both downloads. Use the release **assets**, not GitHub's source-code links.

| File | Where to put it |
| --- | --- |
| `pvp-warmup-academy-mc26.3-2.0.0.zip` | Extract **once** into `saves`. Check for `saves/PvP Warmup Academy/level.dat`. The world and its built-in data pack work without the JAR. |
| `pvp-warmup-mc26.3-2.0.0.jar` | Put the JAR **as-is** in `mods` for [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1 or newer** on 26.3. Java 25; the Fabric API modules used by the mod are included. |

Launch **Singleplayer → PvP Warmup Academy**. No command blocks, cheats, external server or extra resource pack are needed. To start over, extract another fresh copy under a different folder name; don't overwrite a save you want to keep. Don't install the Academy data pack in other worlds. It manages the practice world's hotbar, mannequins and respawns.

The JAR alone also works: **PvP Warmup** at the top left of the title screen opens the three mouse-and-timing warmups. The old [1.21.11 release](https://github.com/Waldas1981/modidkwhattodo/releases/tag/v1.0.0) is menu-only and isn't compatible with the Academy.

## First session

1. Walk onto a coloured pad. Watch the four steps, select the indicated slot, then start at the chime. The small animated diagram is an example, **not** a live target tracker. During a rep the keycaps light up when held. A `Bind …` label means that action needs assigning in **Options → Controls**.
2. Get three clean reps. Wrong inputs don't earn points. The clock runs during missed attempts, not during the demo, automatic resets or results. A missed approach resets the kit; an idle attempt restarts after 16 seconds. **Hold Sneak for 1.5 seconds** to return, or use the chat links **[Restart]** / **[Lobby]** (`/trigger pwa_again` / `/trigger pwa_exit`).
3. Try each lesson once, then repeat the one recommended in the lobby. The coach picks unplayed lanes first, then the largest gap to the gold time relative to that lane's target. Try the yellow circuit when you're ready. These are practice goals, not a guarantee about multiplayer performance.

| Pad | Lesson | What counts | Gold for 3 |
| --- | --- | --- | ---: |
| 1 · Lime | Tempo | Track the shifting mannequin and wait for the iron sword meter to refill. Only strong hits (at least 5.5 damage) score. The target speeds up each rep. | 4.50 s |
| 2 · Blue | Spear jab | Tap **Attack** with the iron spear from the blue band. Keep Minecraft's 2–4.5 block range in mind. A held charge doesn't count. | 5.50 s |
| 3 · Orange | Spear charge | Hold **Use** through the wind-up, then sprint along the runway. The game must register a spear hit, held use and at least two blocks sprinted. | 10.00 s |
| 4 · Purple | Mace drop | Walk off the platform. Land a Minecraft mace smash while falling, not an ordinary grounded hit. Fall damage is disabled here. | 7.00 s |
| 5 · Pink | Wind swap | Use a wind charge at the launch tile, swap to your second hotbar slot in the air, then land a mace smash. Both actions are required in the same attempt. | 10.00 s |
| 6 · Yellow | Circuit | Finish all five sets in order. Restart resets the **whole** circuit. | 15 reps |

Personal bests live in the save, in game ticks (20 ticks per second at normal speed). The HUD awards gold at the target time, silver up to 1.5× that time and bronze for finishing. It shows the last correction or the slowest rep after each set. For a short warmup, play a set slowly, fix the most common mistake, then repeat for time.

### Title-screen drills

Each drill has a three-second countdown and a 20-second round. Use your **Attack** binding with the pointer (left click if unbound); **Esc** cancels. Flick changes target after every hit, Strafe moves it continuously, and Tempo has 32 beats spaced 625 ms apart with a ±75 ms window. Results include accuracy, longest streak, average hit time or beat offset, and a practice tip. These 2D drills don't simulate world sensitivity or server latency. Their scores last for one round.

## Multiplayer and privacy

**Use a clean, unmodded installation on servers. No mod is guaranteed ban-proof.** Check the server's rules. The coach requires the Academy seal and scores, a private integrated server and a single player. It is inactive in other worlds, on remote servers and when opened to LAN. The mod doesn't press keys, steer, select items, send gameplay packets or run a background service. GitHub hosts the downloads; the game runs on your computer.

## Build and test

Use JDK 25 and the Gradle wrapper (`gradlew.bat` on Windows). The first run downloads Minecraft and Fabric dependencies.

```sh
./gradlew build       # Unit tests and installable JAR in build/libs/
./gradlew academyZip  # Client GameTest, world export and ZIP in build/world/
./gradlew runClient   # Interactive development client
./gradlew testVanillaWorld testInstalledMod  # Clean-install launch tests
```

`academy/` contains the vanilla 26.3 data pack. Only the test source set builds the arena in a disposable superflat world. The exporter keeps world settings and terrain, removes player state, adds the pack and opens a **copy** of the export for tests. The generator and automated inputs do not ship in the mod. Two more launches open the ZIP in stock Minecraft and with the packaged JAR plus a tiny test-only observer, without a separate Fabric API installation.

[GitHub Actions](https://github.com/Waldas1981/modidkwhattodo/actions) builds and tests on pushes and pull requests. A matching `v*` tag publishes the two assets and SHA-256 checksums to GitHub Releases. Release downloads don't expire with the temporary Actions artifacts.
