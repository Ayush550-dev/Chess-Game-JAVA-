package chess;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

public class MatchManager {
	private HashMap<Integer, Match> matches = new HashMap<Integer, Match>();
	private int nextId = 1;

	public synchronized Match createMatch(Player white, Player black, long timeMillis, long incrementMillis) {
		Match match = new Match(nextId, white, black, timeMillis, incrementMillis);
		matches.put(nextId, match);
		nextId++;
		return match;
	}

	public synchronized Match getMatch(int id) {
		return matches.get(id);
	}
	public synchronized List<Match> getAllMatches() {
		return new ArrayList<Match>(matches.values());
	}
	public synchronized void removeMatch(int id) {
		matches.remove(id);
	}
	public synchronized int getMatchCount() {
		return matches.size();
	}
}
