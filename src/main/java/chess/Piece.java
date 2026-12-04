package chess;

public class Piece {
	private Color color;
	private PieceType type;

	public Piece(Color color, PieceType type) {
		this.color = color;
		this.type = type;
	}

	public Color getColor() {
		return color;
	}

	public PieceType getType() {
		return type;
	}

	public char getSymbol() {
		char c = 'p';
		switch (type) {
			case PAWN:
				c = 'p';
				break;
			case KNIGHT:
				c = 'n';
				break;
			case BISHOP:
				c = 'b';
				break;
			case ROOK:
				c = 'r';
				break;
			case QUEEN:
				c = 'q';
				break;
			case KING:
				c = 'k';
				break;
		}
		if (color == Color.WHITE) {
			return Character.toUpperCase(c);
		}
		return c;
	}
}
