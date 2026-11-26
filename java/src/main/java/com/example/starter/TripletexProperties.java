package com.example.starter;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

/** Read from the environment or .env, see application.properties. */
@ConfigurationProperties("tripletex")
public record TripletexProperties(String clientId, String clientSecret, String activationUrl, String url) {

    public TripletexProperties {
        if (!StringUtils.hasText(clientId) || !StringUtils.hasText(clientSecret) || !StringUtils.hasText(activationUrl) || !StringUtils.hasText(url)) {
            throw new IllegalStateException("Set TRIPLETEX_CLIENT_ID, TRIPLETEX_CLIENT_SECRET, ACTIVATION_URL and TRIPLETEX_URL. Copy .env.example to .env and fill them in.");
        }
    }
}
