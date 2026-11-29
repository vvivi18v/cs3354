package edu.txst.project;

/**
 * Manages play on a maze {@link Board}. The engine handles player movement,
 * counts successful steps, tracks collected coins, and stores the exit location.
 */
public class GameEngine {
	private Board board;
	private int playerRow;
	private int playerCol;
	private int exitRow;
	private int exitCol;
	// Team 19 Custom Feature: Super Coin
	// This variable keeps track of the extra coins the player
	// earns from collecting Super Coins throughout the maze.
	//
	// Every Super Coin is worth 3 regular coins.
	// The value starts at zero because the player has not
	// collected any Super Coins when the game first begins.
	private int superCoinBonus = 0;
	// Keeps track of all coins collected by the player.
	// Regular coins are worth 1 and Super Coins are worth 3.
	// This total will be used by the GUI and the final score.
	private int totalCoins = 0;	

	// Cell Type Constants
	private static final int FLOOR = 0;
	private static final int WALL = 1;
	private static final int COIN = 2;
	private static final int EXIT = 5;
	private static final int PLAYER = 6;
	// Team 19 Custom Feature: Super Coin
	// A Super Coin is a special collectible that gives the player
	// 3 coins instead of the 1 coin given by a regular coin.
	// We use the number 7 to represent it in the maze CSV files.
	// This lets the game recognize it as a different type of tile.
	private static final int SUPER_COIN = 7;

	public GameEngine(Board board) {
		this.board = board;
		findPlayer();
		findExit();
	}

	public boolean playerWins() {
		return false;
	}

	private void findPlayer() {
		for (int r = 0; r < 5; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == PLAYER) {
					playerRow = r;
					playerCol = c;
					return;
				}
			}
		}
	}

	private void findExit() {
		for (int r = 0; r < 5; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == EXIT) {
					exitRow = r;
					exitCol = c;
					return;
				}
			}
		}
	}

	/**
	 * Attempts to move the player.
	 * 
	 * @param dRow Change in row (-1, 0, 1)
	 * @param dCol Change in column (-1, 0, 1)
	 */
	public void movePlayer(int dRow, int dCol) {
		int targetRow = playerRow + dRow;
		int targetCol = playerCol + dCol;
		int targetCell = board.getCell(targetRow, targetCol);

		// Check for Walls or Out of Bounds
		if (targetCell == WALL || targetCell == -1) {
			return; // Movement blocked
		}
		
		// Team 19 Custom Feature: Coin Collection
		// Check which type of coin the player is collecting.
		// A regular yellow coin is worth 1 coin.
		// An orange Super Coin is worth 3 regular coins.

		if (targetCell == COIN)
		{

    	// Add 1 to the player's total for a regular coin.
    	totalCoins += 1;

		} 
		else if (targetCell == SUPER_COIN) 
		{

   		 // Add 3 to the player's total for a Super Coin.
    	totalCoins += 3;

    	// Keep track of coins earned specifically from Super Coins.
    	superCoinBonus += 3;

    	// Display a message confirming the special coin was collected.
    	System.out.println("Super Coin collected! +3 coins");
		}

		// Move the Player
		// Current position becomes Floor (or Goal if player was standing on one)
		// Note: For simplicity, this engine assumes player replaces the cell.
		// If you want "Player on Goal", you'd add a 6th constant.
		board.setCell(playerRow, playerCol, FLOOR);

		playerRow = targetRow;
		playerCol = targetCol;
		board.setCell(playerRow, playerCol, PLAYER);

		board.stepCounter.increaseSteps();

	}
	/**
 	* Returns the total bonus coins collected from Super Coins.
 	*
 	* Each Super Coin gives the player 3 coins.
 	* The GUI can use this method to display the bonus
 	* as part of the player's total coin count.
 	*
 	* @return the number of coins earned from Super Coins
 	*/
	public int getSuperCoinBonus() 
	{
    return superCoinBonus;
	}
	/**
 	* Returns the total number of coins collected by the player.
 	*
 	* Regular coins add 1 to the total.
 	* Super Coins add 3 to the total.
 	*
 	* This method allows the GUI to display the combined
 	* coin count instead of only showing Super Coin bonuses.
 	*
 	* @return the player's total collected coins
 	*/
	public int getTotalCoins()
	{
    return totalCoins;
	}
}
