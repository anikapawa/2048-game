package org.cis1200.twentyfortyeight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameBoard extends JPanel {
    private TwentyFortyEight model; // The game logic
    private JLabel status; // Current game status (score/win/loss)

    // Layout constants
    public static final int BOARD_WIDTH = 400;
    public static final int BOARD_HEIGHT = 400;
    private static final int TILE_SIZE = 80;    // Size of the square
    private static final int TILE_MARGIN = 10;  // Space between squares
    private static final int GRID_SIZE = 100;   // TILE_SIZE + (TILE_MARGIN * 2)

    public GameBoard(JLabel statusInit) {
        // Initialize the board and status
        setBorder(BorderFactory.createLineBorder(Color.BLACK));
        setFocusable(true); //  Allows the board to "hear" key presses
        requestFocusInWindow();  // Ask for focus during initialization

        model = new TwentyFortyEight();
        status = statusInit; // Link to the label provided by RunTwentyFortyEight

        updateStatus();
        repaint();

        // Add the key listener
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    model.moveLeft();
                } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    model.moveRight();
                } else if (e.getKeyCode() == KeyEvent.VK_UP) {
                    model.moveUp();
                } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
                    model.moveDown();
                }

                updateStatus(); // Update the text
                repaint();      // Redraw the tiles
            }
        });
    }

    /**
     * Resets the game to a new state. Called by the "New Game" button.
     */
    public void reset() {
        model.reset();
        updateStatus();
        repaint();
        requestFocusInWindow(); // Makes sure this component has keyboard/mouse focus
    }

    /**
     * Updates the JLabel with the current score or game state.
     */
    private void updateStatus() {
        if (model.isGameOver()) {
            status.setText("Game Over! Final Score: " + model.getScore());
        } else {
            status.setText("Score: " + model.getScore() + " | High Score: " + model.getHighScore());
        }
    }

    /**
     * Bridges the GUI button to the internal game logic.
     * Reverts the board and updates the visual display.
     */
    public void undo() {
        model.undo();           // Revert the data in the model
        updateStatus();         // Update the Score/High Score label
        repaint();              // Redraw the tiles on the screen
        requestFocusInWindow(); // Ensure arrow keys still work after clicking button
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw the background of the board
        g.setColor(new Color(187, 173, 160));
        g.fillRoundRect(0, 0, BOARD_WIDTH, BOARD_HEIGHT, 15, 15);

        // Loop through the board to draw each tile
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int value = model.getCell(r, c);

                // Calculate coordinates based on a 100px grid
                // x depends on the column, y depends on the row
                int x = c * 100 + 10;
                int y = r * 100 + 10;
                int size = 80;

                // Draw the tile rectangle
                g.setColor(getTileColor(value));
                g.fillRoundRect(x, y, size, size, 10, 10);

                // Draw the number if the tile isn't empty
                if (value != 0) {
                    drawTileNumber(g, value, x, y, size);
                }
            }
        }
    }

    private Color getTileColor(int value) {
        if (value == 2) {
            return new Color(238, 228, 218);
        } else if (value == 4) {
            return new Color(237, 224, 200);
        } else if (value == 8) {
            return new Color(242, 177, 121);
        } else if (value == 16) {
            return new Color(245, 149, 99);
        } else if (value == 32) {
            return new Color(246, 124, 95);
        } else if (value == 64) {
            return new Color(246, 94, 59);
        } else if (value == 128) {
            return new Color(237, 207, 114);
        } else if (value == 256) {
            return new Color(237, 204, 97);
        } else if (value == 512) {
            return new Color(237, 200, 80);
        } else if (value == 1024) {
            return new Color(237, 197, 63);
        } else if (value == 2048) {
            return new Color(237, 194, 46);
        } else {
            // This is the color for empty cells (0)
            return new Color(205, 193, 180);
        }
    }

    private void drawTileNumber(Graphics g, int value, int x, int y, int size) {
        // Determine font size based on how many digits the number has
        int fontSize;
        if (value < 100) {
            fontSize = 36;
        } else if (value < 1000) {
            fontSize = 32;
        } else {
            fontSize = 24;
        }
        g.setFont(new Font("Arial", Font.BOLD, fontSize));

        // Determine text Color (dark text for light tiles, white for dark tiles)
        if (value < 8) {
            g.setColor(new Color(119, 110, 101));
        } else {
            g.setColor(Color.WHITE);
        }

        // Math for centering text
        String text = String.valueOf(value);
        FontMetrics fm = g.getFontMetrics();

        // Calculate how much space the string takes up
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();

        // Subtract text size from box size and divide by 2 to find the middle
        int textX = x + (size - textWidth) / 2;
        int textY = y + ((size - textHeight) / 2) + fm.getAscent();

        g.drawString(text, textX, textY);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(BOARD_WIDTH, BOARD_HEIGHT);
    }
}
