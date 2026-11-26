# Tripletex partner integration starter

A starter app that connects a customer's Tripletex company to your integration.

## Get started

1. [Create an integration](https://api-test.tripletex.tech/page/partner-integrations), choose its entitlements and create a client secret.
2. Start an https tunnel to `http://localhost:4000`, for example with [ngrok](https://ngrok.com/).
3. Set up and start the app in your language: [TypeScript](typescript), [Python](python) or [Java](java).
4. Set the integration's activation URL to your tunnel address followed by `/activate`, and click **Test activation**.

Tripletex takes you through the connection for your own company and back to the app, which shows the connected company.

## How it works

Connecting a company is the OAuth 2.0 authorization code flow with PKCE. It starts at your activation URL, reached from Tripletex's marketplace as shown here or from a link in your product.

```mermaid
sequenceDiagram
    participant Customer
    participant Tripletex
    participant App as Your app
    Customer->>Tripletex: Activates your integration
    Tripletex-->>App: Redirect to your activation URL
    App-->>Tripletex: Redirect to authorize
    Customer->>Tripletex: Approves
    Tripletex-->>App: Redirect with code
    App->>Tripletex: Code, verifier, client ID and secret
    Tripletex-->>App: Tokens and company
    App->>Tripletex: API requests with access token
```

## Before production

- Link each connected company to the signed-in user in your product.
- Store refresh tokens encrypted in your database.

## Learn more

- [Tripletex API documentation](https://tripletex.no/v2-docs)
- [Tripletex developer portal](https://developer.tripletex.no/)

## License

[MIT](LICENSE)
