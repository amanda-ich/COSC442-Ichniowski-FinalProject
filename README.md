# The Halls of 7800

A retro, turn-based dungeon adventure set in the Halls beneath Towson University's YR 7800
building. Explore ten procedurally generated floors, fight bugs, broken machines and stranger things, help the residents
of the Atrium, and bring the Diploma of Ascendance back to the surface.

*By Claude & Josh Dehlinger.*

See [HOW_TO_PLAY.md](HOW_TO_PLAY.md) for the story, controls and game rules.

The generated Java API reference is available at [docs/index.html](docs/index.html).

## Requirements

- JDK 17 or newer (JDK 21 works). `java -version` should work in a new terminal; on Windows, make
  sure `JAVA_HOME` is set or Java is on the `PATH`.
- Nothing else. The Maven Wrapper downloads Maven, and Maven downloads JavaFX for your platform.

Clone into a short path without spaces (for example `C:\dev\` on Windows), not a OneDrive folder.

## Build, test and run

macOS / Linux:

```bash
./mvnw clean compile                # build
./mvnw test                         # run the unit tests
./mvnw test -Dtest=ClassName#method # run a single test
./mvnw javafx:run                   # play
./mvnw javafx:run -Dseed=42         # play a specific dungeon (numbers or words, e.g. -Dseed=towson)
```

Windows: use `mvnw.cmd` instead of `./mvnw` (in PowerShell, `.\mvnw.cmd`).

The build also declares these plugins:

```bash
./mvnw test                                       # also writes a JaCoCo report to target/site/jacoco/
./mvnw org.pitest:pitest-maven:mutationCoverage   # PIT; report in target/pit-reports/
./mvnw compile spotbugs:spotbugs spotbugs:gui     # SpotBugs
```

A GitHub Actions workflow in `.github/workflows/quality.yml` builds the project and runs the tests on
every push and pull request.

The first run takes a minute or two while dependencies download.

## DSpot test amplifier

```bash
.\mvnw.cmd clean test-compile
.\mvnw.cmd dependency:build-classpath '-Dmdep.outputFile=target/dspot-deps.txt' '-Dmdep.includeScope=test' -q

$projectRoot = (Get-Location).Path
$deps = (Get-Content "target\dspot-deps.txt" -Raw).Trim()
$fullClasspath = "$projectRoot\target\classes;$projectRoot\target\test-classes;$deps"
$dspotJar = Join-Path $env:USERPROFILE "Downloads\dspot-source\dspot\target\dspot-3.2.1-SNAPSHOT-jar-with-dependencies.jar"

# MAVEN_HOME is not set by the Maven Wrapper. Find the cached Maven distribution used by the wrapper.
$mavenHome = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists" -Directory -Recurse |
  Where-Object { Test-Path (Join-Path $_.FullName "bin\mvn.cmd") } |
  Sort-Object FullName -Descending |
  Select-Object -First 1 -ExpandProperty FullName

java -jar $dspotJar `
  --absolute-path-to-project-root "$projectRoot" `
  --maven-home "$mavenHome" `
  --full-classpath "$fullClasspath" `
  --pit-version 1.30.1 `
  --gregor-mode `
  --test edu.towson.cosc442.halls7800.[Folder].[TestFileName] `
  --test-selector PitMutantScoreSelector `
  --pit-filter-classes-to-keep "edu.towson.cosc442.halls7800.[Folder].[FileName]" `
  --output-path "target/dspot/generated" `
  --verbose
```

## Seeds, saves and replays

Every run is generated from a **seed**, shown in the side panel and on the end-of-run screen. The
same seed, difficulty and actions always produce exactly the same game.

The game keeps its files in `~/.halls7800` (on Windows, `C:\Users\<you>\.halls7800`):

| File | Contents |
|---|---|
| `current-run.txt` | the saved, unfinished run (written when you press Esc or close the window) |
| `last-run.txt` | the complete record of the most recently finished run |
| `scores.txt`, `achievements.txt`, `lifetime-stats.txt` | high scores, achievements and lifetime totals |

A run record is plain text: the seed, difficulty, name, and every action taken. To replay one
without opening the game window:

```bash
./mvnw -q exec:java                                        # replays last-run.txt
./mvnw -q exec:java -Dreplay="path/to/run.txt --map"       # another record, and print the map
./mvnw -q exec:java -Dreplay="path/to/run.txt --steps=150" # stop after the first 150 actions
```

`-Dhalls7800.home=<folder>` makes the game use a different folder for these files.

## Project layout

Base package `edu.towson.cosc442.halls7800`:

| Package | What it holds |
|---|---|
| `engine` | `GameSession` (the game's entry point), commands, turn scheduling, events |
| `world`, `gen` | the map model, field of view, pathfinding, and floor generation |
| `entity`, `combat`, `effect` | the player, monsters, companion, combat and status effects |
| `item`, `quest`, `progression` | items and inventory, NPCs and quests, levels, scoring, achievements |
| `persist`, `util` | saving, replays, high scores; seeded randomness |
| `ui`, `app` | the JavaFX screens and the application entry points |

The game rules have no JavaFX dependencies; the user interface only reads game state and submits
commands. Music and sound effects are synthesized in code (`ui/audio`), so there are no audio files;
if a computer has no audio device, the game simply runs silently.

## A note on the characters

The residents of the Halls are fictional characters whose names are an affectionate nod to the
Towson University Computer & Information Sciences faculty. Their roles, personalities and dialogue
were invented for the game and say nothing about the real people.
