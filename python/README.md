# Python starter

Flask and [Authlib](https://docs.authlib.org/), for Python 3.11 or newer.

## Run

```sh
cp .env.example .env
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt
.venv/bin/python app.py
```

In `.env`, set `TRIPLETEX_CLIENT_ID`, `TRIPLETEX_CLIENT_SECRET` and `ACTIVATION_URL`, your tunnel address followed by `/activate`. The app listens on `http://localhost:4000`.

## Call the API

After you connect a company, call the API for it the way a scheduled job would:

```sh
.venv/bin/python call_api.py <companyId>
```

## Code

- `app.py`: the activation URL and the connection flow.
- `call_api.py`: later API calls with the stored refresh token.
- `tripletex.py`: Tripletex's OAuth endpoints and the API call.
- `token_store.py`: the refresh token store. Replace it with your database.
