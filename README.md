# 2048 Game (Java Implementation)

A Java-based implementation of the classic 2048 puzzle game featuring a grid-based sliding tile system, undo functionality, persistent game state, and unit-tested game logic. The project demonstrates object-oriented design, separation of concerns, and data structure usage for game state management.

---

## Core Concepts

### 1. 2D Arrays
The game board is represented using a `int[][]` 4x4 grid. This is the most appropriate structure because 2048 is inherently a grid-based game where tiles move across rows and columns.

Using a 2D array allows efficient iteration over rows and columns, which is essential for implementing:
- Tile shifting logic
- Tile merging rules
- Board updates after each move

---

### 2. Collections (Undo System)
A `LinkedList<int[][]>` is used to store the history of game states, enabling the undo feature.

This is an appropriate use of a LinkedList because:
- New states are frequently appended after each move
- The most recent state can be removed efficiently
- It naturally supports a stack-like undo behavior

Each move pushes a deep copy of the board onto the history structure.

---

### 3. File I/O (Persistent Game State)
Game state persistence is implemented using `BufferedReader` and `BufferedWriter`, storing data in `gamestate.txt`.

This allows:
- Saving the current board state
- Persisting the current score
- Tracking and storing the high score

This ensures that progress is preserved across sessions, even after the application is closed.

---

### 4. JUnit-Testable Game Logic
The `TwentyFortyEight` class is designed as a standalone model separated from the GUI layer.

This enables:
- Independent unit testing of game logic
- Verification of merge rules and movement behavior
- Testing edge cases such as full boards or no-valid-move states

This separation improves maintainability and reliability of the core logic.

---


## Implementation Overview

### TwentyFortyEight.java
This class represents the core model of the game. It manages:
- The 4x4 game board
- Tile movement and merging logic
- Win/loss conditions
- Saving and loading game state from file storage

It acts as the central logic engine of the application.

---

### GameBoard.java
This class is responsible for:
- Rendering the game board and tiles using `paintComponent`
- Handling keyboard input for directional movement
- Communicating user actions to the game model

It serves as the view and controller layer in the application.

---

### RunTwentyFortyEight.java
This file initializes the application window and:
- Creates the main `JFrame`
- Adds UI components such as:
  - New Game button
  - Undo button
  - Score display label
- Sets up the initial game layout

---

### TwentyFortyEightTest.java
This file contains JUnit test cases used to validate:
- Tile merging behavior
- Movement logic correctness
- Edge cases for full or partially filled boards

---

## Design Challenges

A major challenge during development was ensuring consistent keyboard input handling. Initially, UI components such as buttons would capture focus, preventing arrow key input from working correctly.

This was resolved by explicitly requesting focus on the game board whenever the game starts or resets.

---

## Design Evaluation

The project follows a clear separation of concerns between:
- Model (game logic)
- View (GUI rendering)
- Controller (input handling)

The internal state of the game is properly encapsulated using private fields, ensuring that modifications to the board and score occur only through controlled methods.

### Potential Improvements
If refactoring, the tile rendering logic could be separated into a dedicated helper class to further improve modularity and reduce complexity in `GameBoard.java`.

---

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- Swing (GUI)
- 2D Arrays
- LinkedList (Collections Framework)
- File I/O (BufferedReader / BufferedWriter)
- JUnit Testing

---

## Author

Anika Pawa  
GitHub: https://github.com/anikapawa
