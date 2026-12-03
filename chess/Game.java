package chess;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Game {
	private static final int[][] ROOK_DIRS = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
	private static final int[][] BISHOP_DIRS = { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };
	private static final int[][] KNIGHT_JUMPS = { { 2, 1 }, { 2, -1 }, { -2, 1 }, { -2, -1 },
			{ 1, 2 }, { 1, -2 }, { -1, 2 }, { -1, -2 } };
	private static final int[][] KING_STEPS = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 },
			{ 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };

	private Board board = new Board();
	private Color turn = Color.WHITE;
	private GameStatus status = GameStatus.IN_PROGRESS;
	private Color winner = null;
	private List<Move> history = new ArrayList<Move>();
	private boolean whiteKingside = true;
	private boolean whiteQueenside = true;
	private boolean blackKingside = true;
	private boolean blackQueenside = true;
	private Position enPassantTarget = null;
	private int halfmoveClock = 0;
	private HashMap<String, Integer> positionCounts = new HashMap<String, Integer>();

	public Game() {
		addPositionCount();
	}

	public boolean makeMove(Move move) {
		if (status != GameStatus.IN_PROGRESS) {
			return false;
		}

		Piece piece = board.getPiece(move.from());
		if (piece == null) {
			return false;
		}
		if (piece.getColor() != turn) {
			return false;
		}

		Move legal = findLegalMove(move);
		if (legal == null) {
			return false;
		}

		boolean isPawn = piece.getType() == PieceType.PAWN;
		boolean isCapture = board.getPiece(legal.to()) != null;
		if (isPawn && legal.to().equals(enPassantTarget)) {
			isCapture = true;
		}

		updateCastlingRights(piece, legal);

		Position nextEnPassant = null;
		if (isPawn && Math.abs(legal.to().getRow() - legal.from().getRow()) == 2) {
			int middleRow = (legal.from().getRow() + legal.to().getRow()) / 2;
			nextEnPassant = new Position(middleRow, legal.from().getCol());
		}

		board.applyMove(legal);
		enPassantTarget = nextEnPassant;

		if (isPawn || isCapture) {
			halfmoveClock = 0;
		} else {
			halfmoveClock++;
		}

		history.add(legal);
		turn = turn.opposite();
		addPositionCount();
		updateStatus();
		return true;
	}

	public List<Move> getLegalMoves(Position from) {
		Piece p = board.getPiece(from);
		if (p == null || p.getColor() != turn || status != GameStatus.IN_PROGRESS) {
			return new ArrayList<Move>();
		}
		return legalMovesFor(from);
	}

	public List<Move> getAllLegalMoves() {
		List<Move> all = new ArrayList<Move>();
		if (status != GameStatus.IN_PROGRESS) {
			return all;
		}
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				Position pos = new Position(r, c);
				Piece p = board.getPiece(pos);
				if (p != null && p.getColor() == turn) {
					all.addAll(legalMovesFor(pos));
				}
			}
		}
		return all;
	}

	public boolean isInCheck() {
		return isInCheck(turn);
	}

	public void resign(Color who) {
		if (status != GameStatus.IN_PROGRESS) {
			return;
		}
		status = GameStatus.RESIGNED;
		winner = who.opposite();
	}

	public Color getTurn() {
		return turn;
	}
	public GameStatus getStatus() {
		return status;
	}
	public Color getWinner() {
		return winner;
	}
	public Board getBoard() {
		return board;
	}
	public List<Move> getHistory() {
		return new ArrayList<Move>(history);
	}
	private Move findLegalMove(Move requested) {
		List<Move> legal = legalMovesFor(requested.from());
		if (legal.contains(requested)) {
			return requested;
		}
		if (requested.promotion() == null) {
			Move asQueen = new Move(requested.from(), requested.to(), PieceType.QUEEN);
			if (legal.contains(asQueen)) {
				return asQueen;
			}
		}
		return null;
	}

	private List<Move> legalMovesFor(Position from) {
		List<Move> result = new ArrayList<Move>();
		Piece piece = board.getPiece(from);
		if (piece == null) {
			return result;
		}
		Color color = piece.getColor();

		List<Move> candidates = getPossibleMoves(from);
		for (Move m : candidates) {
			Board test = board.copy();
			test.applyMove(m);
			if (!isAttacked(test, test.findKing(color), color.opposite())) {
				result.add(m);
			}
		}
		return result;
	}

	private boolean isInCheck(Color color) {
		return isAttacked(board, board.findKing(color), color.opposite());
	}

	private List<Move> getPossibleMoves(Position from) {
		Piece piece = board.getPiece(from);
		Color color = piece.getColor();
		List<Move> moves = new ArrayList<Move>();

		switch (piece.getType()) {
			case PAWN:
				pawnMoves(from, color, moves);
				break;
			case KNIGHT:
				stepMoves(from, color, KNIGHT_JUMPS, moves);
				break;
			case BISHOP:
				slideMoves(from, color, BISHOP_DIRS, moves);
				break;
			case ROOK:
				slideMoves(from, color, ROOK_DIRS, moves);
				break;
			case QUEEN:
				slideMoves(from, color, ROOK_DIRS, moves);
				slideMoves(from, color, BISHOP_DIRS, moves);
				break;
			case KING:
				stepMoves(from, color, KING_STEPS, moves);
				castlingMoves(from, color, moves);
				break;
		}
		return moves;
	}

	private void pawnMoves(Position from, Color color, List<Move> moves) {
		int dir = 1;
		int startRow = 1;
		if (color == Color.BLACK) {
			dir = -1;
			startRow = 6;
		}
		int nextRow = from.getRow() + dir;

		if (Position.isValid(nextRow, from.getCol())
				&& board.getPiece(new Position(nextRow, from.getCol())) == null) {
			addPawnMove(from, new Position(nextRow, from.getCol()), color, moves);

			int twoRow = from.getRow() + 2 * dir;
			if (from.getRow() == startRow && board.getPiece(new Position(twoRow, from.getCol())) == null) {
				moves.add(new Move(from, new Position(twoRow, from.getCol())));
			}
		}

		int[] sides = { -1, 1 };
		for (int dc : sides) {
			int c = from.getCol() + dc;
			if (!Position.isValid(nextRow, c)) {
				continue;
			}
			Position target = new Position(nextRow, c);
			Piece t = board.getPiece(target);
			if (t != null && t.getColor() != color) {
				addPawnMove(from, target, color, moves);
			} else if (t == null && target.equals(enPassantTarget)) {
				moves.add(new Move(from, target));
			}
		}
	}

	private void addPawnMove(Position from, Position to, Color color, List<Move> moves) {
		int lastRow = 7;
		if (color == Color.BLACK) {
			lastRow = 0;
		}
		if (to.getRow() == lastRow) {
			moves.add(new Move(from, to, PieceType.QUEEN));
			moves.add(new Move(from, to, PieceType.ROOK));
			moves.add(new Move(from, to, PieceType.BISHOP));
			moves.add(new Move(from, to, PieceType.KNIGHT));
		} else {
			moves.add(new Move(from, to));
		}
	}

	private void stepMoves(Position from, Color color, int[][] offsets, List<Move> moves) {
		for (int[] o : offsets) {
			int r = from.getRow() + o[0];
			int c = from.getCol() + o[1];
			if (!Position.isValid(r, c)) {
				continue;
			}
			Position to = new Position(r, c);
			Piece t = board.getPiece(to);
			if (t == null || t.getColor() != color) {
				moves.add(new Move(from, to));
			}
		}
	}

	private void slideMoves(Position from, Color color, int[][] dirs, List<Move> moves) {
		for (int[] d : dirs) {
			int r = from.getRow() + d[0];
			int c = from.getCol() + d[1];
			while (Position.isValid(r, c)) {
				Position to = new Position(r, c);
				Piece t = board.getPiece(to);
				if (t == null) {
					moves.add(new Move(from, to));
				} else {
					if (t.getColor() != color) {
						moves.add(new Move(from, to));
					}
					break;
				}
				r = r + d[0];
				c = c + d[1];
			}
		}
	}

	private void castlingMoves(Position from, Color color, List<Move> moves) {
		int row = 0;
		boolean kingside = whiteKingside;
		boolean queenside = whiteQueenside;
		if (color == Color.BLACK) {
			row = 7;
			kingside = blackKingside;
			queenside = blackQueenside;
		}
		if (from.getRow() != row || from.getCol() != 4) {
			return;
		}
		Color enemy = color.opposite();
		if (isAttacked(board, from, enemy)) {
			return;
		}
		if (kingside && hasRook(row, 7, color) && isEmpty(row, 5) && isEmpty(row, 6)
				&& !isAttacked(board, new Position(row, 5), enemy)
				&& !isAttacked(board, new Position(row, 6), enemy)) {
			moves.add(new Move(from, new Position(row, 6)));
		}
		if (queenside && hasRook(row, 0, color) && isEmpty(row, 1) && isEmpty(row, 2) && isEmpty(row, 3)
				&& !isAttacked(board, new Position(row, 3), enemy)
				&& !isAttacked(board, new Position(row, 2), enemy)) {
			moves.add(new Move(from, new Position(row, 2)));
		}
	}

	private boolean isEmpty(int row, int col) {
		return board.getPiece(new Position(row, col)) == null;
	}

	private boolean hasRook(int row, int col, Color color) {
		Piece p = board.getPiece(new Position(row, col));
		return p != null && p.getColor() == color && p.getType() == PieceType.ROOK;
	}

	private boolean isAttacked(Board b, Position square, Color by) {
		int r = square.getRow();
		int c = square.getCol();

		int pawnRow = r - 1;
		if (by == Color.BLACK) {
			pawnRow = r + 1;
		}
		if (isPiece(b, pawnRow, c - 1, by, PieceType.PAWN) || isPiece(b, pawnRow, c + 1, by, PieceType.PAWN)) {
			return true;
		}

		for (int[] o : KNIGHT_JUMPS) {
			if (isPiece(b, r + o[0], c + o[1], by, PieceType.KNIGHT)) {
				return true;
			}
		}

		for (int[] o : KING_STEPS) {
			if (isPiece(b, r + o[0], c + o[1], by, PieceType.KING)) {
				return true;
			}
		}
		if (attackedAlongLines(b, r, c, by, ROOK_DIRS, PieceType.ROOK)) {
			return true;
		}
		if (attackedAlongLines(b, r, c, by, BISHOP_DIRS, PieceType.BISHOP)) {
			return true;
		}
		return false;
	}

	private boolean attackedAlongLines(Board b, int r, int c, Color by, int[][] dirs, PieceType slider) {
		for (int[] d : dirs) {
			int rr = r + d[0];
			int cc = c + d[1];
			while (Position.isValid(rr, cc)) {
				Piece p = b.getPiece(new Position(rr, cc));
				if (p != null) {
					if (p.getColor() == by && (p.getType() == slider || p.getType() == PieceType.QUEEN)) {
						return true;
					}
					break;
				}
				rr = rr + d[0];
				cc = cc + d[1];
			}
		}
		return false;
	}

	private boolean isPiece(Board b, int row, int col, Color color, PieceType type) {
		if (!Position.isValid(row, col)) {
			return false;
		}
		Piece p = b.getPiece(new Position(row, col));
		return p != null && p.getColor() == color && p.getType() == type;
	}

	private void updateCastlingRights(Piece piece, Move m) {
		if (piece.getType() == PieceType.KING) {
			if (piece.getColor() == Color.WHITE) {
				whiteKingside = false;
				whiteQueenside = false;
			} else {
				blackKingside = false;
				blackQueenside = false;
			}
		}

		Position[] squares = { m.from(), m.to() };
		for (Position p : squares) {
			if (p.getRow() == 0 && p.getCol() == 0) {
				whiteQueenside = false;
			}
			if (p.getRow() == 0 && p.getCol() == 7) {
				whiteKingside = false;
			}
			if (p.getRow() == 7 && p.getCol() == 0) {
				blackQueenside = false;
			}
			if (p.getRow() == 7 && p.getCol() == 7) {
				blackKingside = false;
			}
		}
	}

	private void updateStatus() {
		boolean hasMove = !getAllLegalMoves().isEmpty();
		if (!hasMove) {
			if (isInCheck(turn)) {
				status = GameStatus.CHECKMATE;
				winner = turn.opposite();
			} else {
				status = GameStatus.STALEMATE;
			}
		} else if (halfmoveClock >= 100 || insufficientMaterial() || positionCounts.get(positionKey()) >= 3) {
			status = GameStatus.DRAW;
		}
	}

	private boolean insufficientMaterial() {
		int others = 0;
		PieceType last = null;
		for (int r = 0; r < 8; r++) {
			for (int c = 0; c < 8; c++) {
				Piece p = board.getPiece(new Position(r, c));
				if (p != null && p.getType() != PieceType.KING) {
					others++;
					last = p.getType();
				}
			}
		}
		if (others == 0) {
			return true;
		}
		return others == 1 && (last == PieceType.BISHOP || last == PieceType.KNIGHT);
	}

	private String positionKey() {
		String key = board.placementKey() + turn;
		if (whiteKingside) {
			key = key + "K";
		}
		if (whiteQueenside) {
			key = key + "Q";
		}
		if (blackKingside) {
			key = key + "k";
		}
		if (blackQueenside) {
			key = key + "q";
		}
		if (enPassantTarget == null) {
			key = key + "-";
		} else {
			key = key + enPassantTarget.toString();
		}
		return key;
	}

	private void addPositionCount() {
		String key = positionKey();
		if (positionCounts.containsKey(key)) {
			positionCounts.put(key, positionCounts.get(key) + 1);
		} else {
			positionCounts.put(key, 1);
		}
	}
}
