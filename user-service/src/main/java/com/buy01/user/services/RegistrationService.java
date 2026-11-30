package com.buy01.user.services;

import java.util.Locale;

import com.buy01.user.model.UserAccount;
import com.buy01.user.model.UserRole;
import com.buy01.user.repository.UserAccountRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    RegistrationService(UserAccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    public RegisteredAccount register(String email, String password, UserRole role) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);
        String passwordHash = passwordEncoder.encode(password);
        UserAccount account = accounts.insert(new UserAccount(null, normalizedEmail, passwordHash, role));
        return new RegisteredAccount(account.id(), account.email(), account.role());
    }

    public record RegisteredAccount(String id, String email, UserRole role) {}
}
