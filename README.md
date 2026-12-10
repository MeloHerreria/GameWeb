# ⚽ Football Champions – Algorithm Edition 2.0 (Web)

A 2D arcade soccer game (five vs. five) that runs entirely in the browser, with no backend and no installation. Besides playing, you can use the built-in **algorithm laboratory** to watch search and sorting algorithms run step by step, and a **benchmark** to compare them on large data sets.

I created this project to practice simulation, data persistence and algorithm analysis inside a complete graphical application. This web version is a port of my original Java (Swing) project, which is preserved in the [`original-java`](./original-java) folder. The model was rewritten in JavaScript to avoid code duplication and network latency.

---

## 📋 Table of contents

1. [Features](#-features)
2. [Running it locally](#-running-it-locally)
3. [How to play](#-how-to-play)
4. [Game modes](#-game-modes)
5. [Settings](#-settings)
6. [Algorithm laboratory](#-algorithm-laboratory)
7. [Algorithm comparator (benchmark)](#-algorithm-comparator-benchmark)
8. [Architecture](#-architecture)
9. [Data persistence](#-data-persistence)
10. [Tests](#-tests)
11. [Deploying to Render](#-deploying-to-render)
12. [Limitations](#-limitations)

---

## ✨ Features

- 5 vs. 5 matches drawn on an HTML5 Canvas, with no external images.
- Single player against the CPU, local two-player, and a three-club tournament.
- Keyboard controls and equivalent on-screen touch controls for mobile.
- Match history, standings and last-match scorers saved in the browser.
- A visual laboratory where traces can be played, paused, stepped forward and backward, and sped up or slowed down.
- A benchmark that runs in a Web Worker, so the page never freezes.
- 100% static: just HTML, CSS and JavaScript modules.

## 🚀 Running it locally

From the project folder, start a local server:

```bash
python -m http.server 8000
```

Then open [http://localhost:8000](http://localhost:8000).

> ⚠️ **Do not open `index.html` by double-clicking it.** The project uses ES modules and Web Workers, which only work over HTTP.

**Requirements:**

- A modern browser with ES module and module Web Worker support.
- Python (only to serve the files; any static server works).
- Node.js 18+ (only to run the tests). No Java is needed.

## 🎮 How to play

| Action | Blue team | Red team |
| ------ | --------- | -------- |
| Move | `W` `A` `S` `D` | Arrow keys |
| Switch player (jersey number) | `Q` | `U` |
| Pass | `E` | `I` |
| Shoot | `F` | `O` |

General keys: `P` pauses the match and `Esc` leaves it.

- On touch devices, on-screen buttons provide the same actions.
- Steals happen automatically by proximity.
- Passes go to the nearest teammate; shots are aimed at the center of the goal.
- The match pauses automatically if the browser window loses focus.
- Controls are fixed; key remapping is not available.

## 🏆 Game modes

| Mode | Description |
| ---- | ----------- |
| **Single player** | One player (blue) against an automatic opponent (red). |
| **Local two-player** | Blue and red are controlled by two people on the same keyboard. |
| **Tournament** | A league of three clubs (Blue, Red and Green) with three matches: Blue–Red, Red–Green and Green–Blue. Win = 3 points, draw = 1, loss = 0. Ties on points are broken by goal difference; if teams are still tied, the championship is shared. A new tournament can be started at any time. |

Each club has five players: one goalkeeper, two defenders and two forwards.

## ⚙️ Settings

- **Match duration:** 60, 120, 180 or 300 seconds.
- **Difficulty:** Easy, Normal or Hard (it affects the CPU's speed).
- **Goal sound:** on or off. The sound is a short tone generated with the Web Audio API, so no audio files are needed.

## 🧪 Algorithm laboratory

The visual laboratory animates each algorithm as a bar chart and shows the current step, the comparisons and the moves. Sorting and summing work on the goals scored by each player in the last match, identified by jersey number. Searches look for a jersey number (1 to 5): linear search runs on an unsorted list of jerseys, and binary search on a previously sorted one.

**Algorithms available:**

| Algorithm | Time | Auxiliary space |
| --------- | ---- | --------------- |
| Bubble sort (optimized) | O(n²) worst case, O(n) best case | O(1) |
| Selection sort | O(n²) | O(1) |
| Insertion sort | O(n²) worst case, O(n) best case | O(1) |
| Shell sort (halving gaps) | O(n²) worst-case bound | O(1) |
| Linear search | O(n) | O(1) |
| Binary search | O(log n) worst case | O(1) |
| Iterative sum | O(n) | O(1) |
| Recursive sum | O(n) | O(n) for the call stack |

**Controls:** start/continue, pause, previous step, next step, restart, and a speed slider. You can also choose which jersey number to search for, and a complexity section lets you compare growth with a size slider from 2 to 100 elements.

The recursive sum shows each call and each return as text (for example, the stack as `5 → 4 → 3 …`).

## 📊 Algorithm comparator (benchmark)

Compares bubble, selection, insertion and Shell sort on complete data sets.

**Options:**

- **Size:** 10, 100, 1,000, 10,000 or 50,000 elements.
- **Distribution:** random, sorted, reversed or nearly sorted.
- **Repetitions:** 3 or 5.
- **Chart metric:** time (ms), comparisons or moves.

**How it measures:**

- Measurements run **sequentially in a Web Worker**, with no tracing and no drawing, so algorithms never compete with each other for resources and the page stays responsive.
- Each algorithm receives **equivalent copies** of the same data.
- Every result is validated against the native `sort`; the table shows *Correct* or *Error* for each algorithm.
- *Moves* count writes to the array, not local assignments. *Comparisons* are between values.
- The side-by-side animations are independent and only represent a **sample of up to 24 elements**.
- The lab's time includes trace generation; the benchmark's does not.
- **Cancel** terminates the worker immediately. Running 50,000 elements can take a while.

## 🏗️ Architecture

```
GameWeb-master/
├── index.html        # Entry point
├── style.css         # Styles
├── js/
│   ├── game.js       # Match model (UI-independent) and Canvas drawing
│   ├── app.js        # Navigation, keyboard, touch controls, tournament, history and settings
│   ├── algorithms.js # Sorting, searching and summing algorithms with traces
│   └── worker.js     # Independent benchmark measurement
├── tests.mjs         # Tests using the Node.js test runner
├── package.json
├── render.yaml       # Render configuration
├── VALIDACION.txt    # Output of the test run
└── original-java/    # Original Java project (Maven + JUnit)
```

**Design decisions:**

- **Separated model:** `Match` in `game.js` has no dependency on the interface, which makes it testable in Node.js without a browser.
- **Fixed simulation step:** the simulation advances at 60 updates per second, independent of the screen's refresh rate.
- **Workers for measurement:** benchmarks run off the main thread so animations and the interface stay smooth.
- **No backend:** there is no server-side logic or shared database.

## 💾 Data persistence

Data is stored in the browser's `localStorage` under keys prefixed with `football.`:

| Key | Contents |
| --- | -------- |
| `football.settings` | Duration, difficulty and sound |
| `football.history` | All finished matches |
| `football.tournament` | Matches of the current tournament |
| `football.goals` | Goals per player in the last match |

Because it uses `localStorage`, data is specific to each browser and each origin. Clearing the browser's site data resets everything.

## ✅ Tests

Requires Node.js 18 or later:

```bash
npm test
```

The suite uses the built-in Node.js test runner and has five tests:

1. **Local and CPU movement:** players move in both modes.
2. **Goal and pause:** a goal updates the score, and the clock stops while paused.
3. **Pass and shot:** kicking releases the ball with speed.
4. **Sorting and distributions:** the four sorting algorithms give the correct result for sizes 10, 100, 1,000 and 10,000, in four distributions.
5. **Searches and sums:** found and not-found searches, and iterative and recursive sums, produce the expected messages.

`VALIDACION.txt` contains the output of a run in which all five tests passed.

## ☁️ Deploying to Render

1. Push this folder to a GitHub repository.
2. In Render, create a **Static Site** and connect the repository.
3. Set the publish directory to `.` and the build command to `echo Sin compilacion` (already defined in `render.yaml`).
4. Open the assigned URL and check that the match and the worker both work.

The project has not been published yet.

## ⚠️ Limitations

- The graphical test in Chromium was not completed (it timed out). Manual testing of gameplay, persistence and mobile controls is still pending.
- No music, key remapping, remote synchronization or automatic import of the Java version's history.
- Individual statistics only cover the last match.
- Search does not use specific cards, and the recursive stack is shown as text only.
- The 50,000-element benchmark has not been validated in every browser.
- The original Java project was not recompiled at this stage.

---

## 👤 Author
Andy López , Anthony Quinatoa , Melo Herreira 
