package com.example.starter;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * What your app does after the customer has left, for example in a scheduled job:
 * get a valid access token for the company, refreshed with its stored refresh token when it has expired, then call the API.
 */
@Component
@Profile("call-api")
public class CallApi implements ApplicationRunner, ExitCodeGenerator {

    /** Tripletex wraps a single result in {@code {"value": ...}}. */
    private record CompanyResponse(Company value) {}

    private final OAuth2AuthorizedClientManager authorizedClientManager;
    private final TripletexProperties properties;
    private final RestClient restClient = RestClient.create();
    private int exitCode;

    public CallApi(ClientRegistrationRepository clientRegistrationRepository, OAuth2AuthorizedClientService authorizedClientService, TripletexProperties properties) {
        AuthorizedClientServiceOAuth2AuthorizedClientManager manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(clientRegistrationRepository, authorizedClientService);
        manager.setAuthorizedClientProvider(OAuth2AuthorizedClientProviderBuilder.builder().refreshToken().build());
        this.authorizedClientManager = manager;
        this.properties = properties;
    }

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(new SpringApplicationBuilder(StarterApplication.class).profiles("call-api").run(args)));
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> companyIds = args.getNonOptionArgs();
        if (companyIds.size() != 1 || !companyIds.getFirst().matches("\\d+")) {
            usage();
            return;
        }
        String companyId = companyIds.getFirst();
        // On invalid_grant the manager removes the stored client: the customer removed the integration.
        OAuth2AuthorizedClient authorizedClient = authorizedClientManager.authorize(OAuth2AuthorizeRequest.withClientRegistrationId(TripletexConfiguration.REGISTRATION_ID)
            .principal(new PreAuthenticatedAuthenticationToken(companyId, null))
            .build());
        if (authorizedClient == null) {
            usage();
            return;
        }
        System.out.println(getCompany(authorizedClient.getAccessToken().getTokenValue(), companyId));
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }

    private void usage() {
        System.err.println("Usage: ./mvnw spring-boot:run -Dspring-boot.run.main-class=com.example.starter.CallApi -Dspring-boot.run.arguments=<companyId>, for a company that is connected.");
        exitCode = 1;
    }

    /** One real API call. It needs no roles, so it works in every company, also one without accounting. */
    private Company getCompany(String accessToken, String companyId) {
        return restClient.get()
            .uri(properties.url() + "/v2/company/{id}?fields=id,name,organizationNumber", companyId)
            .headers(headers -> headers.setBearerAuth(accessToken))
            .retrieve()
            .body(CompanyResponse.class)
            .value();
    }
}
