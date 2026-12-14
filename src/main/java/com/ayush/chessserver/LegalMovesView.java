package com.ayush.chessserver;

import java.util.List;

public class LegalMovesView {
	private final String square;
	private final List<String> moves;

	public LegalMovesView(String square, List<String> moves) {
		this.square = square;
		this.moves = moves;
	}

	public String getSquare() {
		return square;
	}

	public List<String> getMoves() {
		return moves;
	}
}
