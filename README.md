# Tripletex partner integration starter

A small app that connects a customer's Tripletex company to your integration. It is the code behind your integration's activation URL, ready to run and to copy into your own product. The same app is here in TypeScript, Python and Java.

## What happens

1. The customer activates your integration in Tripletex.
2. Tripletex sends the customer's browser to your activation URL with a one-time `code`.
3. The app exchanges the code for a refresh token and the company it belongs to, authenticating with your client ID and secret. A code works once, within 60 seconds.
4. The app shows the company and asks the customer to confirm it. Only then does it store the refresh token for that company.
5. The app trades the refresh token for a session token and reads the company with it, to show the connection works.

The redirect carries nothing but the code. Always take the company from the exchange, never from the URL.

## Run it

You need an integration in Tripletex with a client secret. In the folder for your language, copy `.env.example` to `.env` and fill in your client ID and secret. Then:

| Language | Needs | Start |
| --- | --- | --- |
| TypeScript (Express) | Node.js 24+ | `npm install && npm start` |
| Python (Flask) | Python 3.10+ | `python3 -m venv .venv && .venv/bin/pip install -r requirements.txt && .venv/bin/python app.py` |
| Java (Spring Boot) | Java 21+ | `./mvnw spring-boot:run` |

The app listens on `http://localhost:4000`. Test activation only redirects to `https` addresses, so expose the app through a tunnel such as `cloudflared tunnel --url http://localhost:4000` or `ngrok http 4000`. Set your integration's Aktiverings-URL to the tunnel address followed by `/activate`, then click **Test aktiveringen**. That installs the integration in your own company and sends you through the flow above.

## Before production

- **Your users.** The pages are placeholders for your own. Keep the confirm step, and when the customer confirms, link the company to the user signed in to your product. That link is what keeps a forwarded activation link from connecting someone else's company.
- **Token storage.** Refresh tokens are kept in `data/connections.json`. Store them in your database, encrypted, and replace the file token store.
- **Hosting.** Serve the app over `https`, and run Python under a production server such as Gunicorn. Connections waiting for the customer's confirmation are held in memory for 10 minutes, so run a single process or move them to a shared store.
