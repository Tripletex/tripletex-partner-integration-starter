# Tripletex partner integration starter

A ready-to-run app that connects a customer's Tripletex company to your integration, in TypeScript, Python and Java. Run it, then build your integration on it.

[API documentation](https://tripletex.no/v2-docs) · [Developer portal](https://developer.tripletex.no/)

## Get started

1. In Tripletex, create your integration. Choose its access under *Velg tilganger* (choose access), and create a client secret under *Opprett klienthemmelighet* (create client secret). The secret is shown only once; the client ID is in the *Autentisering* (authentication) section.
2. Start a tunnel to `http://localhost:4000`, such as [cloudflared](https://developers.cloudflare.com/cloudflare-one/connections/connect-networks/do-more-with-tunnels/trycloudflare/) or [ngrok](https://ngrok.com/). Tripletex only redirects to `https`.
3. In your language's folder, copy `.env.example` to `.env`. Set `TRIPLETEX_CLIENT_ID` and `TRIPLETEX_CLIENT_SECRET`, and set `ACTIVATION_URL` to the tunnel address followed by `/activate`.
4. Start the app:

   | Language | Framework | OAuth library | Setup |
   | --- | --- | --- | --- |
   | TypeScript | Express | openid-client | [typescript](typescript) |
   | Python | Flask | Authlib | [python](python) |
   | Java | Spring Boot | Spring Security | [java](java) |

5. In Tripletex, set your integration's *Aktiverings-URL* (activation URL) to the same value as `ACTIVATION_URL`, and click *Test aktiveringen* (test the activation). Your company needs access to the Tripletex API. Tripletex takes you through the flow and on to the app, which shows the connected company.

## How it works

Connecting a company is the OAuth 2.0 authorization code flow with PKCE, started from Tripletex's marketplace.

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

- **Your users.** Link the company to the user signed in to your product, at the spot marked in the code.
- **Token storage.** Refresh tokens are kept in a local store in each app's `data/` folder. Store them in your database, encrypted.
- **Hosting.** Serve the app over `https`. If you run more than one instance, they must share the session: see the comment where each app sets it up.

## Reference

| | |
| --- | --- |
| Authorization endpoint | `{base URL}/oauth/authorize` |
| Token endpoint | `{base URL}/v2/oauth/token` |
| Base URL | `https://api-test.tripletex.tech` while you build, `https://tripletex.no` in production |

- Every authorization request carries `state` and a PKCE `code_challenge` with `S256`. Clients authenticate with `client_secret_basic`.
- The token response includes the connected `company`, with `id`, `name` and `organizationNumber`.
- What the integration may do in a company is the access you chose for it in Tripletex. Authorization requests carry no `scope`.
- An access token lasts an hour. A refresh token belongs to one company and is not rotated: store one per company, and trade it for a new access token when you need one.
- A refresh refused with `invalid_grant` means the connection has ended, usually because the customer removed the integration.

## License

[MIT](LICENSE)
