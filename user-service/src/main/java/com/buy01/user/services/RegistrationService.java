package com.buy01.user.services;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.buy01.user.model.UserAccount;
import com.buy01.user.model.UserRole;
import com.buy01.user.repository.UserAccountRepository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class RegistrationService {

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public RegisteredAccount register(String name, String email, String password, UserRole role) {
        if (PasswordPolicy.exceedsBcryptLimit(password)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Password must be at most 72 UTF-8 bytes.");
        }

        String normalizedEmail = UserAccount.normalizeEmail(email);
        String passwordHash = passwordEncoder.encode(password);
        UserAccount account =
                accounts.insert(
                        new UserAccount(
                                null, name.strip(), normalizedEmail, passwordHash, role, null));
        return new RegisteredAccount(account.id(), account.name(), account.email(), account.role());
    }

    public record RegisteredAccount(String id, String name, String email, UserRole role) {}
}
