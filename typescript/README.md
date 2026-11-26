# TypeScript starter

Express and [openid-client](https://github.com/panva/openid-client), for Node.js 24 or newer.

```sh
cp .env.example .env    # add your client ID, secret and activation URL
npm install
npm start
```

The app listens on `http://localhost:4000`. For the tunnel and the activation URL, see [Get started](../README.md#get-started).

After you connect a company, call the API for it the way a scheduled job would:

```sh
npm run call-api -- <companyId>
```

## Where the code is

- `src/server.ts`: the activation endpoint, the whole connect flow in one place.
- `src/callApi.ts`: later API calls, with a fresh access token from the stored refresh token.
- `src/tripletex.ts`: Tripletex's OAuth endpoints and one API call.
- `src/tokenStore.ts`: where refresh tokens are kept. Replace it with your database.
