package com.example.starter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.endpoint.OAuth2AccessTokenResponseClient;
import org.springframework.security.oauth2.client.endpoint.OAuth2AuthorizationCodeGrantRequest;
import org.springframework.security.oauth2.client.endpoint.RestClientAuthorizationCodeTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AccessTokenResponse;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationExchange;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationResponse;
import org.springframework.security.web.authentication.preauth.PreAuthenticatedAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

@Controller
public class ActivationController {

    private static final Logger log = LoggerFactory.getLogger(ActivationController.class);

    private final ClientRegistration tripletex;
    private final OAuth2AuthorizationRequestResolver authorizationRequestResolver;
    private final AuthorizationRequestRepository<OAuth2AuthorizationRequest> authorizationRequestRepository = new HttpSessionOAuth2AuthorizationRequestRepository();
    private final OAuth2AccessTokenResponseClient<OAuth2AuthorizationCodeGrantRequest> tokenResponseClient = new RestClientAuthorizationCodeTokenResponseClient();
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final JsonMapper json;

    public ActivationController(ClientRegistrationRepository clientRegistrationRepository, OAuth2AuthorizedClientService authorizedClientService, JsonMapper json) {
        this.tripletex = clientRegistrationRepository.findByRegistrationId(TripletexConfiguration.REGISTRATION_ID);
        this.authorizationRequestResolver = new DefaultOAuth2AuthorizationRequestResolver(clientRegistrationRepository);
        this.authorizedClientService = authorizedClientService;
        this.json = json;
    }

    /** The activation URL is both where the connection starts and the OAuth redirect URI. */
    @GetMapping("#{T(java.net.URI).create('${tripletex.activation-url}').path}")
    public ModelAndView activate(@RequestParam(required = false) String code, @RequestParam(required = false) String error,
                                 @RequestParam(name = "error_description", required = false) String errorDescription,
                                 HttpServletRequest request, HttpServletResponse response) {
        if ("access_denied".equals(error)) {
            return new ModelAndView("cancelled");
        }

        if (code == null && error == null) {
            // In your app, sign the user in here.
            OAuth2AuthorizationRequest authorizationRequest = authorizationRequestResolver.resolve(request, tripletex.getRegistrationId());
            authorizationRequestRepository.saveAuthorizationRequest(authorizationRequest, request, response);
            return new ModelAndView("redirect:" + authorizationRequest.getAuthorizationRequestUri());
        }

        // Only a result that started in this browser is accepted, so a link from someone else cannot connect their company to this user.
        // removeAuthorizationRequest returns null unless state matches the request saved in this session.
        OAuth2AuthorizationRequest authorizationRequest = authorizationRequestRepository.removeAuthorizationRequest(request, response);
        if (authorizationRequest == null) {
            return new ModelAndView("error", HttpStatus.BAD_REQUEST);
        }
        if (error != null) {
            throw new OAuth2AuthorizationException(new OAuth2Error(error, errorDescription, null));
        }
        OAuth2AuthorizationResponse authorizationResponse = OAuth2AuthorizationResponse.success(code)
            .redirectUri(authorizationRequest.getRedirectUri())
            .build();
        OAuth2AccessTokenResponse tokens = tokenResponseClient.getTokenResponse(
            new OAuth2AuthorizationCodeGrantRequest(tripletex, new OAuth2AuthorizationExchange(authorizationRequest, authorizationResponse)));
        Company company = json.convertValue(tokens.getAdditionalParameters().get("company"), Company.class);
        String companyId = String.valueOf(company.id());
        // In your app, save the company on the signed-in user's account here.
        authorizedClientService.saveAuthorizedClient(new OAuth2AuthorizedClient(tripletex, companyId, tokens.getAccessToken(), tokens.getRefreshToken()),
            new PreAuthenticatedAuthenticationToken(companyId, null));
        return new ModelAndView("connected", Map.of("company", company));
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public String error(Exception exception) {
        // Log the type and message only: an exception's cause can contain the code or tokens.
        log.error("{}: {}", exception.getClass().getSimpleName(), exception.getMessage());
        return "error";
    }
}
