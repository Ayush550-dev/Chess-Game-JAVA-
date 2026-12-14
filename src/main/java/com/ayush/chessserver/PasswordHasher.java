package com.ayush.chessserver;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordHasher {
	private static final int SALT_SIZE = 16;
	private static final int HASH_SIZE = 256;
	private static final int ITERATIONS = 600000;
	private final SecureRandom random = new SecureRandom();

	public String createSalt() {
		byte[] salt = new byte[SALT_SIZE];
		random.nextBytes(salt);
		return Base64.getEncoder().encodeToString(salt);
	}

	public String hashPassword(String password, String saltText) {
		char[] passwordCharacters = password.toCharArray();
		byte[] salt = Base64.getDecoder().decode(saltText);
		PBEKeySpec keySpec = new PBEKeySpec(passwordCharacters, salt, ITERATIONS, HASH_SIZE);
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			byte[] hash = factory.generateSecret(keySpec).getEncoded();
			return Base64.getEncoder().encodeToString(hash);
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Password hashing is not available", e);
		} finally {
			keySpec.clearPassword();
			java.util.Arrays.fill(passwordCharacters, '\0');
		}
	}

	public boolean passwordMatches(String password, String salt, String expectedHash) {
		String actualHash = hashPassword(password, salt);
		byte[] actualBytes = Base64.getDecoder().decode(actualHash);
		byte[] expectedBytes = Base64.getDecoder().decode(expectedHash);
		return MessageDigest.isEqual(actualBytes, expectedBytes);
	}
}
