=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=
CIS 1200 Game Project README
PennKey: pawa7
=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=

===================
=: Core Concepts :=
===================

- List the four core concepts, the features they implement, and why each feature
  is an appropriate use of the concept. Incorporate the feedback you got after
  submitting your proposal.

  1. 2D Arrays: I used an int[][] to represent the 4x4 game grid. This is the most appropriate
  concept because 2048 is a grid-based game where tiles are organized into rows and columns.
  This structure makes it easy to iterate through specific rows or columns to handle the sliding
  and merging logic.

  2. Collections: I used a LinkedList<int[][]> to store the history of the game board for the
  undo feature. LinkedList is an appropriate choice here because it allows the history to grow
  as the player makes more moves. It is specifically useful for an undo feature because we only
  need to add a new state to the front when a move is made and remove the most recent state from
  the front when the user clicks undo.

  3. File I/O: I implemented persistent game state using BufferedReader and BufferedWriter to
  read from and write to gamestate.txt. This allows the current board, the current score, and
  the high score to stay saved even if the game is closed. This is a great use of I/O as
  it ensures the entire state of the game is preserved between sessions.

  4. JUnit Testable Component: I designed the TwentyFortyEight class as a model that functions
  independently of the GUI. This allowed me to write JUnit tests to verify that the board updates
  correctly during moves. By separating the logic from the visual components, I could test complex
  scenarios, such as a full board or specific merging rules, using tests.

===============================
=: File Structure Screenshot :=
===============================
- Include a screenshot of your project's file structure. This should include
  all of the files in your project, and the folders they are in. You can
  upload this screenshot in your homework submission to gradescope, named 
  "file_structure.png".

=========================
=: Your Implementation :=
=========================

- Provide an overview of each of the classes in your code, and what their
  function is in the overall game.

  TwentyFortyEight.java: This is the model of the game. It stores the 2D array representing
  the board and contains the logic for shifting tiles, merging them, and checking if the game
  is won or lost. It also handles saving and loading the game state from the text file.

  GameBoard.java: This class acts as the view and controller. It draws the board and tiles on
  the screen using paintComponent and listens for keyboard inputs to tell the model which way
  to move.

  RunTwentyFortyEight.java: This file sets up the main game window (JFrame). It creates the
  layout, adds the "New Game" and "Undo" buttons, and initializes the status label that displays
  the score.

  TwentyFortyEightTest.java: This file contains the JUnit tests used to verify that the model's
  logic works as expected.

- Were there any significant stumbling blocks while you were implementing your
  game (related to your design, or otherwise)?

  A major challenge I faced was ensuring the keyboard controls worked consistently. When the game
  was initialized, the buttons for "Undo" or "New Game" would take the "focus," preventing the
  arrow keys from working. I fixed this by ensuring the board requests focus whenever the game
  starts or resets.

- Evaluate your design. Is there a good separation of functionality? How well is
  private state encapsulated? What would you refactor, if given the chance?

  The game follows a clear separation between the model (game logic) and the view (GUI). The
  internal state of the game, such as the board and score, is properly encapsulated using private
  fields. This ensures that the GUI can only change the state through specific methods, such as
  moveLeft() or reset(). If I were to refactor, I would potentially organize the tile drawing
  logic into its own helper class to make the GameBoard code even cleaner.

========================
=: External Resources :=
========================

- Cite any external resources (images, tutorials, etc.) that you may have used 
  while implementing your game.

  I referenced the original 2048 game for game rules, tile merging logic, colors, and the scoring
  system. I also used the Java documentation and Tic-Tac-Toe starter code.
