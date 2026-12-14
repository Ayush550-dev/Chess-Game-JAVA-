package com.ayush.chessserver;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/accounts")
public class AccountController {
	private final AccountService accountService;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	@PostMapping("/register")
	public AccountResponse register(@RequestBody AccountCredentialsRequest request) {
		if (request == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a username and password");
		}
		try {
			return accountService.register(request.getUsername(), request.getPassword());
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@PostMapping("/login")
	public AccountResponse login(@RequestBody AccountCredentialsRequest request) {
		if (request == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password is incorrect");
		}
		AccountResponse response = accountService.login(request.getUsername(), request.getPassword());
		if (response == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password is incorrect");
		}
		return response;
	}

	@GetMapping("/me")
	public AccountView me(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		return new AccountView(account.getId(), account.getUsername());
	}

	@PostMapping("/logout")
	public MessageResponse logout(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
		PlayerAccount account = requireAccount(authorization);
		accountService.logout(account);
		return new MessageResponse("Logged out");
	}

	private PlayerAccount requireAccount(String authorization) {
		PlayerAccount account = accountService.getAccountFromToken(authorization);
		if (account == null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in first");
		}
		return account;
	}

}
