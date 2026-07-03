package org.cis1200.twentyfortyeight;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit tests for the TwentyFortyEight model.
 * These focus on movement, merging, and game state.
 */
public class TwentyFortyEightTest {
    /**
     * Tests a basic horizontal merge.
     * [2, 2, 0, 0] shifted left should result in [4, 0, 0, 0].
     */
    @Test
    public void testMoveLeftBasicMerge() {
        int[][] board = {
                {2, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        };
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveLeft();

        assertEquals(4, game.getCell(0, 0),
                "Two 2s should combine into a 4");
        assertEquals(0, game.getCell(0, 1),
                "The source cell should be empty after merge");
    }

    /**
     * Tests that there is only one merge per turn.
     * In 2048, a tile created by a merge cannot merge again in the same move.
     * [2, 2, 2, 0] should become [4, 2, 0, 0], not [2, 4, 0, 0] or [6, 0, 0, 0].
     */
    @Test
    public void testMoveLeftTripleMergeLogic() {
        int[][] board = {{2, 2, 2, 0}, {0,0,0,0}, {0,0,0,0}, {0,0,0,0}};
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveLeft();

        assertEquals(4, game.getCell(0, 0),
                "The first two 2s should merge");
        assertEquals(2, game.getCell(0, 1),
                "The third 2 should slide but not merge again");
    }

    /**
     * Tests that tiles correctly slide and merge across empty spaces.
     */
    @Test
    public void testMoveRightWithGaps() {
        int[][] board = {{2, 0, 2, 0}, {0,0,0,0}, {0,0,0,0}, {0,0,0,0}};
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveRight();

        assertEquals(4, game.getCell(0, 3),
                "Tiles should merge even if separated by zeros");
    }

    /**
     * Verifies vertical movement (up).
     * This tests the column extraction logic in the model.
     */
    @Test
    public void testMoveUpVerticalMerge() {
        int[][] board = {
                {2, 0, 0, 0},
                {0, 0, 0, 0},
                {2, 0, 0, 0},
                {0, 0, 0, 0}
        };
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveUp();

        assertEquals(4, game.getCell(0, 0),
                "Vertical tiles should merge at the top");
    }

    /**
     * Ensures moveDown returns false if the move is physically impossible.
     */
    @Test
    public void testMoveDownNoMovePossible() {
        int[][] board = {
                {0, 0, 0, 2},
                {0, 0, 0, 4},
                {0, 0, 0, 8},
                {0, 0, 0, 16}
        };
        TwentyFortyEight game = new TwentyFortyEight(board);
        boolean moved = game.moveDown();

        assertFalse(moved,
                "moveDown should return false when no tiles can shift or merge");
        assertEquals(2, game.getCell(0, 3),
                "Board state should remain identical");
    }


    /**
     * Verifies that the score accumulates correctly when multiple merges occur.
     * Merging (2+2) and (4+4) in one turn should add (4+8) = 12 to the score.
     */
    @Test
    public void testScoreUpdatesOnMultipleMerges() {
        int[][] board = {{2, 2, 4, 4}, {0,0,0,0}, {0,0,0,0}, {0,0,0,0}};
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveLeft();

        assertEquals(12, game.getScore(),
                "Score should reflect the sum of all new tiles created");
    }

    /**
     * Tests that reset() clears the score, gameOver state, and board.
     */
    @Test
    public void testResetClearsEverything() {
        TwentyFortyEight game = new TwentyFortyEight();
        game.moveLeft(); // Perform a move to change the state
        game.reset();

        assertEquals(0, game.getScore(),
                "Score must reset to 0");
        assertFalse(game.isGameOver(),
                "Game should not be over after a reset");
    }


    /**
     * Verifies that reaching the 2048 tile triggers the game over state (victory).
     */
    @Test
    public void testWinConditionReached() {
        int[][] board = {{1024, 1024, 0, 0}, {0,0,0,0}, {0,0,0,0}, {0,0,0,0}};
        TwentyFortyEight game = new TwentyFortyEight(board);
        game.moveLeft();

        assertTrue(game.isGameOver(),
                "Game should end when a 2048 tile is created");
    }

    /**
     * Verifies that a completely full board with no possible merges results in game over.
     */
    @Test
    public void testGameOverWhenStuck() {
        int[][] stuck = {
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
                {4, 2, 4, 2}
        };
        TwentyFortyEight game = new TwentyFortyEight(stuck);
        game.moveLeft(); // Attempt a move to trigger the internal check

        assertTrue(game.isGameOver(),
                "Game should be over when no empty spaces or merges exist");
    }

    /**
     * Ensures the game does not end prematurely if a merge is still possible,
     * even if the board is full of tiles.
     */
    @Test
    public void testNotGameOverIfMergePossible() {
        int[][] fullButNotStuck = {
                {2, 2, 4, 8},
                {16, 32, 64, 128},
                {256, 512, 1024, 2},
                {4, 8, 16, 32}
        };
        TwentyFortyEight game = new TwentyFortyEight(fullButNotStuck);
        game.moveLeft();

        assertFalse(game.isGameOver(),
                "Game should continue if the player can still merge tiles");
    }

    /**
     * Tests that undo() correctly reverts both the board and the score.
     */
    @Test
    public void testUndoRevertsBoardAndScore() {
        int[][] initialBoard = {
                {2, 2, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0},
                {0, 0, 0, 0}
        };
        TwentyFortyEight game = new TwentyFortyEight(initialBoard);

        // Perform a move (score should become 4)
        game.moveLeft();
        assertEquals(4, game.getScore());

        // Perform undo
        game.undo();

        // Verify board and score returned to initial state
        assertEquals(0, game.getScore(),
                "Score should revert to 0");
        assertEquals(2, game.getCell(0, 0),
                "Tiles should revert to original positions");
        assertEquals(2, game.getCell(0, 1),
                "Tiles should revert to original positions");
    }

    /**
     * Tests that high score updates correctly in the model.
     */
    @Test
    public void testHighScorePersistenceLogic() {
        int[][] board = {{1024, 1024, 0, 0}, {0,0,0,0}, {0,0,0,0}, {0,0,0,0}};
        TwentyFortyEight game = new TwentyFortyEight(board);

        // Manually set a high score to simulate a previous game
        int oldHighScore = game.getHighScore();

        game.moveLeft(); // Creates 2048, score becomes 2048

        assertTrue(game.getHighScore() >= 2048,
                "High score should update when current score exceeds it");
    }

    /**
     * Tests that undoing a losing move resets the gameOver status to false.
     */
    @Test
    public void testUndoResurrectsPlayer() {
        int[][] almostStuck = {
                {2, 4, 2, 4},
                {4, 2, 4, 2},
                {2, 4, 2, 4},
                {4, 8, 2, 2}
        };
        TwentyFortyEight game = new TwentyFortyEight(almostStuck);

        // This move will merge the top row and then no more moves exist
        game.moveLeft();
        assertTrue(game.isGameOver(), "Game should be over after the move");

        game.undo();
        assertFalse(game.isGameOver(),
                "Undoing a move should allow the player to keep playing");
    }
}
