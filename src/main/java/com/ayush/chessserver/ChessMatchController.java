package com.ayush.chessserver;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import chess.Board;
import chess.Color;
import chess.Game;
import chess.Match;
import chess.Move;
import chess.Piece;
import chess.Player;
import chess.Position;

@RestController
@RequestMapping("/matches")
public class ChessMatchController {
	private static final long DEFAULT_TIME_MILLIS = 5 * 60 * 1000L;
	private static final long MAX_TIME_MILLIS = 24 * 60 * 60 * 1000L;
	private final ChessMatchService matchService;
	private final AccountService accountService;

	public ChessMatchController(ChessMatchService matchService, AccountService accountService) {
		this.matchService = matchService;
		this.accountService = accountService;
	}

	@PostMapping
	public MatchView createMatch(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
			@RequestBody CreateMatchRequest request) {
		PlayerAccount creator = requireAccount(authorization);
		if (request == null || isBlank(request.getOpponentUsername())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter the other player's username");
		}
		PlayerAccount opponent = accountService.findByUsername(request.getOpponentUsername());
		if (opponent == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No account found with that username");
		}
		if (creator.getId().equals(opponent.getId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose another player for the match");
		}

		long time = DEFAULT_TIME_MILLIS;
		if (request.getTimeMillis() != null) {
			time = request.getTimeMillis();
		}
		long increment = 0;
		if (request.getIncrementMillis() != null) {
			increment = request.getIncrementMillis();
		}
		if (time <= 0 || time > MAX_TIME_MILLIS || increment < 0 || increment > MAX_TIME_MILLIS) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Clock settings are invalid");
		}

		Player white = new Player(creator.getId(), creator.getUsername());
		Player black = new Player(opponent.getId(), opponent.getUsername());
		Match match = matchService.createMatch(white, black, time, increment);
		return makeView(match);
	}

	@GetMapping
	public List<MatchView> getMyMatches(
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		List<Match> matches = matchService.getAllMatches();
		List<MatchView> myMatches = new ArrayList<MatchView>();
		for (int i = 0; i < matches.size(); i++) {
			Match match = matches.get(i);
			if (match.getWhitePlayer().getId() == account.getId()
					|| match.getBlackPlayer().getId() == account.getId()) {
				myMatches.add(makeView(match));
			}
		}
		return myMatches;
	}

	@GetMapping("/{id}")
	public MatchView getMatch(@PathVariable("id") int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		Match match = findMatch(id);
		requirePlayer(match, account);
		return makeView(match);
	}

	@GetMapping("/{id}/moves")
	public LegalMovesView getLegalMoves(@PathVariable("id") int id, @RequestParam("square") String square,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		Match match = findMatch(id);
		requirePlayer(match, account);
		match.checkTimeout();
		Position position;
		try {
			position = Position.parse(square);
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
		List<Move> legalMoves;
		synchronized (match) {
			legalMoves = match.getGame().getLegalMoves(position);
		}
		List<String> moveNames = new ArrayList<String>();
		for (int i = 0; i < legalMoves.size(); i++) {
			moveNames.add(legalMoves.get(i).toString());
		}
		return new LegalMovesView(position.toString(), moveNames);
	}

	@PostMapping("/{id}/move")
	public MatchView makeMove(@PathVariable("id") int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
			@RequestBody MoveRequest request) {
		PlayerAccount account = requireAccount(authorization);
		Match match = findMatch(id);
		Player player = requirePlayer(match, account);
		if (request == null || isBlank(request.getMove())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a move such as e2e4");
		}
		Move move;
		try {
			move = Move.parse(request.getMove());
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
		if (!match.makeMove(player, move)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Move was rejected");
		}
		return makeView(match);
	}

	@PostMapping("/{id}/resign")
	public MatchView resign(@PathVariable("id") int id,
			@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		Match match = findMatch(id);
		Player player = requirePlayer(match, account);
		if (!match.resign(player)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Game is already over");
		}
		return makeView(match);
	}

	private PlayerAccount requireAccount(String authorization) {
		PlayerAccount account = accountService.getAccountFromToken(authorization);
		if (account == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
		}
		return account;
	}

	private Player requirePlayer(Match match, PlayerAccount account) {
		if (match.getWhitePlayer().getId() == account.getId()) {
			return match.getWhitePlayer();
		}
		if (match.getBlackPlayer().getId() == account.getId()) {
			return match.getBlackPlayer();
		}
		throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not playing in this match");
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	private Match findMatch(int id) {
		Match match = matchService.getMatch(id);
		if (match == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Match was not found");
		}
		return match;
	}

	private MatchView makeView(Match match) {
		synchronized (match) {
			Game game = match.getGame();
			Board board = game.getBoard();
			List<List<String>> rows = new ArrayList<List<String>>();
			for (int row = 7; row >= 0; row--) {
				List<String> squares = new ArrayList<String>();
				for (int col = 0; col < 8; col++) {
					Piece piece = board.getPiece(new Position(row, col));
					if (piece == null) {
						squares.add(".");
					} else {
						squares.add(String.valueOf(piece.getSymbol()));
					}
				}
				rows.add(squares);
			}

			List<Move> history = game.getHistory();
			List<String> moveNames = new ArrayList<String>();
			for (int i = 0; i < history.size(); i++) {
				moveNames.add(history.get(i).toString());
			}
			PlayerView white = new PlayerView(match.getWhitePlayer().getId(), match.getWhitePlayer().getName());
			PlayerView black = new PlayerView(match.getBlackPlayer().getId(), match.getBlackPlayer().getName());
			return new MatchView(match.getId(), white, black, rows, game.getTurn(), match.getStatus(), match.getWinner(),
					match.getTimeLeft(Color.WHITE), match.getTimeLeft(Color.BLACK), moveNames);
		}
	}
}
