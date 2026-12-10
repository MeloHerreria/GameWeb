#  Football Champions – Algorithm Edition

A 2D arcade soccer game (five vs. five) built in Java with Swing. Besides playing it, you can use the built-in **algorithm laboratory** to run, trace and compare search and sorting methods on real match data.

I created this project to practice object-oriented programming, simulation, persistence and algorithm analysis inside a complete graphical application, not just in isolated exercises. The pitch is drawn entirely with Java2D, with **no external images**.

---

## Table of contents

1. [Features](#-features)
2. [Requirements](#-requirements)
3. [Installation and running](#-installation-and-running)
4. [How to play](#-how-to-play)
5. [Game modes](#-game-modes)
6. [Settings](#-settings)
7. [Algorithm laboratory](#-algorithm-laboratory)
8. [Architecture](#-architecture)
9. [Data persistence](#-data-persistence)
10. [Tests](#-tests)
11. [Limitations](#-limitations)
12. [Conclusions](#-conclusions)

---

## Features

- 5 vs. 5 matches on a 960 × 540 pixel pitch, with ball physics (friction, maximum speed) and player collisions.
- Three modes: single player against the CPU, local two-player, and a three-team tournament.
- A CPU that finds the nearest player, supports the attack, defends the goal, and decides whether to pass or shoot based on possession and distance.
- Configurable difficulty and match duration.
- Match history, accumulated goals and standings saved between sessions.
- A laboratory with text traces and a benchmark of eight algorithmic operations.
- The benchmark runs in a `SwingWorker`, so the interface never freezes.

##  Requirements

| Tool | Version |
| ---- | ------- |
| JDK | 21 |
| Maven | Any recent version (an internet connection is needed the first time to download dependencies) |
| Recommended IDE | IntelliJ IDEA Community or Ultimate |

Test dependency: JUnit Jupiter 5.11.4.

## Installation and running

### Option 1: IntelliJ IDEA

1. Unzip the project.
2. Go to **File > Open** and select the folder that contains `pom.xml`.
3. Import the project as **Maven**.
4. In **Project Structure**, choose **JDK 21**.
5. Open `Main.java` and click **Run** next to the `main` method.

### Option 2: Included JAR

If you just want to play, the repository includes an executable:

```bash
java -jar FootballChampions.jar
```

### Option 3: Terminal

**Linux / macOS**

```bash
javac -d out $(find src/main -name "*.java")
java -cp out ec.edu.uce.football.Main
```

**Windows (PowerShell)**

```powershell
javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName
java -cp out ec.edu.uce.football.Main
```

## 🎮 How to play

| Action | Blue team | Red team |
| ------ | --------- | -------- |
| Move | `W` `A` `S` `D` | Arrow keys |
| Switch player (jersey number) | `Q` | `U` |
| Pass | `E` | `I` |
| Shoot | `F` | `O` |

General keys: `P` pauses the match and `Esc` leaves it **without saving**.

**Tips:**

- The yellow circle marks the player you are controlling.
- Get close to the ball to take possession; steals happen automatically.
- You can only shoot with the player who has possession, so switch to that player first.
- Shots are aimed at the center of the goal.

## Game modes

| Mode | Description |
| ---- | ----------- |
| **Single player** | One player against an automatic opponent. |
| **Local** | Two people on the same computer. Teammates who are not selected position themselves automatically. |
| **Tournament** | A league of three teams with three matches. Win = 3 points, draw = 1, loss = 0. If teams are tied on points, the championship is shared. |

In the tournament, the clubs use the two pitch uniforms, so statistics are aggregated **by side** rather than by club identity.

##  Settings

From the settings menu you can adjust:

- **Match duration:** 60, 120, 180 or 300 seconds.
- **Difficulty:** Easy, Normal or Hard. It affects the CPU's speed and how often it makes decisions.
- **Goal sound:** on or off.

## Algorithm laboratory

Open it from the main menu. Select an operation and click **Run** to see the step-by-step trace and the metrics. It works with the data from the last match of the session or, if no match has been played yet, with a starting lineup.

### Implemented algorithms

| Algorithm | Time | Auxiliary space |
| --------- | ---- | --------------- |
| Linear search (nearest player) | O(n) | O(1) |
| Binary search | O(log n) worst case | O(1) |
| Bubble sort (optimized) | O(n²) worst case, O(n) best case | O(1) |
| Selection sort | O(n²) | O(1) |
| Insertion sort | O(n²) worst case, O(n) best case | O(1) |
| Shell sort (halving gaps) | O(n²) worst-case bound | O(1) |
| Iterative sum | O(n) | O(1) |
| Recursive sum | O(n) | O(n) for the call stack |

Linear search is used inside the match itself: distances change on every update and are not sorted, so the five players are scanned while keeping the minimum. Binary search requires sorted data, which is why it runs after a sorting algorithm.

### How the benchmark measures

- Reproducible synthetic data (goals) and **three repetitions** per test.
- Each algorithm receives **identical copies** of the data.
- The result is verified against `Arrays.sort`.
- Three metrics are recorded: comparisons, moves (writes to the array, not local assignments) and time in nanoseconds.
- It does not run during matches.
- Times are indicative and depend on the JVM.

### Reference results

Averages from a validation run (time in ms):

| n | Bubble | Selection | Insertion | Shell |
| -: | -----: | --------: | --------: | ----: |
| 10 | 0.003 | 0.003 | 0.002 | 0.002 |
| 100 | 0.250 | 0.103 | 0.102 | 0.045 |
| 1,000 | 2.326 | 1.468 | 3.822 | 0.053 |
| 10,000 | 35.428 | 26.432 | 22.177 | 0.740 |

In every case the result was correct compared with `Arrays.sort`. Shell sort was the fastest in these measurements, but that depends on the data, the size and the JVM; it is not a general guarantee.

## Architecture

The application separates the model, the view and persistence:

```
original-java/
├── pom.xml
├── FootballChampions.jar
├── GUIA_EXPOSICION.md
├── VALIDACION.txt
└── src/
    ├── main/java/ec/edu/uce/football/
    │   ├── Main.java                    # Window, navigation, tournament, statistics and settings
    │   ├── game/Match.java              # Model: players, ball, collisions, goals and CPU decisions
    │   ├── ui/GamePanel.java            # View: keyboard, timer and Java2D drawing
    │   ├── algorithms/Algorithms.java   # Search, sorting, sum and recursion with metrics
    │   ├── laboratory/Laboratory.java   # Traces and benchmark in a SwingWorker
    │   └── persistence/Store.java       # History and settings in local files
    └── test/java/ec/edu/uce/football/
        └── ProjectTest.java             # JUnit tests
```

**Design decisions:**

- **Swing:** it ships with Java and lets me draw and handle events without an external engine.
- **Animation:** a `Timer` requests an update every 16 ms (about 60 FPS); the model changes positions and `repaint` requests the drawing.
- **OOP:** `Match` holds the players and the ball, and each object combines its state and operations. `GamePanel` only presents that state and keeps no scoreboard of its own.
- **`SwingWorker`:** prevents blocking the interface thread during the benchmark.

##  Data persistence

Settings and history are saved in the `~/.football-champions` folder:

| File | Contents |
| ---- | -------- |
| `settings.properties` | Duration, difficulty, sound and other options |
| `history.txt` | Match results |

A match in progress is not saved; on restart, results, accumulated goals, settings and standings are preserved.

## Tests

```bash
mvn test
```

Or from IntelliJ: **Maven > Lifecycle > test**.

`ProjectTest` covers the logic without a graphical interface, with four tests:

1. **Movement:** the player and the ball change position.
2. **Goal:** a ball past the line adds to the correct score.
3. **Algorithms:** the four sorting algorithms, binary search and both sums give correct results.
4. **Persistence:** history and settings are saved and recovered.

`VALIDACION.txt` keeps the output of the reference benchmark.

## Limitations

This is a functional base version, not a commercial product.

- It does not include music, a separate whistle sound, key remapping or sprite animations.
- The goal sound depends on the system.
- The laboratory shows complete text traces, not an interactive step-by-step animation.
- It does not keep the state of a match in progress after a restart.
- The timer uses fixed steps, so under load the clock may lag.


## 🎓 Conclusions

The project shows how to integrate classic search and sorting algorithms into a real graphical application, combining simulation, persistence and performance measurement. The benchmark results show, with my own data, the difference between quadratic algorithms and Shell sort as the input size grows.

---

## 👤 Author

**[Your name]** – [Your university / course] – [Your email or GitHub]
