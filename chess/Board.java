package chess;

public class Board {
	private Piece[][] grid = new Piece[8][8];

	public Board() {
		PieceType[] back = { PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
				PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK };
		for (int c = 0; c < 8; c++) {
			grid[0][c] = new Piece(Color.WHITE, back[c]);
			grid[1][c] = new Piece(Color.WHITE, PieceType.PAWN);
			grid[6][c] = new Piece(Color.BLACK, PieceType.PAWN);
			grid[7][c] = new Piece(Color.BLACK, back[c]);
		}
	}
	public Board copy() {
		Board b = new Board();
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				b.grid[r][c] = grid[r][c];
			}
		}
		return b;
	}

	public Piece getPiece(Position p) {
		return grid[p.getRow()][p.getCol()];
	}
	public void setPiece(Position p, Piece piece) {
		grid[p.getRow()][p.getCol()] = piece;
	}
	public Position findKing(Color color) {
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				Piece p = grid[r][c];
				if (p != null && p.getColor() == color && p.getType() == PieceType.KING) {
					return new Position(r, c);
				}
			}
		}
		return null;
	}

	public void applyMove(Move m) {
		Piece piece = getPiece(m.from());
		int colChange = m.to().getCol() - m.from().getCol();
		if (piece.getType() == PieceType.PAWN && colChange != 0 && getPiece(m.to()) == null) {
			setPiece(new Position(m.from().getRow(), m.to().getCol()), null);
		}
		if (piece.getType() == PieceType.KING && Math.abs(colChange) == 2) {
			int row = m.from().getRow();
			int rookFromCol = 0;
			int rookToCol = 3;
			if (colChange > 0) {
				rookFromCol = 7;
				rookToCol = 5;
			}
			Position rookFrom = new Position(row, rookFromCol);
			Position rookTo = new Position(row, rookToCol);
			setPiece(rookTo, getPiece(rookFrom));
			setPiece(rookFrom, null);
		}

		Piece landing = piece;
		if (m.promotion() != null) {
			landing = new Piece(piece.getColor(), m.promotion());
		}
		setPiece(m.to(), landing);
		setPiece(m.from(), null);
	}

	public String placementKey() {
		String s = "";
		for (int r = 7; r >= 0; r--) {
			for (int c = 0; c < 8; c++) {
				if (grid[r][c] == null) {
					s = s + ".";
				} else {
					s = s + grid[r][c].getSymbol();
				}
			}
		}
		return s;
	}

	@Override
	public String toString() {
		String s = "";
		for (int r = 7; r >= 0; r--) {
			s = s + (r + 1) + "  ";
			for (int c = 0; c < 8; c++) {
				if (grid[r][c] == null) {
					s = s + ". ";
				} else {
					s = s + grid[r][c].getSymbol() + " ";
				}
			}
			s = s + "\n";
		}
		s = s + "\n   a b c d e f g h\n";
		return s;
	}
}
