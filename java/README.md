# Java starter

Spring Boot and [Spring Security's OAuth 2.0 client](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html), for Java 21 or newer.

## Run

```sh
cp .env.example .env
./mvnw spring-boot:run
```

In `.env`, set `TRIPLETEX_CLIENT_ID`, `TRIPLETEX_CLIENT_SECRET` and `ACTIVATION_URL`, your tunnel address followed by `/activate`. The app listens on `http://localhost:4000`.

## Call the API

After you connect a company, call the API for it the way a scheduled job would:

```sh
./mvnw spring-boot:run -Dspring-boot.run.main-class=com.example.starter.CallApi -Dspring-boot.run.arguments=<companyId>
```

## Code

In `src/main/java/com/example/starter`:

- `ActivationController.java`: the activation URL and the connection flow.
- `CallApi.java`: later API calls with the stored refresh token.
- `TripletexConfiguration.java`: Tripletex's OAuth endpoints and the token store, an H2 database under `data/`. Point `spring.datasource.url` at your own database.
