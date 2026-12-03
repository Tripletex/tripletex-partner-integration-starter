"""Calls the API for a connected company, as a scheduled job in your app would.

The stored refresh token is exchanged for an access token that is valid for an hour. Tripletex does not rotate
refresh tokens, so the stored one stays valid. A refresh refused with invalid_grant means the connection has ended,
usually because the customer removed the integration.
"""

import sys
from argparse import ArgumentParser

from authlib.integrations.base_client import OAuthError
from authlib.integrations.requests_client import OAuth2Session

from config import load_config
from token_store import token_store
from tripletex import get_company, oauth_settings

config = load_config()
parser = ArgumentParser(description="Call the Tripletex API for a connected company.")
parser.add_argument("company_id", type=int)
company_id = parser.parse_args().company_id
connection = token_store.find(company_id)
if connection is None:
    parser.error(f"company {company_id} is not connected.")
tripletex = OAuth2Session(**oauth_settings(config))
try:
    tripletex.refresh_token(refresh_token=connection["refresh_token"])
except OAuthError as error:
    if error.error != "invalid_grant":
        raise
    # In your app, mark the company disconnected here.
    sys.exit(f"The connection to company {company_id} has ended.")
print(get_company(tripletex, config, company_id))
