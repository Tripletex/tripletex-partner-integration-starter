import logging
import secrets
from datetime import timedelta
from urllib.parse import urlsplit

from authlib.integrations.base_client import MismatchingStateError
from authlib.integrations.flask_client import OAuth
from flask import Flask, render_template, request, session
from werkzeug.exceptions import HTTPException

from config import load_config
from token_store import token_store
from tripletex import Company, oauth_settings

config = load_config()

app = Flask(__name__)
# The session holds the state and PKCE verifier while the customer is at Tripletex.
# In production with several processes or instances, give them one fixed key from your configuration.
app.config.update(
    SECRET_KEY=secrets.token_hex(32),
    SESSION_COOKIE_SECURE=config.activation_url.startswith("https:"),
    SESSION_COOKIE_SAMESITE="Lax",
    PERMANENT_SESSION_LIFETIME=timedelta(minutes=10),
)
# Werkzeug's request log prints full URLs, and the redirect back from Tripletex carries the authorization code.
logging.getLogger("werkzeug").setLevel(logging.WARNING)

tripletex = OAuth(app).register("tripletex", client_kwargs={"code_challenge_method": "S256"}, **oauth_settings(config))


# The activation URL is both where the connection starts and the OAuth redirect URI.
@app.get(urlsplit(config.activation_url).path or "/")
def activate():
    if request.args.get("error") == "access_denied":
        return render_template("cancelled.html")

    if not request.args.get("code") and not request.args.get("error"):
        # In your app, sign the user in here.
        session.permanent = True
        return tripletex.authorize_redirect(config.activation_url)

    # Only a result that started in this browser is accepted, so a link from someone else cannot connect their company to this user.
    try:
        token = tripletex.authorize_access_token()
    except MismatchingStateError:
        return render_template("error.html"), 400
    company: Company = token["company"]
    # In your app, save the company on the signed-in user's account here.
    token_store.save({"company_id": company["id"], "company_name": company["name"], "refresh_token": token["refresh_token"]})
    return render_template("connected.html", company=company)


@app.errorhandler(Exception)
def error(exception: Exception):
    if isinstance(exception, HTTPException):
        return exception
    # Log the type and message only: a chained exception can contain the code or tokens.
    app.logger.error("%s: %s", type(exception).__name__, exception)
    return render_template("error.html"), 502


if __name__ == "__main__":
    print(f"Listening on http://localhost:{config.port}, connecting to {config.tripletex_url}")
    app.run(port=config.port)
