package com.ayush.chessserver;

public class PlayerView {
	private final int id;
	private final String name;

	public PlayerView(int id, String name) {
		this.id = id;
		this.name = name;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}
}
