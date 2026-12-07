# Tripletex partner integration starter

A starter app that connects a customer's Tripletex company to your partner integration, as described in [Connect a company](https://developer.tripletex.no/docs/documentation/partner-integrations/#connect-a-company).

## Prerequisites

A partner account in the Tripletex test environment. See [From test to production](https://developer.tripletex.no/docs/documentation/partner-integrations/#from-test-to-production).

## Get started

1. In your partner account, [create an integration](https://api-test.tripletex.tech/page/partner-integrations). Under **Access**, choose its entitlements. Under **Authentication**, create a client secret.
2. Set up and start the app in your language: [TypeScript](typescript), [Python](python) or [Java](java).
3. Under **Activation**, set **Activation URL** to `http://localhost:4000/activate`, and click **Test activation**. Choose your test company, and click **Activate**.

Tripletex returns you to the app, which shows the connected company.

## Go to production

1. Get a partner account in production, as described in [From test to production](https://developer.tripletex.no/docs/documentation/partner-integrations/#from-test-to-production), and create the integration there.
2. At the activation URL, sign the user in to your product, and save the connected company on their account.
3. Store refresh tokens encrypted in your own database, in place of the starter's local file.
4. In `.env`, use the production integration's client ID, client secret and HTTPS activation URL, and set `TRIPLETEX_URL` to `https://tripletex.no`.
5. Test the activation, submit the integration for review, and publish it. See [Submit and publish](https://developer.tripletex.no/docs/documentation/partner-integrations/#submit-and-publish).

## Learn more

- [Partner integrations](https://developer.tripletex.no/docs/documentation/partner-integrations/)
- [Tripletex API reference](https://tripletex.no/v2-docs)

## License

[MIT](LICENSE)
