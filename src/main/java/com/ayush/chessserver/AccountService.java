package com.ayush.chessserver;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class AccountService {
	private final PlayerAccountRepository accountRepository;
	private final PasswordHasher passwordHasher = new PasswordHasher();

	public AccountService(PlayerAccountRepository accountRepository) {
		this.accountRepository = accountRepository;
	}

	public AccountResponse register(String username, String password) {
		if (username == null) {
			throw new IllegalArgumentException("Enter a username");
		}
		username = username.trim();
		if (!username.matches("[A-Za-z0-9_]{3,20}")) {
			throw new IllegalArgumentException("Username must be 3 to 20 letters, numbers, or underscores");
		}
		if (password == null || password.length() < 8 || password.length() > 128) {
			throw new IllegalArgumentException("Password must be between 8 and 128 characters");
		}
		if (accountRepository.findByUsernameIgnoreCase(username) != null) {
			throw new IllegalArgumentException("That username is already taken");
		}

		String salt = passwordHasher.createSalt();
		PlayerAccount account = new PlayerAccount();
		account.setUsername(username);
		account.setPasswordSalt(salt);
		account.setPasswordHash(passwordHasher.hashPassword(password, salt));
		accountRepository.save(account);
		return startSession(account);
	}

	public AccountResponse login(String username, String password) {
		if (username == null || password == null) {
			return null;
		}
		PlayerAccount account = accountRepository.findByUsernameIgnoreCase(username.trim());
		if (account == null || !passwordHasher.passwordMatches(password, account.getPasswordSalt(), account.getPasswordHash())) {
			return null;
		}
		return startSession(account);
	}

	public PlayerAccount getAccountFromToken(String authorization) {
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			return null;
		}
		String token = authorization.substring(7).trim();
		if (token.isEmpty()) {
			return null;
		}
		PlayerAccount account = accountRepository.findBySessionToken(token);
		if (account == null) {
			return null;
		}
		if (account.getSessionExpiresAt() == null || account.getSessionExpiresAt().isBefore(LocalDateTime.now())) {
			account.setSessionToken(null);
			account.setSessionExpiresAt(null);
			accountRepository.save(account);
			return null;
		}
		return account;
	}

	public PlayerAccount findByUsername(String username) {
		if (username == null) {
			return null;
		}
		return accountRepository.findByUsernameIgnoreCase(username.trim());
	}

	public void logout(PlayerAccount account) {
		account.setSessionToken(null);
		account.setSessionExpiresAt(null);
		accountRepository.save(account);
	}

	private AccountResponse startSession(PlayerAccount account) {
		String token = UUID.randomUUID().toString();
		account.setSessionToken(token);
		account.setSessionExpiresAt(LocalDateTime.now().plusDays(7));
		accountRepository.save(account);
		return new AccountResponse(account.getId(), account.getUsername(), token);
	}
}
