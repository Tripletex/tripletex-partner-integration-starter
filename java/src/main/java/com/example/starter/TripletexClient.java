package com.example.starter;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/** The three Tripletex API calls the partner integration flow needs. */
@Component
public class TripletexClient {

    /** {@code organizationNumber} is blank for companies without a Norwegian organization number. */
    public record Company(long id, String name, String organizationNumber) {}

    public record ExchangeResult(String refreshToken, Company company) {}

    /** Tripletex wraps every single result in {@code {"value": ...}}. */
    private record Wrapped<T>(T value) {}

    private record SessionToken(String token) {}

    private final RestClient restClient;
    private final TripletexProperties properties;

    public TripletexClient(RestClient.Builder builder, TripletexProperties properties) {
        this.restClient = builder.baseUrl(properties.apiUrl()).build();
        this.properties = properties;
    }

    /** Redeems the one-time code from the activation redirect. A code works once, within 60 seconds. */
    public ExchangeResult exchangeCode(String code) {
        return post("/partnerIntegration/activation/:exchange", Map.of("code", code), new ParameterizedTypeReference<>() {});
    }

    /** Trades a refresh token for a session token that is valid for 15 minutes. */
    public String createSessionToken(String refreshToken) {
        Map<String, Object> body = Map.of("refreshToken", refreshToken, "ttlSeconds", 900);
        return this.<SessionToken>post("/token/session/:createFromRefreshToken", body, new ParameterizedTypeReference<>() {}).token();
    }

    /** Needs no roles, so it works in every company, also one without accounting. */
    public Company getCompany(String sessionToken, long companyId) {
        return restClient.get()
            .uri("/company/{id}?fields=id,name,organizationNumber", companyId)
            .headers(headers -> headers.setBearerAuth(sessionToken))
            .retrieve()
            .body(new ParameterizedTypeReference<Wrapped<Company>>() {})
            .value();
    }

    /** Calls that only the integration may make authenticate with its client credentials. */
    private <T> T post(String path, Object body, ParameterizedTypeReference<Wrapped<T>> type) {
        return restClient.post()
            .uri(path)
            .headers(headers -> headers.setBasicAuth(properties.clientId(), properties.clientSecret()))
            .body(body)
            .retrieve()
            .body(type)
            .value();
    }
}
