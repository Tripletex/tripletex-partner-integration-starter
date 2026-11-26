from argparse import ArgumentParser

from authlib.integrations.requests_client import OAuth2Session

from config import load_config
from token_store import token_store
from tripletex import get_company, oauth_settings

# What your app does after the customer has left, for example in a scheduled job:
# trade the stored refresh token for an access token, which lasts an hour, then call the API.
# An invalid_grant error means the customer removed the integration, so mark the company disconnected.
config = load_config()
parser = ArgumentParser(description="Call the Tripletex API for a connected company.")
parser.add_argument("company_id", type=int)
company_id = parser.parse_args().company_id
connection = token_store.find(company_id)
if connection is None:
    parser.error(f"company {company_id} is not connected.")
tripletex = OAuth2Session(**oauth_settings(config))
tripletex.refresh_token(refresh_token=connection["refresh_token"])
print(get_company(tripletex, config, company_id))
