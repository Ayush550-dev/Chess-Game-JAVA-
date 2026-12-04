package chess;

// Chess clock. All times are in milliseconds.
// Like on chess.com, the clock does not run until White has made the first move.
// After that, only the clock of the side to move is running.
public class Clock {
	private long whiteTimeLeft;
	private long blackTimeLeft;
	private long increment; // time added to a player's clock after each of their moves
	private boolean running = false;
	private Color activeColor; // whose clock is ticking right now
	private long lastTick; // last moment we updated the active clock

	public Clock(long timeMillis, long incrementMillis) {
		this.whiteTimeLeft = timeMillis;
		this.blackTimeLeft = timeMillis;
		this.increment = incrementMillis;
	}

	// Call this after every move, with the color of the player who just moved
	public void moveMade(Color mover) {
		if (!running) {
			// First move of the game: it is free, now start the other side's clock
			running = true;
			activeColor = mover.opposite();
			lastTick = System.currentTimeMillis();
			return;
		}

		updateActiveTime();
		if (activeColor == Color.WHITE) {
			whiteTimeLeft = whiteTimeLeft + increment;
		} else {
			blackTimeLeft = blackTimeLeft + increment;
		}
		activeColor = activeColor.opposite();
	}

	// Stops the clock (game is over)
	public void stop() {
		if (running) {
			updateActiveTime();
			running = false;
		}
	}

	// How much time a player has left right now
	public long getTimeLeft(Color color) {
		long time = whiteTimeLeft;
		if (color == Color.BLACK) {
			time = blackTimeLeft;
		}
		if (running && color == activeColor) {
			time = time - (System.currentTimeMillis() - lastTick);
		}
		if (time < 0) {
			time = 0;
		}
		return time;
	}

	// Returns the color that ran out of time, or null if nobody did
	public Color getTimedOutColor() {
		if (!running) {
			return null;
		}
		if (getTimeLeft(activeColor) <= 0) {
			return activeColor;
		}
		return null;
	}

	public boolean isRunning() {
		return running;
	}

	// Takes the time passed since lastTick off the active player's clock
	private void updateActiveTime() {
		long now = System.currentTimeMillis();
		long passed = now - lastTick;
		if (activeColor == Color.WHITE) {
			whiteTimeLeft = whiteTimeLeft - passed;
			if (whiteTimeLeft < 0) {
				whiteTimeLeft = 0;
			}
		} else {
			blackTimeLeft = blackTimeLeft - passed;
			if (blackTimeLeft < 0) {
				blackTimeLeft = 0;
			}
		}
		lastTick = now;
	}
}
