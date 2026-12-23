package com.buy01.user.services;

import com.buy01.user.dto.ProfileResponse;
import com.buy01.user.dto.UpdateProfileRequest;
import com.buy01.user.model.UserAccount;
import com.buy01.user.model.UserRole;
import com.buy01.user.repository.UserAccountRepository;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class ProfileService {

    private final UserAccountRepository accounts;
    private final MongoTemplate mongo;
    private final MediaClient media;
    private final SellerContent sellerContent;

    public ProfileResponse getProfile(String accountId) {
        return toProfile(findAccount(accountId));
    }

    public ProfileResponse updateDetails(String accountId, UpdateProfileRequest request) {
        if (request.name() == null && request.email() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Provide a name or an email.");
        }
        var changes = new Update();
        if (request.name() != null) {
            changes.set("name", request.name().strip());
        }
        if (request.email() != null) {
            changes.set("email", UserAccount.normalizeEmail(request.email()));
        }
        return updateProfile(accountId, changes);
    }

    public ProfileResponse updateAvatar(String accountId, MultipartFile avatar) {
        requireSeller(accountId);
        String url = media.uploadAvatar(accountId, avatar);
        return updateProfile(accountId, Update.update("avatarUrl", url));
    }

    public ProfileResponse removeAvatar(String accountId) {
        requireSeller(accountId);
        return updateProfile(accountId, new Update().unset("avatarUrl"));
    }

    public void deleteAccount(String accountId) {
        if (findAccount(accountId).role() == UserRole.SELLER) {
            sellerContent.deleteAll(accountId);
        }
        accounts.deleteById(accountId);
    }

    private void requireSeller(String accountId) {
        if (findAccount(accountId).role() != UserRole.SELLER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only sellers can manage avatars.");
        }
    }

    private UserAccount findAccount(String accountId) {
        return accounts.findById(accountId).orElseThrow(this::accountNotFound);
    }

    private ProfileResponse updateProfile(String accountId, Update changes) {
        var query = Query.query(Criteria.where("id").is(accountId));
        var options = FindAndModifyOptions.options().returnNew(true);
        var updated = mongo.findAndModify(query, changes, options, UserAccount.class);
        if (updated == null) {
            throw accountNotFound();
        }
        return toProfile(updated);
    }

    private ProfileResponse toProfile(UserAccount account) {
        return new ProfileResponse(
                account.id(), account.name(), account.email(), account.role(), account.avatarUrl());
    }

    private ResponseStatusException accountNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found.");
    }
}
