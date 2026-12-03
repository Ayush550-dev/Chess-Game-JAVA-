package chess;

import java.util.Scanner;

public class Main {
	public static void main(String[] args) {
		Game game = new Game();
		Scanner in = new Scanner(System.in);

		System.out.println("Type moves like e2e4 (or e7e8q to promote). Commands: resign, quit.\n");

		while (game.getStatus() == GameStatus.IN_PROGRESS) {
			System.out.println(game.getBoard());
			String msg = game.getTurn() + " to move";
			if (game.isInCheck()) {
				msg = msg + "  (CHECK!)";
			}
			System.out.println(msg + ":");

			if (!in.hasNextLine()) {
				return;
			}
			String line = in.nextLine().trim();

			if (line.equalsIgnoreCase("quit")) {
				return;
			}
			if (line.equalsIgnoreCase("resign")) {
				game.resign(game.getTurn());
				break;
			}

			try {
				if (!game.makeMove(Move.parse(line))) {
					System.out.println("Illegal move, try again.\n");
				}
			} catch (IllegalArgumentException e) {
				System.out.println(e.getMessage() + "\n");
			}
		}

		System.out.println(game.getBoard());
		String result = "Game over: " + game.getStatus();
		if (game.getWinner() != null) {
			result = result + " - " + game.getWinner() + " wins";
		}
		System.out.println(result);
	}
}
