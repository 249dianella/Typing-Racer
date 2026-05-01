# TypingRaceSimulator

Object Oriented Programming Project — ECS414U

This project contains two versions of a typing race simulator:

- Part 1: Textual command-line simulation
- Part 2: Graphical Java Swing simulation

Typists race through a passage of text. Correct typing moves a typist forwards, mistypes make them slide backwards, and burnout temporarily freezes them for several turns.

## Project Structure

```text
TypingRaceSimulator/
├── Part1/    # Textual simulation
├── Part2/    # GUI simulation
└── README.md
```

## Requirements

- Java Development Kit (JDK) 11 or higher
- No external libraries required
- Part 2 uses Java Swing, which is included in the standard JDK

## Part 1 — Textual Simulation

### How to compile

From the root folder `TypingRaceSimulator`, run:

```bash
javac Part1/*.java
```

### How to run

From the root folder, run:

```bash
java -cp Part1 TypingRace
```

The textual race is started using the `startRace()` method on a `TypingRace` object. A main method has been added to allow the textual simulation to be run directly from the command line.

## Part 2 — GUI Simulation

The graphical version is stored in the `Part2` folder.

### How to compile

From the root folder `TypingRaceSimulator`, run:

```bash
javac Part2/*.java
```

### How to run

From the root folder, run:

```bash
java -cp Part2 TypingRaceGUIRunner
```

The GUI can also be launched through the `startRaceGUI()` method in `TypingRaceGUI`.

## Part 2 Features

The GUI version includes:

- Passage selection: short, medium, long, or custom passage
- Seat count selection from 2 to 6 typists
- Difficulty modifiers:
  - Autocorrect reduces slide-back after mistypes
  - Caffeine Mode gives an early speed boost but increases later burnout risk
  - Night Shift reduces accuracy for all typists
- Customisable typists:
  - Name
  - Symbol
  - Typing style
  - Keyboard type
  - Accessory
  - Colour
- Animated race display with progress bars
- Highlighted passage text showing each typist's cursor position
- Mistype and burnout status messages
- Winner popup after the race completes
- Race statistics:
  - Finishing position
  - Words per minute
  - Accuracy percentage
  - Burnout count
  - Points earned
- Cumulative leaderboard and race history
- Reward system based on finishing position, WPM, and burnout penalties

## Git Workflow

The project was developed using Git.

Part 2 GUI work was completed on the `gui-development` branch. The GUI was developed through separate commits for each major stage:

1. Initial Swing GUI frame
2. Race setup controls and typist customisation inputs
3. GUI typist model and attribute calculations
4. Animated race display and timer logic
5. Statistics, history table and leaderboard rewards
6. GUI layout polish and local runner

## Notes

All code is designed to compile and run using standard command-line tools without requiring any IDE-specific configuration.

The starter code in Part1 was originally written by Ty Posaurus and contained known issues. Finding and fixing these issues formed part of the coursework.
