package com.example.starter;

import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.oauth2.client.JdbcOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

@Configuration(proxyBeanMethods = false)
public class TripletexConfiguration {

    public static final String REGISTRATION_ID = "tripletex";

    /**
     * Tripletex's OAuth 2.0 endpoints. Tripletex publishes no discovery document, so they are configured here.
     * Spring Security 7 sends PKCE (S256) and authenticates with client_secret_basic by default, so neither is set here.
     */
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(TripletexProperties properties) {
        return new InMemoryClientRegistrationRepository(ClientRegistration.withRegistrationId(REGISTRATION_ID)
            .clientId(properties.clientId())
            .clientSecret(properties.clientSecret())
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri(properties.activationUrl())
            .authorizationUri(properties.url() + "/v2/oauth/authorize")
            .tokenUri(properties.url() + "/v2/oauth/token")
            .build());
    }

    /** The session cookie is Secure whenever the activation URL is https. */
    @Bean
    public ServletContextInitializer sessionCookie(TripletexProperties properties) {
        return servletContext -> servletContext.getSessionCookieConfig().setSecure(properties.activationUrl().startsWith("https:"));
    }

    /** One authorized client per connected company, keyed by company ID. In production, store the tokens encrypted. */
    @Bean
    public OAuth2AuthorizedClientService authorizedClientService(JdbcOperations jdbcOperations, ClientRegistrationRepository clientRegistrationRepository) {
        return new JdbcOAuth2AuthorizedClientService(jdbcOperations, clientRegistrationRepository);
    }
}
