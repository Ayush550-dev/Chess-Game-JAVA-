package chess;

// One game between two players, with a clock.
// Game only knows the chess rules. Match adds: who the players are and the time limit.
// Methods are synchronized because the server will have several threads
// (two players can send requests at the same time).
public class Match {
	private int id;
	private Player whitePlayer;
	private Player blackPlayer;
	private Game game;
	private Clock clock;

	public Match(int id, Player whitePlayer, Player blackPlayer, long timeMillis, long incrementMillis) {
		if (whitePlayer.equals(blackPlayer)) {
			throw new IllegalArgumentException("A player cannot play against themselves");
		}
		this.id = id;
		this.whitePlayer = whitePlayer;
		this.blackPlayer = blackPlayer;
		this.game = new Game();
		this.clock = new Clock(timeMillis, incrementMillis);
	}

	// A player tries to make a move. Returns false if it is rejected for any reason:
	// not in this match, not their turn, illegal move, game already over, or time ran out.
	public synchronized boolean makeMove(Player player, Move move) {
		checkTimeout();
		if (game.getStatus() != GameStatus.IN_PROGRESS) {
			return false;
		}

		Color color = getColorOf(player);
		if (color == null || color != game.getTurn()) {
			return false;
		}

		boolean ok = game.makeMove(move);
		if (!ok) {
			return false;
		}

		clock.moveMade(color);
		if (game.getStatus() != GameStatus.IN_PROGRESS) {
			clock.stop();
		}
		return true;
	}

	public synchronized boolean resign(Player player) {
		checkTimeout();
		Color color = getColorOf(player);
		if (color == null || game.getStatus() != GameStatus.IN_PROGRESS) {
			return false;
		}
		game.resign(color);
		clock.stop();
		return true;
	}

	// If the player to move has run out of time, ends the game. Returns true if that just happened.
	// (There is no background timer yet, so this is checked whenever someone asks about the match.)
	public synchronized boolean checkTimeout() {
		if (game.getStatus() != GameStatus.IN_PROGRESS) {
			return false;
		}
		Color loser = clock.getTimedOutColor();
		if (loser == null) {
			return false;
		}
		game.timeout(loser);
		clock.stop();
		return true;
	}

	// Which color this player is in this match (null if they are not in it)
	public Color getColorOf(Player player) {
		if (player == null) {
			return null;
		}
		if (player.equals(whitePlayer)) {
			return Color.WHITE;
		}
		if (player.equals(blackPlayer)) {
			return Color.BLACK;
		}
		return null;
	}

	public synchronized GameStatus getStatus() {
		checkTimeout();
		return game.getStatus();
	}

	public synchronized Color getWinner() {
		checkTimeout();
		return game.getWinner();
	}

	public synchronized long getTimeLeft(Color color) {
		return clock.getTimeLeft(color);
	}

	public int getId() {
		return id;
	}

	public Player getWhitePlayer() {
		return whitePlayer;
	}

	public Player getBlackPlayer() {
		return blackPlayer;
	}

	public Game getGame() {
		return game;
	}

	public Clock getClock() {
		return clock;
	}
}
