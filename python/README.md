# Python starter

Flask and [Authlib](https://docs.authlib.org/), for Python 3.11 or newer.

```sh
cp .env.example .env    # add your client ID, secret and activation URL
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
.venv/bin/python app.py
```

The app listens on `http://localhost:4000`. Tripletex only sends customers to https addresses, so put a tunnel in front of it while you build. Use the tunnel's address followed by `/activate` as both `ACTIVATION_URL` and your integration's Aktiverings-URL. See [Try it](../README.md#try-it).

After you connect a company, call the API for it the way a scheduled job would:

```sh
.venv/bin/python call_api.py <companyId>
```

## Where the code is

- `app.py`: the activation endpoint, the whole connect flow in one place.
- `call_api.py`: later API calls, with a fresh access token from the stored refresh token.
- `tripletex.py`: Tripletex's OAuth endpoints and one API call.
- `token_store.py`: where refresh tokens are kept. Replace it with your database.
