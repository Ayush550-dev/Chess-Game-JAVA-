package com.ayush.chessserver;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_accounts")
public class PlayerAccount {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, unique = true, length = 20)
	private String username;

	@Column(nullable = false, length = 100)
	private String passwordSalt;

	@Column(nullable = false, length = 100)
	private String passwordHash;

	@Column(length = 36)
	private String sessionToken;

	private LocalDateTime sessionExpiresAt;

	public PlayerAccount() {
	}

	public Integer getId() { return id; }
	public void setId(Integer id) { this.id = id; }
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getPasswordSalt() { return passwordSalt; }
	public void setPasswordSalt(String passwordSalt) { this.passwordSalt = passwordSalt; }
	public String getPasswordHash() { return passwordHash; }
	public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
	public String getSessionToken() { return sessionToken; }
	public void setSessionToken(String sessionToken) { this.sessionToken = sessionToken; }
	public LocalDateTime getSessionExpiresAt() { return sessionExpiresAt; }
	public void setSessionExpiresAt(LocalDateTime sessionExpiresAt) { this.sessionExpiresAt = sessionExpiresAt; }
}
