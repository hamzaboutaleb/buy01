package com.buy01.user.services;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.buy01.user.config.JwtProperties;
import com.buy01.user.model.UserAccount;
import com.buy01.user.repository.UserAccountRepository;

@Service
public class LoginService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password.";

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwt;
    private final String dummyPasswordHash;

    LoginService(UserAccountRepository accounts, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder, JwtProperties jwt) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwt = jwt;
        this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public AccessToken login(String email, String password) {
        UserAccount account = authenticate(email, password);
        return issueToken(account);
    }

    private UserAccount authenticate(String email, String password) {
        if (PasswordPolicy.exceedsBcryptLimit(password)) {
            throw new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        }

        UserAccount account = accounts.findByEmail(UserAccount.normalizeEmail(email)).orElse(null);
        // Perform a BCrypt check even when the email is unknown.
        String passwordHash = account == null ? dummyPasswordHash : account.passwordHash();
        if (!passwordEncoder.matches(password, passwordHash) || account == null) {
            throw new BadCredentialsException(INVALID_CREDENTIALS_MESSAGE);
        }
        return account;
    }

    private AccessToken issueToken(UserAccount account) {
        Instant issuedAt = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwt.issuer())
                .audience(List.of(jwt.audience()))
                .subject(account.id())
                .claim("role", account.role().name())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(TOKEN_LIFETIME))
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        return new AccessToken(token, TOKEN_LIFETIME.toSeconds());
    }

    public record AccessToken(String value, long expiresIn) {
    }
}
