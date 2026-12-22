package com.buy01.user.repository;

import java.util.Optional;

import com.buy01.user.model.UserAccount;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserAccountRepository extends MongoRepository<UserAccount, String> {
    Optional<UserAccount> findByEmail(String email);

    boolean existsByIdAndAvatarUrl(String id, String avatarUrl);
}
