package com.ayush.chessserver;

public class CreateMatchRequest {
	private String opponentUsername;
	private Long timeMillis;
	private Long incrementMillis;

	public CreateMatchRequest() {
	}

	public String getOpponentUsername() { return opponentUsername; }
	public void setOpponentUsername(String opponentUsername) { this.opponentUsername = opponentUsername; }

	public Long getTimeMillis() {
		return timeMillis;
	}

	public void setTimeMillis(Long timeMillis) {
		this.timeMillis = timeMillis;
	}

	public Long getIncrementMillis() {
		return incrementMillis;
	}

	public void setIncrementMillis(Long incrementMillis) {
		this.incrementMillis = incrementMillis;
	}
}
