# TypeScript starter

Express and [openid-client](https://github.com/panva/openid-client), for Node.js 24 or newer.

## Run

```sh
cp .env.example .env
```

In `.env`, set `TRIPLETEX_CLIENT_ID` and `TRIPLETEX_CLIENT_SECRET`. Then start the app:

```sh
npm install
npm start
```

The app listens on `http://localhost:4000`.

## Call the API

After you connect a company, call the API for it the way a scheduled job would:

```sh
npm run call-api -- <companyId>
```

## Code

- `src/server.ts`: the activation URL and the connection flow.
- `src/callApi.ts`: later API calls with the stored refresh token.
- `src/tripletex.ts`: Tripletex's OAuth endpoints and the API call.
- `src/tokenStore.ts`: the refresh token store. Replace it with your database.
