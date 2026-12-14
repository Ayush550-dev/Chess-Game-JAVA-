package com.ayush.chessserver;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerAccountRepository extends JpaRepository<PlayerAccount, Integer> {
	PlayerAccount findByUsernameIgnoreCase(String username);
	PlayerAccount findBySessionToken(String sessionToken);
}
