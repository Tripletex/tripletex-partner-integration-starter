# Tripletex partner integration starter

A starter app that connects a customer's Tripletex company to your partner integration, as described in [Connect a company](https://developer.tripletex.no/docs/documentation/partner-integrations/connect-a-company/).

## Prerequisites

A partner account in the Tripletex test environment. See [Set up your integration](https://developer.tripletex.no/docs/documentation/partner-integrations/set-up/).

## Get started

1. In your partner account, [create an integration](https://api-test.tripletex.tech/page/partner-integrations). Under **Access**, choose its entitlements. Under **Authentication**, create a client secret.
2. Set up and start the app in your language: [TypeScript](typescript), [Python](python) or [Java](java).
3. Under **Activation**, set **Activation URL** to `http://localhost:4000/activate`, and click **Test activation**.

Tripletex connects your own company and returns you to the app, which shows the connected company.

## Before production

- Use an https activation URL.
- Require sign-in to your product at the activation URL, and save the connected company on the signed-in customer's account.
- Store refresh tokens encrypted in your database.

## Learn more

- [Partner integrations](https://developer.tripletex.no/docs/documentation/partner-integrations/)
- [Tripletex API reference](https://tripletex.no/v2-docs)

## License

[MIT](LICENSE)
