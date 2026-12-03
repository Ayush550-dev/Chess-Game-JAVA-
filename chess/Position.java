package chess;

public class Position {
	private int row;
	private int col;

	public Position(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public int getRow() {
		return row;
	}

	public int getCol() {
		return col;
	}

	public static boolean isValid(int row, int col) {
		return row >= 0 && row < 8 && col >= 0 && col < 8;
	}

	public static Position parse(String s) {
		if (s == null || s.length() != 2) {
			throw new IllegalArgumentException("Bad square: " + s);
		}
		int col = Character.toLowerCase(s.charAt(0)) - 'a';
		int row = s.charAt(1) - '1';
		if (!isValid(row, col)) {
			throw new IllegalArgumentException("Bad square: " + s);
		}
		return new Position(row, col);
	}

	@Override
	public boolean equals(Object o) {
		if (!(o instanceof Position)) {
			return false;
		}
		Position p = (Position) o;
		return p.row == row && p.col == col;
	}

	@Override
	public int hashCode() {
		return row * 8 + col;
	}

	@Override
	public String toString() {
		return "" + (char) ('a' + col) + (char) ('1' + row);
	}
}
