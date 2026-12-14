package com.ayush.chessserver;

import java.util.List;

import chess.Color;
import chess.GameStatus;

public class MatchView {
	private final int id;
	private final PlayerView white;
	private final PlayerView black;
	private final List<List<String>> board;
	private final Color turn;
	private final GameStatus status;
	private final Color winner;
	private final long whiteTimeMillis;
	private final long blackTimeMillis;
	private final List<String> moves;

	public MatchView(int id, PlayerView white, PlayerView black, List<List<String>> board, Color turn,
			GameStatus status, Color winner, long whiteTimeMillis, long blackTimeMillis, List<String> moves) {
		this.id = id;
		this.white = white;
		this.black = black;
		this.board = board;
		this.turn = turn;
		this.status = status;
		this.winner = winner;
		this.whiteTimeMillis = whiteTimeMillis;
		this.blackTimeMillis = blackTimeMillis;
		this.moves = moves;
	}

	public int getId() { return id; }
	public PlayerView getWhite() { return white; }
	public PlayerView getBlack() { return black; }
	public List<List<String>> getBoard() { return board; }
	public Color getTurn() { return turn; }
	public GameStatus getStatus() { return status; }
	public Color getWinner() { return winner; }
	public long getWhiteTimeMillis() { return whiteTimeMillis; }
	public long getBlackTimeMillis() { return blackTimeMillis; }
	public List<String> getMoves() { return moves; }
}
