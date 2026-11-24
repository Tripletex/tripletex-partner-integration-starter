import logging
import secrets
import threading

from dotenv import load_dotenv
from flask import Flask, make_response, redirect, render_template, request

load_dotenv()

from config import load_config  # noqa: E402  (reads the environment that load_dotenv just filled)
from token_store import Connection, FileTokenStore  # noqa: E402
from tripletex import ExchangeResult, TripletexClient  # noqa: E402

config = load_config()
tripletex = TripletexClient(config)
token_store = FileTokenStore("data/connections.json")

# Exchanges waiting for the customer to confirm the company, by the random id in their browser's cookie.
pending: dict[str, ExchangeResult] = {}
PENDING_COOKIE = "pending_connection"
PENDING_TTL_SECONDS = 10 * 60

app = Flask(__name__)
# The request log prints full URLs, and /activate URLs carry the one-time code.
logging.getLogger("werkzeug").setLevel(logging.WARNING)


@app.get("/activate")
def activate():
    """Tripletex sends the customer here with a one-time code once they activate the integration.

    The code is all the redirect carries: which company it is comes from exchanging it.
    """
    code = request.args.get("code")
    if not code:
        return render_template("error.html"), 400
    exchange = tripletex.exchange_code(code)

    pending_id = secrets.token_urlsafe(32)
    pending[pending_id] = exchange
    expiry = threading.Timer(PENDING_TTL_SECONDS, pending.pop, [pending_id, None])
    expiry.daemon = True
    expiry.start()
    # A redirect also drops the used code from the address bar and the browser history.
    response = redirect("/confirm", code=303)
    # SameSite=Lax keeps other sites from posting the confirm form on the customer's behalf.
    response.set_cookie(PENDING_COOKIE, pending_id, max_age=PENDING_TTL_SECONDS, httponly=True, secure=True, samesite="Lax")
    return response


@app.get("/confirm")
def confirm():
    """The customer confirms the company before it is linked, so a forwarded activation link cannot connect
    someone else's company. In your app, this is where you link the company to the signed-in user."""
    exchange = pending.get(request.cookies.get(PENDING_COOKIE, ""))
    if not exchange:
        return render_template("error.html"), 400
    return render_template("confirm.html", company=exchange.company)


@app.post("/confirm")
def connect():
    exchange = pending.pop(request.cookies.get(PENDING_COOKIE, ""), None)
    if not exchange:
        return render_template("error.html"), 400
    session_token = tripletex.create_session_token(exchange.refresh_token)
    connected_company = tripletex.get_company(session_token, exchange.company.id)
    token_store.save(Connection(exchange.company.id, exchange.company.name, exchange.refresh_token))
    response = make_response(render_template("connected.html", company=connected_company))
    response.delete_cookie(PENDING_COOKIE)
    return response


@app.errorhandler(500)
def error(_):
    """Customers see a generic page. Flask logs the error with the path, never the code or a token."""
    return render_template("error.html"), 502


if __name__ == "__main__":
    print(f"Listening on http://localhost:{config.port}, calling {config.api_url}")
    app.run(port=config.port)
