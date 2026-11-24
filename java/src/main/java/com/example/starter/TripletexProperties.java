package com.example.starter;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Read from .env. Startup stops with the message below when a credential is missing. */
@Validated
@ConfigurationProperties("tripletex")
public record TripletexProperties(
    @NotBlank(message = "set TRIPLETEX_CLIENT_ID in .env") String clientId,
    @NotBlank(message = "set TRIPLETEX_CLIENT_SECRET in .env") String clientSecret,
    String apiUrl
) {}
