package chess;

public class Move {
	private Position from;
	private Position to;
	private PieceType promotion;

	public Move(Position from, Position to) {
		this.from = from;
		this.to = to;
		this.promotion = null;
	}

	public Move(Position from, Position to, PieceType promotion) {
		this.from = from;
		this.to = to;
		this.promotion = promotion;
	}

	public Position from() {
		return from;
	}

	public Position to() {
		return to;
	}

	public PieceType promotion() {
		return promotion;
	}

	public static Move parse(String s) {
		s = s.replace(" ", "").toLowerCase();
		if (s.length() != 4 && s.length() != 5) {
			throw new IllegalArgumentException("Bad move: " + s);
		}
		Position from = Position.parse(s.substring(0, 2));
		Position to = Position.parse(s.substring(2, 4));
		PieceType promo = null;
		if (s.length() == 5) {
			char p = s.charAt(4);
			if (p == 'q') {
				promo = PieceType.QUEEN;
			} else if (p == 'r') {
				promo = PieceType.ROOK;
			} else if (p == 'b') {
				promo = PieceType.BISHOP;
			} else if (p == 'n') {
				promo = PieceType.KNIGHT;
			} else {
				throw new IllegalArgumentException("Bad promotion piece: " + p);
			}
		}
		return new Move(from, to, promo);
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Move)) {
			return false;
		}
		Move m = (Move) o;
		return from.equals(m.from) && to.equals(m.to) && promotion == m.promotion;
	}

	@Override
	public int hashCode() {
		return from.hashCode() * 64 + to.hashCode();
	}

	@Override
	public String toString() {
		String p = "";
		if (promotion == PieceType.QUEEN) {
			p = "q";
		} else if (promotion == PieceType.ROOK) {
			p = "r";
		} else if (promotion == PieceType.BISHOP) {
			p = "b";
		} else if (promotion == PieceType.KNIGHT) {
			p = "n";
		}
		return from.toString() + to.toString() + p;
	}
}
