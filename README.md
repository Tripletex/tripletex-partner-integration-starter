# Tripletex partner integration starter

A ready-to-run app that connects a customer's Tripletex company to your integration, in TypeScript, Python and Java. Run it, then build your integration on it.

[API documentation](https://tripletex.no/v2-docs) · [Developer portal](https://developer.tripletex.no/)

## How it works

Connecting a company is the OAuth 2.0 authorization code flow with PKCE, started from Tripletex's marketplace. Any standard OAuth 2.0 client library can do it; each starter uses the common one for its language.

```mermaid
%%{init: {"theme": "base", "themeVariables": {"fontFamily": "-apple-system, BlinkMacSystemFont, Segoe UI, Helvetica, Arial, sans-serif", "actorBkg": "#0a41fa", "actorBorder": "#0a41fa", "actorTextColor": "#ffffff", "actorLineColor": "#767d8c", "signalColor": "#767d8c", "signalTextColor": "#767d8c"}, "themeCSS": ".actor-line { stroke-dasharray: 2 5; stroke-opacity: 0.45; }", "sequence": {"mirrorActors": false, "actorMargin": 110, "messageMargin": 46}}}%%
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

| | |
| --- | --- |
| Authorization endpoint | `{base URL}/oauth/authorize` |
| Token endpoint | `{base URL}/v2/oauth/token` |
| Base URL | `https://api-test.tripletex.tech` while you build, `https://tripletex.no` in production |

- Every authorization request carries `state` and a PKCE `code_challenge` with `S256`.
- The token response includes the connected `company`, with `id`, `name` and `organizationNumber`.
- What the integration may do in a company is the access you choose for it in Tripletex. Authorization requests carry no `scope`.
- An access token lasts an hour. A refresh token belongs to one company: store one per company, and trade it for a new access token when you need one. Tripletex does not rotate refresh tokens.
- A refresh refused with `invalid_grant` means the connection has ended, usually because the customer removed the integration.

## Choose your language

| Language | Framework | OAuth library | |
| --- | --- | --- | --- |
| TypeScript | Express | openid-client | [typescript](typescript) |
| Python | Flask | Authlib | [python](python) |
| Java | Spring Boot | Spring Security | [java](java) |

## Before you start

- An integration in Tripletex, with its access chosen under *Velg tilganger* (choose access) and a client secret from *Opprett klienthemmelighet* (create client secret). The client ID and the secret are in the integration's *Autentisering* (authentication) section; the secret is shown only once.
- A Tripletex company with access to the Tripletex API, for the test activation.
- An `https` address for the app. Tripletex only redirects to `https`, so while you develop, run the app behind a tunnel such as [cloudflared](https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/do-more-with-tunnels/trycloudflare/) or [ngrok](https://ngrok.com/).

## Try it

Start a tunnel to `http://localhost:4000`, and set `ACTIVATION_URL` in `.env` to the tunnel address followed by `/activate`. Start the app, and register the same value as your integration's *Aktiverings-URL* (activation URL). Click *Test aktiveringen* (test the activation): Tripletex sends you through the flow for your own company and on to the app, which shows the connected company.

## Before production

- **Your users.** Link the company to the user signed in to your product, at the spot marked in the code.
- **Token storage.** Refresh tokens are kept in a local store in each app's `data/` folder. Store them in your database, encrypted.
- **Hosting.** Serve the app over `https`. If you run more than one instance, they must share the session: see the comment where each app sets it up.

## License

[MIT](LICENSE)
