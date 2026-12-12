# PvP Warmup

A **Minecraft Java 1.21.11** practice mod for **Fabric**. Open **PvP Warmup** in the top-left of the title screen. No world, server or account connection is needed by the drills.

## Install

1. Make a separate **practice** installation in the Minecraft Launcher with its own game directory. Install [Fabric Loader](https://fabricmc.net/use/installer/) **0.18.6 or newer** for **1.21.11**. Use Java 21 (the launcher's bundled runtime is fine).
2. Download the `pvp-warmup-mc1.21.11-….jar` asset from [GitHub Releases](https://github.com/Waldas1981/modidkwhattodo/releases/latest). Put the JAR, **not** a source ZIP, in that installation's `mods` folder. The two Fabric API modules it uses are included.
3. Launch the Fabric installation and choose **PvP Warmup**. If the button is missing, check the game version and which installation's `mods` folder you used. This is not a Bedrock, Forge or server mod.

**For multiplayer, switch back to a clean, unmodded installation.** No mod is guaranteed ban-proof. Servers can restrict even client-only mods or loaders. Check their rules before playing.

## Drills

Choose a drill, wait for the three-second countdown, then use the left mouse button for 20 seconds. **Esc** cancels the round or goes back. The results screen shows accuracy, longest streak and average time, with a retry button.

| Drill | What to practise | How it's scored |
| --- | --- | --- |
| Flick | Move quickly between stationary squares. | Hits divided by clicks, plus average time to hit each square. |
| Strafe | Follow a moving square before clicking. | Same scoring, using the last position actually drawn. |
| Tempo | Click anywhere as each block crosses the centre line. | 32 beats, 625 ms apart. Within 75 ms either side counts. Only the first click per beat counts. Skipped beats are misses; average error uses actual clicks only. |

These are **2D mouse drills**, not a simulation of server latency or in-world sensitivity. The mod adds one title-screen button. It has no in-world HUD, player tracking, gameplay automation, packet handlers or background service. Scores stay in memory for the current round only.

## Build and test

Use a JDK 21 and the included Gradle wrapper (`gradlew.bat` on Windows). The first build downloads Minecraft and Fabric dependencies.

```sh
./gradlew build              # Unit tests and remapped mod in build/libs/
./gradlew runClient          # Launch a development client
./gradlew runClientGameTest  # Menu, drill, results and retry smoke test (requires a display)
```

[GitHub Actions](https://github.com/Waldas1981/modidkwhattodo/actions) builds on pushes and pull requests and runs the client test under Xvfb. A `v*` tag publishes the tested JAR and a SHA-256 checksum to GitHub Releases. Release downloads remain available independently of the temporary build artifacts. No constantly running GitHub Actions job is needed: the mod runs only inside Minecraft.
