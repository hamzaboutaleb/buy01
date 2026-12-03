package com.buy01.user.services;

import com.buy01.user.dto.ProfileResponse;
import com.buy01.user.repository.UserAccountRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ProfileService {

    private final UserAccountRepository accounts;

    public ProfileResponse getProfile(String accountId) {
        var account = accounts.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found."));
        return new ProfileResponse(account.id(), account.email(), account.role());
    }
}
