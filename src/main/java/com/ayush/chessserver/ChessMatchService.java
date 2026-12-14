package com.ayush.chessserver;

import java.util.List;

import org.springframework.stereotype.Service;

import chess.Match;
import chess.MatchManager;
import chess.Player;

@Service
public class ChessMatchService {
	private final MatchManager matchManager = new MatchManager();

	public Match createMatch(Player white, Player black, long timeMillis, long incrementMillis) {
		return matchManager.createMatch(white, black, timeMillis, incrementMillis);
	}

	public Match getMatch(int id) {
		return matchManager.getMatch(id);
	}

	public List<Match> getAllMatches() {
		return matchManager.getAllMatches();
	}

	public void checkAllTimeouts() {
		List<Match> matches = matchManager.getAllMatches();
		for (int i = 0; i < matches.size(); i++) {
			matches.get(i).checkTimeout();
		}
	}
}
