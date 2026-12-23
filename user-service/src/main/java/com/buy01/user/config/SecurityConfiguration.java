package com.buy01.user.config;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
class SecurityConfiguration {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    RSAPublicKey jwtPublicKey(JwtProperties jwt) throws IOException {
        return readKey(jwt.publicKeyLocation(), RsaKeyConverters.x509());
    }

    @Bean
    JwtEncoder jwtEncoder(JwtProperties jwt, RSAPublicKey publicKey) throws IOException {
        var privateKey = readKey(jwt.privateKeyLocation(), RsaKeyConverters.pkcs8());
        validateKeyPair(publicKey, privateKey);
        return NimbusJwtEncoder.withKeyPair(publicKey, privateKey).build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http.csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(requests ->
                        requests.dispatcherTypeMatchers(DispatcherType.ERROR)
                                .permitAll()
                                .requestMatchers(HttpMethod.POST, "/auth/register", "/auth/login")
                                .permitAll()
                                .requestMatchers(
                                        HttpMethod.GET, "/actuator/health", "/actuator/health/**")
                                .permitAll()
                                .requestMatchers(HttpMethod.GET, "/me")
                                .permitAll()
                                .requestMatchers(HttpMethod.PUT, "/me")
                                .permitAll()
                                .requestMatchers(HttpMethod.DELETE, "/me", "/me/avatar")
                                .permitAll()
                                .requestMatchers(HttpMethod.GET, "/internal/images/usage")
                                .permitAll()
                                .anyRequest()
                                .denyAll())
                .build();
    }

    private static <T> T readKey(Resource location, Converter<InputStream, T> converter)
            throws IOException {
        try (var stream = location.getInputStream()) {
            return converter.convert(stream);
        }
    }

    private static void validateKeyPair(RSAPublicKey publicKey, RSAPrivateKey privateKey) {
        var modulus = publicKey.getModulus();
        if (!modulus.equals(privateKey.getModulus()) || modulus.bitLength() < 2048) {
            throw new IllegalArgumentException(
                    "JWT signing requires a matching RSA key pair of at least 2048 bits.");
        }
    }
}
