package org.cis1200.twentyfortyeight;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;

/**
 * This class is the model for 2048. It handles the internal game state
 * and logic.
 */
public class TwentyFortyEight {
    private int[][] board;
    private int score;
    private int highScore;
    private boolean gameOver;
    private LinkedList<int[][]> history = new LinkedList<>();
    private LinkedList<Integer> scoreHistory = new LinkedList<>();

    /**
     * Initializes the game by calling reset
     */
    public TwentyFortyEight() {
        board = new int[4][4]; // Initialize array so loadGameState has a target
        loadGameState();       // This handles loading the board or calling reset if empty
    }

    /**
     * Testing constructor
     */
    public TwentyFortyEight(int[][] testBoard) {
        this.board = new int[4][4];
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                this.board[r][c] = testBoard[r][c];
            }
        }
        this.score = 0;
        this.gameOver = false;
    }

    /**
     * Creates a copy of a 2D array.
     * Necessary for the undo feature so history doesn't change.
     */
    private int[][] copyBoard(int[][] original) {
        int[][] copy = new int[4][4];
        for (int r = 0; r < 4; r++) {
            copy[r] = original[r].clone();
        }
        return copy;
    }

    /**
     * Resets the game to its initial state
     */
    public void reset() {
        // Initializes a 4x4 array
        board = new int[4][4];
        score = 0;
        gameOver = false;

        // 2048 starts with two random tiles on the board
        addRandomTile();
        addRandomTile();
    }

    /**
     * Moves all tiles to the left.
     * Returns true if any tile actually shifted or merged.
     */
    public boolean moveLeft() {
        // Capture current state before the move
        int[][] oldBoard = copyBoard(board);
        int oldScore = score;

        boolean changed = false;
        for (int r = 0; r < 4; r++) {
            // Store a copy of the row to compare after processing
            int[] original = board[r].clone();

            // The core 2048 sequence is compress -> merge -> compress
            board[r] = compress(board[r]);
            board[r] = merge(board[r]);
            board[r] = compress(board[r]);

            // If the row looks different now, the board has changed
            if (!Arrays.equals(original, board[r])) {
                changed = true;
            }
        }

        // If the player made a valid move, add a new tile
        if (changed) {
            recordHistory(oldBoard, oldScore);
            addRandomTile();
        }

        // Keep this outside if statement to check when stuck
        checkGameOver();
        saveGameState();

        return changed;
    }

    /**
     * Moves all tiles to the right.
     * Flip the row, move it "left," then flip it back to simulate "right."
     * Returns true if any tile actually shifted or merged.
     */
    public boolean moveRight() {
        int[][] oldBoard = copyBoard(board);
        int oldScore = score;

        boolean changed = false;
        for (int r = 0; r < 4; r++) {
            int[] original = board[r].clone();

            // Have to flip board, perform all operations, and then flip back
            reverse(board[r]);
            board[r] = compress(board[r]);
            board[r] = merge(board[r]);
            board[r] = compress(board[r]);
            reverse(board[r]);

            if (!Arrays.equals(original, board[r])) {
                changed = true;
            }
        }
        if (changed) {
            recordHistory(oldBoard, oldScore);
            addRandomTile();
        }

        checkGameOver();
        saveGameState();

        return changed;
    }

    /**
     * Moves all tiles up.
     * Since we can't "slide" a 2D array vertically easily, we extract
     * each column into a temporary 1D array first.
     * Returns true if any tile actually shifted or merged.
     */
    public boolean moveUp() {
        int[][] oldBoard = copyBoard(board);
        int oldScore = score;

        boolean changed = false;
        for (int c = 0; c < 4; c++) {
            // Pull the column out into a 1D array
            int[] column = new int[4];
            for (int r = 0; r < 4; r++) {
                column[r] = board[r][c];
            }

            int[] original = column.clone();

            // Process the column (index 0 is the "top" of the board)
            column = compress(column);
            column = merge(column);
            column = compress(column);

            // Put the processed column values back into the 2D board
            for (int r = 0; r < 4; r++) {
                board[r][c] = column[r];
            }

            if (!Arrays.equals(original, column)) {
                changed = true;
            }
        }
        if (changed) {
            recordHistory(oldBoard, oldScore);
            addRandomTile();
        }

        checkGameOver();
        saveGameState();

        return changed;
    }

    /**
     * Moves all tiles down.
     * Flip the row, move it "up," then flip it back to simulate "down."
     * Returns true if any tile actually shifted or merged.
     */
    public boolean moveDown() {
        int[][] oldBoard = copyBoard(board);
        int oldScore = score;

        boolean changed = false;
        for (int c = 0; c < 4; c++) {
            int[] column = new int[4];
            for (int r = 0; r < 4; r++) {
                column[r] = board[r][c];
            }

            int[] original = column.clone();

            reverse(column);               // Flip so bottom of board is "top"
            column = compress(column);
            column = merge(column);
            column = compress(column);
            reverse(column);               // Flip back to restore vertical order

            for (int r = 0; r < 4; r++) {
                board[r][c] = column[r];
            }

            if (!Arrays.equals(original, column)) {
                changed = true;
            }
        }
        if (changed) {
            recordHistory(oldBoard, oldScore);
            addRandomTile();
        }

        checkGameOver();
        saveGameState();

        return changed;
    }

    /**
     * Saves the current state to history.
     */
    private void recordHistory(int[][] boardState, int scoreState) {
        history.addFirst(copyBoard(boardState));
        scoreHistory.addFirst(scoreState);
    }

    /**
     * Slides all non-zero numbers to the front of the array.
     * Example: [2, 0, 4, 0] becomes [2, 4, 0, 0]
     */
    private int[] compress(int[] row) {
        int[] newRow = new int[4];
        int pos = 0;
        for (int i = 0; i < 4; i++) {
            if (row[i] != 0) {
                newRow[pos] = row[i];
                pos++;
            }
        }
        return newRow;
    }

    /**
     * Combines adjacent identical numbers and updates the score.
     * Example: [2, 2, 4, 4] becomes [4, 0, 8, 0]
     */
    private int[] merge(int[] row) {
        for (int i = 0; i < 3; i++) {
            if (row[i] != 0 && row[i] == row[i + 1]) {
                row[i] = row[i] * 2; // Double the tile value
                score += row[i];     // Add to total score

                // Check if record was broken
                if (score > highScore) {
                    highScore = score;
                    saveGameState(); // Save it to the file immediately
                }

                row[i + 1] = 0;      // Empty the merged slot
                i++; // Skip the next index to prevent a triple merge
            }
        }
        return row;
    }

    /**
     * Helper to reverse an array in place.
     */
    private void reverse(int[] row) {
        for (int i = 0; i < row.length / 2; i++) {
            int temp = row[i];
            row[i] = row[row.length - 1 - i];
            row[row.length - 1 - i] = temp;
        }
    }

    /**
     * Finds all empty cells and places a 2 or 4 in one of them
     */
    public void addRandomTile() {
        // Use a list to store the coordinates of empty cells
        List<int[]> emptyCells = new ArrayList<>();

        // Iterate through the 2D array
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) {
                    // Create a small array to hold this row and column
                    int[] coordinate = new int[2];
                    coordinate[0] = r;
                    coordinate[1] = c;

                    // Add that coordinate pair to the list
                    emptyCells.add(coordinate);
                }
            }
        }

        // Only add a tile if there is an empty space
        if (!emptyCells.isEmpty()) {
            // Pick a random coordinate from the list of empty cells
            int randomIndex = (int) (Math.random() * emptyCells.size());
            int[] coords = emptyCells.get(randomIndex);

            // Get the row and column of cell chosen from emptyCells
            int row = coords[0];
            int col = coords[1];

            double chance = Math.random();

            // 2048 rules: 90% chance of adding a 2, 10% chance of a 4
            if (chance < 0.9) {
                // 90% of the time, the number will be less than 0.9
                board[row][col] = 2;
            } else {
                board[row][col] = 4;
            }
        }
    }

    /**
     * Updates the gameOver variable by checking if any moves are still possible.
     * This is called at the end of every successful move.
     */
    private void checkGameOver() {
        // Check for the winning condition
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 2048) {
                    gameOver = true;
                    return;
                }
            }
        }

        // Check if there are any empty spaces left
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                if (board[r][c] == 0) {
                    return; // An empty space means the game is not over
                }
            }
        }

        // Check for any possible horizontal merges
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == board[r][c + 1]) {
                    return; // A horizontal merge is possible
                }
            }
        }

        // Check for any possible vertical merges
        for (int c = 0; c < 4; c++) {
            for (int r = 0; r < 3; r++) {
                if (board[r][c] == board[r + 1][c]) {
                    return; // A vertical merge is possible
                }
            }
        }

        // If we get here, the board is full and no merges are possible
        gameOver = true;
    }

    /**
     * Reverts the game state to the previous move.
     */
    public void undo() {
        if (!history.isEmpty()) {
            board = history.removeFirst();
            score = scoreHistory.removeFirst();
            gameOver = false; // Reset game over in case user undoes a losing move

            // Save the "undone" state so it persists if the app closes
            saveGameState();
        }
    }

    /**
     * Loads the score, high score, and game board from a text file.
     * If the file is missing or empty, start a fresh game.
     */
    public void loadGameState() {
        try (BufferedReader br = new BufferedReader(new FileReader("gamestate.txt"))) {
            this.score = Integer.parseInt(br.readLine().trim());
            this.highScore = Integer.parseInt(br.readLine().trim());

            for (int r = 0; r < 4; r++) {
                String[] values = br.readLine().split(",");
                for (int c = 0; c < 4; c++) {
                    board[r][c] = Integer.parseInt(values[c]);
                }
            }
        } catch (IOException | NumberFormatException | NullPointerException e) {
            // If the file is missing or empty, start a fresh game
            reset();
        }
    }

    /**
     * Saves the current score, high score, and game board to a text file.
     */
    public void saveGameState() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("gamestate.txt",
                    false));

            // Save the current score and high score
            bw.write(score + "\n");
            bw.write(highScore + "\n");

            // Save the 4x4 board state
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    bw.write(board[r][c] + (c == 3 ? "" : ","));
                }
                bw.write("\n");
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Warning: Game state could not be saved.");
        }
    }

    /**
     * Getter for a specific cell value
     */
    public int getCell(int r, int c) {
        return board[r][c];
    }

    /**
     * Getter for the current score
     */
    public int getScore() {
        return score;
    }

    /**
     * Getter for the game-over status
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Getter for the high score
     */
    public int getHighScore() {
        return highScore;
    }
}
