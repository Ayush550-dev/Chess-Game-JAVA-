package chess;

// Simple console test for the match layer. Run it and look for FAIL lines.
public class MatchTest {

	static int failed = 0;

	static void check(boolean ok, String name) {
		if (ok) {
			System.out.println("PASS " + name);
		} else {
			System.out.println("FAIL " + name);
			failed++;
		}
	}

	public static void main(String[] args) throws InterruptedException {
		Player ayush = new Player(1, "Ayush");
		Player rahul = new Player(2, "Rahul");
		Player stranger = new Player(3, "Stranger");
		MatchManager manager = new MatchManager();

		//turns and players
		Match m = manager.createMatch(ayush, rahul, 180000, 0); // 3 minutes
		check(manager.getMatch(m.getId()) == m, "manager finds the match by id");
		check(manager.getMatch(999) == null, "unknown id gives null");
		check(!m.makeMove(rahul, Move.parse("e7e5")), "black cannot move first");
		check(!m.makeMove(stranger, Move.parse("e2e4")), "player outside the match is rejected");
		check(m.makeMove(ayush, Move.parse("e2e4")), "white plays e2e4");
		check(!m.makeMove(ayush, Move.parse("d2d4")), "white cannot move twice in a row");
		check(!m.makeMove(rahul, Move.parse("e7e3")), "illegal move rejected");
		check(m.makeMove(rahul, Move.parse("e7e5")), "black plays e7e5");

		//first move is free, then clocks run
		check(m.getTimeLeft(Color.WHITE) > 179000, "white clock barely used after first move");
		Thread.sleep(300);
		check(m.getTimeLeft(Color.WHITE) < 179800, "white clock is running on white's turn");
		check(m.getTimeLeft(Color.BLACK) > 179000, "black clock is not running on white's turn");

		//resign
		check(m.resign(rahul), "black resigns");
		check(m.getStatus() == GameStatus.RESIGNED, "status is RESIGNED");
		check(m.getWinner() == Color.WHITE, "white wins after black resigns");
		check(!m.makeMove(ayush, Move.parse("g1f3")), "no moves after game is over");

		//timeout
		Match t = manager.createMatch(ayush, rahul, 1000, 0); // 1 second
		check(t.makeMove(ayush, Move.parse("e2e4")), "timeout match: white moves");
		Thread.sleep(1200);
		check(!t.makeMove(rahul, Move.parse("e7e5")), "black too late, move rejected");
		check(t.getStatus() == GameStatus.TIMEOUT, "status is TIMEOUT");
		check(t.getWinner() == Color.WHITE, "white wins when black runs out of time");
		check(t.getTimeLeft(Color.BLACK) == 0, "black has 0 time left");

		//increment
		Match inc = manager.createMatch(ayush, rahul, 10000, 5000); // 10 seconds + 5 per move
		inc.makeMove(ayush, Move.parse("e2e4"));
		inc.makeMove(rahul, Move.parse("e7e5"));
		long blackTime = inc.getTimeLeft(Color.BLACK);
		check(blackTime > 14800 && blackTime <= 15000, "black got 5 seconds added after moving");
		inc.makeMove(ayush, Move.parse("g1f3"));
		long whiteTime = inc.getTimeLeft(Color.WHITE);
		check(whiteTime > 14800 && whiteTime <= 15000, "white got 5 seconds added after moving");

		//checkmate stops the clock
		Match mate = manager.createMatch(ayush, rahul, 60000, 0);
		mate.makeMove(ayush, Move.parse("f2f3"));
		mate.makeMove(rahul, Move.parse("e7e5"));
		mate.makeMove(ayush, Move.parse("g2g4"));
		mate.makeMove(rahul, Move.parse("d8h4"));
		check(mate.getStatus() == GameStatus.CHECKMATE, "fool's mate is checkmate");
		check(mate.getWinner() == Color.BLACK, "black wins by checkmate");
		long before = mate.getTimeLeft(Color.WHITE);
		Thread.sleep(200);
		check(mate.getTimeLeft(Color.WHITE) == before, "clock stopped after checkmate");

		//same player on both sides
		boolean threw = false;
		try {
			manager.createMatch(ayush, ayush, 1000, 0);
		} catch (IllegalArgumentException e) {
			threw = true;
		}
		check(threw, "cannot create a match against yourself");

		check(manager.getMatchCount() == 4, "manager holds 4 matches");
		System.out.println(failed == 0 ? "\nAll tests passed" : "\n" + failed + " test(s) FAILED");
	}
}
