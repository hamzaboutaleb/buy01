package com.buy01.product.security;

import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

import lombok.experimental.UtilityClass;

@UtilityClass
public class SellerIdentity {

    public static String requireSeller(String userId, String role) {
        if (!StringUtils.hasText(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authenticated seller identity is required.");
        }
        if (!"SELLER".equals(role)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Seller account required.");
        }
        return userId;
    }
}
