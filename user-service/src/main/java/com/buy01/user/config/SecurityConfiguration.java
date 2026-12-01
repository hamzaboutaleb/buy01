package com.buy01.user.config;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.Resource;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtKeyProperties.class)
class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    JwtEncoder jwtEncoder(JwtKeyProperties keys) throws IOException {
        var publicKey = readKey(keys.publicKeyLocation(), RsaKeyConverters.x509());
        var privateKey = readKey(keys.privateKeyLocation(), RsaKeyConverters.pkcs8());
        validateKeyPair(publicKey, privateKey);
        return NimbusJwtEncoder.withKeyPair(publicKey, privateKey).build();
    }

    private static <T> T readKey(Resource location, Converter<InputStream, T> converter) throws IOException {
        try (var stream = location.getInputStream()) {
            return converter.convert(stream);
        }
    }

    private static void validateKeyPair(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        var modulus = publicKey.getModulus();
        if (!modulus.equals(privateKey.getModulus()) || modulus.bitLength() < 2048) {
            throw new IllegalArgumentException("JWT signing requires a matching RSA key pair of at least 2048 bits.");
        }
    }
}
