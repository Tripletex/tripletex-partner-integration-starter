# Java starter

Spring Boot and [Spring Security's OAuth 2.0 client](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html), for Java 21 or newer.

```sh
cp .env.example .env    # add your client ID, secret and activation URL
./mvnw spring-boot:run
```

The app listens on `http://localhost:4000`. Tripletex only sends customers to https addresses, so put a tunnel in front of it while you build. Use the tunnel's address followed by `/activate` as both `ACTIVATION_URL` and your integration's Aktiverings-URL. See [Try it](../README.md#try-it).

After you connect a company, call the API for it the way a scheduled job would:

```sh
./mvnw spring-boot:run -Dspring-boot.run.main-class=com.example.starter.CallApi -Dspring-boot.run.arguments=<companyId>
```

## Where the code is

- `ActivationController.java`: the activation endpoint, the whole connect flow in one place.
- `CallApi.java`: later API calls, with an access token that is refreshed when it has expired.
- `TripletexConfiguration.java`: Tripletex's OAuth endpoints, and where tokens are kept.

All three are in `src/main/java/com/example/starter`. Tokens are kept with Spring Security's `JdbcOAuth2AuthorizedClientService`, in an H2 database under `data/`. Point `spring.datasource.url` in `application.properties` at your own database, and encrypt the tokens in production.
