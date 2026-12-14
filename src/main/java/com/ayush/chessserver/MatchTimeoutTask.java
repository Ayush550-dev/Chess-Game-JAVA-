package com.ayush.chessserver;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MatchTimeoutTask {
	private final ChessMatchService matchService;

	public MatchTimeoutTask(ChessMatchService matchService) {
		this.matchService = matchService;
	}

	@Scheduled(fixedRate = 1000)
	public void checkTimeouts() {
		matchService.checkAllTimeouts();
	}
}
