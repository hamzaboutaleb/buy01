package com.buy01.gateway.config;

import java.io.IOException;
import java.io.InputStream;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(JwtProperties.class)
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class SecurityConfiguration {

    private static final String ROLE_CLAIM = "role";

    private final JwtProperties jwt;

    @Bean
    ReactiveJwtDecoder jwtDecoder() throws IOException {
        var publicKey = readPublicKey(jwt.publicKeyLocation());
        var decoder = NimbusReactiveJwtDecoder.withPublicKey(publicKey).build();
        decoder.setJwtValidator(createJwtValidator());
        return decoder;
    }

    @Bean
    SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(Customizer.withDefaults())
                .authorizeExchange(exchanges ->
                        exchanges
                                .pathMatchers(HttpMethod.POST, "/auth/register", "/auth/login")
                                .permitAll()
                                .pathMatchers(HttpMethod.GET, "/products", "/products/{id}")
                                .permitAll()
                                .pathMatchers(HttpMethod.GET, "/me/products", "/me/images")
                                .hasRole("SELLER")
                                .pathMatchers(HttpMethod.POST, "/products")
                                .hasRole("SELLER")
                                .pathMatchers(HttpMethod.PUT, "/products/{id}")
                                .hasRole("SELLER")
                                .pathMatchers(HttpMethod.DELETE, "/products/{id}")
                                .hasRole("SELLER")
                                .pathMatchers(HttpMethod.GET, "/media/images/{id}")
                                .permitAll()
                                .pathMatchers(HttpMethod.POST, "/media/images")
                                .hasRole("SELLER")
                                .pathMatchers(HttpMethod.DELETE, "/media/images/{id}")
                                .hasRole("SELLER")
                                .pathMatchers(
                                        HttpMethod.GET, "/actuator/health", "/actuator/health/**")
                                .permitAll()
                                .pathMatchers(HttpMethod.GET, "/me")
                                .authenticated()
                                .pathMatchers(HttpMethod.PUT, "/me")
                                .authenticated()
                                .pathMatchers(HttpMethod.DELETE, "/me")
                                .authenticated()
                                .pathMatchers(HttpMethod.DELETE, "/me/avatar")
                                .hasRole("SELLER")
                                .anyExchange()
                                .denyAll())
                .oauth2ResourceServer(server ->
                        server.jwt(jwt -> jwt.jwtAuthenticationConverter(roleConverter())))
                .build();
    }

    /**
     * Lets the listed websites call the API from a browser. Tokens travel in a header, not a
     * cookie.
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${buy01.cors.allowed-origins}") List<String> allowedOrigins) {
        var cors = new CorsConfiguration();
        cors.setAllowedOrigins(allowedOrigins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
        cors.setAllowedHeaders(List.of(HttpHeaders.AUTHORIZATION, HttpHeaders.CONTENT_TYPE));
        cors.setExposedHeaders(List.of("X-Has-Next"));
        cors.setMaxAge(Duration.ofHours(1));

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }

    private ReactiveJwtAuthenticationConverter roleConverter() {
        var converter = new ReactiveJwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(token ->
                Flux.just(
                        new SimpleGrantedAuthority("ROLE_" + token.getClaimAsString(ROLE_CLAIM))));
        return converter;
    }

    private OAuth2TokenValidator<Jwt> createJwtValidator() {
        return new DelegatingOAuth2TokenValidator<>(
                validateIssuerAndTimestamps(), validateAudience(), validateRequiredClaims());
    }

    private OAuth2TokenValidator<Jwt> validateIssuerAndTimestamps() {
        return JwtValidators.createDefaultWithIssuer(jwt.issuer());
    }

    private OAuth2TokenValidator<Jwt> validateAudience() {
        return new JwtAudienceValidator(jwt.audience());
    }

    private OAuth2TokenValidator<Jwt> validateRequiredClaims() {
        return new DelegatingOAuth2TokenValidator<>(
                validateExpirationClaim(), validateSubjectClaim(), validateRoleClaim());
    }

    private OAuth2TokenValidator<Jwt> validateExpirationClaim() {
        return new JwtClaimValidator<Instant>(JwtClaimNames.EXP, Objects::nonNull);
    }

    private OAuth2TokenValidator<Jwt> validateSubjectClaim() {
        return new JwtClaimValidator<String>(JwtClaimNames.SUB, this::hasText);
    }

    private OAuth2TokenValidator<Jwt> validateRoleClaim() {
        return new JwtClaimValidator<String>(ROLE_CLAIM, this::isSupportedRole);
    }

    private static RSAPublicKey readPublicKey(Resource location) throws IOException {
        return readKey(location, RsaKeyConverters.x509());
    }

    private static <T> T readKey(Resource location, Converter<InputStream, T> converter)
            throws IOException {
        try (var stream = location.getInputStream()) {
            return converter.convert(stream);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private boolean isSupportedRole(String role) {
        return "CLIENT".equals(role) || "SELLER".equals(role);
    }
}
