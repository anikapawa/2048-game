package org.cis1200.twentyfortyeight;

import javax.swing.*;
import java.awt.*;

public class RunTwentyFortyEight implements Runnable {
    public void run() {
        // Top-level window
        final JFrame frame = new JFrame("2048");
        frame.setLocation(400, 400);

        // Status panel (Score/Game Over)
        final JPanel status_panel = new JPanel();
        frame.add(status_panel, BorderLayout.SOUTH);
        final JLabel status = new JLabel("Setting up...");
        status_panel.add(status);

        // Main playing area
        final GameBoard board = new GameBoard(status);
        frame.add(board, BorderLayout.CENTER);

        final JPanel control_panel = new JPanel();
        frame.add(control_panel, BorderLayout.NORTH);

        // Reset button
        final JButton reset = new JButton("New Game");
        reset.addActionListener(e -> board.reset());
        control_panel.add(reset);

        // Undo button
        final JButton undo = new JButton("Undo");
        undo.addActionListener(e -> board.undo());
        control_panel.add(undo);

        // Put the frame on the screen
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setVisible(true);
        board.requestFocusInWindow();

        // Create instructions tab
        JOptionPane.showMessageDialog(frame,
                "Welcome to 2048!\n" +
                        "Use your arrow keys to move the tiles.\n" +
                        "Tiles with the same number merge into one when they touch.\n" +
                        "Try to get to the 2048 tile to win!",
                "How to Play",
                JOptionPane.INFORMATION_MESSAGE);

    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new RunTwentyFortyEight());
    }
}
