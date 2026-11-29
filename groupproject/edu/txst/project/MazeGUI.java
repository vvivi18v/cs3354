package edu.txst.project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;

/**
 * Displays the maze game window. Players can open or reset a level, move
 * with the arrow keys, and see their step and coin counts.
 */
public class MazeGUI extends JFrame {
	private Board originalBoard;
	private Board currentBoard;
	private GameEngine engine;
	private GamePanel gamePanel;
	private InfoPanel infoPanel;
	private JMenuItem resetItem;
	private int stepCounter;


	/**
 	 * Creates the maze window, sets up the Game menu and display panels, and
	 * registers the arrow-key controls for player movement.
	 */
	public MazeGUI() {
		setTitle("16-Bit Maze");
		setSize(640, 480); // Adjusted for 10x5 grid with scaling
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initMenu();

		infoPanel = new InfoPanel();
		gamePanel = new GamePanel();
		add(infoPanel, BorderLayout.NORTH);
		add(gamePanel, BorderLayout.CENTER);

		// Handle Keyboard Input
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (engine == null)
					return;

				switch (e.getKeyCode()) {
					case KeyEvent.VK_UP -> engine.movePlayer(-1, 0);
					case KeyEvent.VK_DOWN -> engine.movePlayer(1, 0);
					case KeyEvent.VK_LEFT -> engine.movePlayer(0, -1);
					case KeyEvent.VK_RIGHT -> engine.movePlayer(0, 1);
				}
				gamePanel.repaint();
				// Team 19 Custom Feature: Coin Counter
				// Update the display using the total number of coins collected.
				// Regular yellow coins count as 1 coin.
				// Orange Super Coins count as 3 coins.
				// This total will also be used for the final score.
				infoPanel.setInfoCoins(engine.getTotalCoins());
				infoPanel.setInfoSteps(currentBoard.stepCounter.getSteps());
				

				// Check for victory
				if (engine.playerWins()) {
					JOptionPane.showMessageDialog(MazeGUI.this,
							"Congratulations! You found the exit.\nYour got "
									+ infoPanel.getInfoSteps() * 1 + infoPanel.getInfoCoins()
									+ "points",
							"Level Complete", JOptionPane.INFORMATION_MESSAGE);

					// Optional: Disable engine to prevent movement after win
					engine = null;
					resetItem.setEnabled(false);
				}
			}
		});
	}

	private void initMenu() {
		JMenuBar menuBar = new JMenuBar();
		JMenu gameMenu = new JMenu("Game");

		JMenuItem openItem = new JMenuItem("Open");
		resetItem = new JMenuItem("Reset");
		resetItem.setEnabled(false); // Disabled by default

		openItem.addActionListener(e -> openFile());
		resetItem.addActionListener(e -> resetGame());

		gameMenu.add(openItem);
		gameMenu.add(resetItem);
		menuBar.add(gameMenu);
		setJMenuBar(menuBar);
	}

	/**
 	 * Opens a file chooser for a maze CSV file. When the player selects a file,
 	 * loads the maze and starts a new game with that layout.
 	 */
	private void openFile() {
		JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
		int result = fileChooser.showOpenDialog(this);

		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			CSVBoardLoader loader = new CSVBoardLoader();

			// Load and Store
			originalBoard = loader.load(selectedFile.getAbsolutePath());
			currentBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);
			infoPanel.setInfoSteps(currentBoard.stepCounter.getSteps());
			infoPanel.setInfoCoins(engine.getTotalCoins());

			resetItem.setEnabled(true);
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
		}
	}
	
	/**
	 * Restarts the loaded level using its original layout. This restores the
	 * player's starting position and resets the step and coin counts to zero.
	 */
	private void resetGame() {
		if (originalBoard != null) {
			currentBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);
			infoPanel.setInfoSteps(currentBoard.stepCounter.getSteps());
			infoPanel.setInfoCoins(engine.getTotalCoins());
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
		}
	}

	// Inner class for information panel
	private class InfoPanel extends JPanel {
		private JLabel infoSteps;
		private JLabel infoCoins;

		public InfoPanel() {
			this.setLayout(new FlowLayout());
			this.add(new JLabel("Steps: "));
			// infoRemainingSteps is a label which value can be changed using its method
			// called
			// setText
			infoSteps = new JLabel("0");
			this.add(infoSteps);
			this.add(new JLabel("Coins: "));
			// infoCoins is a label which value can be changed using its method called
			// setText
			infoCoins = new JLabel("0");
			this.add(infoCoins);
		}
		/**
		 * Updates the step count shown in the Steps label.
		 *
		 * @param remainingSteps the step count to display
		 */

		public void setInfoSteps(int remainingSteps) {
			this.infoSteps.setText(Integer.toString(remainingSteps));
		}
		/**
		 * Reads the step count from the Steps label.
		 *
		 * @return the displayed step count
		 */
		public int getInfoSteps() {
			return Integer.parseInt(this.infoSteps.getText());
		}
		/**
		 * Updates the coin total shown in the Coins label.
		 *
		 * @param infoCoins the coin total to display
		 */
		public void setInfoCoins(int infoCoins) {
			this.infoCoins.setText(Integer.toString(infoCoins));
		}
		/**
		 * Reads the coin total from the Coins label.
		 *
		 * @return the displayed coin total
		 */
		public int getInfoCoins() {
			return Integer.parseInt(this.infoCoins.getText());
		}
	}

	// Inner class for custom rendering
	private class GamePanel extends JPanel {
		private Board board;
		private final int TILE_SIZE = 64; // Scale up for visibility
		/**
		 * Sets the maze board that this panel draws.
		 *
		 * @param board the maze board to display
		 */
		public void setBoard(Board board) {
			this.board = board;
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (board == null)
				return;

			for (int r = 0; r < 6; r++) {
				for (int c = 0; c < 10; c++) {
					int cell = board.getCell(r, c);
					drawTile(g, cell, c * TILE_SIZE, r * TILE_SIZE);
				}
			}
		}

		private void drawTile(Graphics g, int type, int x, int y) {
			// Placeholder colors until you link the sprite loading logic
			switch (type) {
				case 0 -> g.setColor(Color.LIGHT_GRAY); // Floor
				case 1 -> g.setColor(Color.DARK_GRAY); // Wall
				case 2 -> g.setColor(Color.YELLOW); // Coin
				// Team 19 Custom Feature: Super Coin
				// Regular coins are yellow, but Super Coins are orange.
				// This helps the player identify the special collectible.
				// Tile number 7 represents a Super Coin worth 3 regular coins.
				case 7 -> g.setColor(Color.ORANGE); // Super Coin
				case 5 -> g.setColor(Color.MAGENTA); // Exit
				case 6 -> g.setColor(Color.BLUE); // Player
				default -> g.setColor(Color.BLACK);
			}
			g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
			g.setColor(Color.WHITE);
			g.drawRect(x, y, TILE_SIZE, TILE_SIZE); // Grid lines
		}
	}

	/**
	 * Starts the maze game and displays its window on the Swing event dispatch thread.
	 *
	 * @param args the command-line arguments supplied at launch
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new MazeGUI().setVisible(true));
	}
}
