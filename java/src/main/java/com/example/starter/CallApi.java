package com.example.starter;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.ClientAuthorizationException;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Calls the API for a connected company, as a scheduled job in your app would. Spring Security refreshes the access
 * token with the stored refresh token when it has expired. A refresh refused with {@code invalid_grant} means the
 * connection has ended, usually because the customer removed the integration, and Spring Security deletes the stored
 * connection.
 */
@Component
@Profile("call-api")
public class CallApi implements ApplicationRunner, ExitCodeGenerator {

    private record CompanyResponse(Company value) {}

    private final AuthorizedClientServiceOAuth2AuthorizedClientManager authorizedClientManager;
    private final TripletexProperties properties;
    private final RestClient restClient = RestClient.create();
    private int exitCode;

    public CallApi(ClientRegistrationRepository clientRegistrationRepository, OAuth2AuthorizedClientService authorizedClientService, TripletexProperties properties) {
        this.authorizedClientManager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientService);
        this.authorizedClientManager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder().refreshToken().build());
        this.properties = properties;
    }

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(new SpringApplicationBuilder(StarterApplication.class).profiles("call-api").run(args)));
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> arguments = args.getNonOptionArgs();
        OAuth2AuthorizedClient authorizedClient;
        try {
            authorizedClient = arguments.size() == 1 ? authorize(arguments.getFirst()) : null;
        } catch (ClientAuthorizationException exception) {
            if (!OAuth2ErrorCodes.INVALID_GRANT.equals(exception.getError().getErrorCode())) {
                throw exception;
            }
            // In your app, mark the company disconnected here.
            System.err.println("The connection to company " + arguments.getFirst() + " has ended.");
            exitCode = 1;
            return;
        }
        if (authorizedClient == null) {
            System.err.println("Usage: ./mvnw spring-boot:run -Dspring-boot.run.main-class=com.example.starter.CallApi -Dspring-boot.run.arguments=<companyId>, for a connected company.");
            exitCode = 1;
            return;
        }
        // The endpoint needs no access roles, so it works for every connected company.
        Company company = restClient.get()
            .uri(properties.url() + "/v2/company/{id}?fields=id,name,organizationNumber", authorizedClient.getPrincipalName())
            .headers(headers -> headers.setBearerAuth(authorizedClient.getAccessToken().getTokenValue()))
            .retrieve()
            .body(CompanyResponse.class)
            .value();
        System.out.println(company);
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }

    private OAuth2AuthorizedClient authorize(String companyId) {
        return authorizedClientManager.authorize(OAuth2AuthorizeRequest.withClientRegistrationId(TripletexConfiguration.REGISTRATION_ID)
            .principal(new PreAuthenticatedAuthenticationToken(companyId, null))
            .build());
    }
}
