package com.buy01.gateway.security;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class AuthenticatedIdentityHeadersFilter implements GlobalFilter {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String ROLE_HEADER = "X-Role";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        var sanitizedExchange = removeClientIdentityHeaders(exchange);

        return exchange.getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .map(authentication -> addVerifiedIdentityHeaders(sanitizedExchange, authentication))
                .defaultIfEmpty(sanitizedExchange)
                .flatMap(chain::filter);
    }

    private ServerWebExchange removeClientIdentityHeaders(ServerWebExchange exchange) {
        var request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(USER_ID_HEADER);
                    headers.remove(ROLE_HEADER);
                })
                .build();
        return exchange.mutate().request(request).build();
    }

    private ServerWebExchange addVerifiedIdentityHeaders(
            ServerWebExchange exchange,
            JwtAuthenticationToken authentication) {
        var request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.set(USER_ID_HEADER, authentication.getToken().getSubject());
                    headers.set(ROLE_HEADER, authentication.getToken().getClaimAsString("role"));
                })
                .build();
        return exchange.mutate().request(request).build();
    }
}
