from typing import TypedDict

from authlib.integrations.requests_client import OAuth2Session

from config import Config


class Company(TypedDict):
    id: int
    name: str
    organizationNumber: str


def oauth_settings(config: Config) -> dict[str, str]:
    """Tripletex's OAuth 2.0 endpoints. Tripletex publishes no discovery document, so they are configured here."""
    return {
        "client_id": config.client_id,
        "client_secret": config.client_secret,
        "authorization_endpoint": f"{config.tripletex_url}/v2/oauth/authorize",
        "token_endpoint": f"{config.tripletex_url}/v2/oauth/token",
    }


def get_company(tripletex: OAuth2Session, config: Config, company_id: int) -> Company:
    """The endpoint needs no access roles, so it works for every connected company."""
    response = tripletex.get(f"{config.tripletex_url}/v2/company/{company_id}", params={"fields": "id,name,organizationNumber"})
    response.raise_for_status()
    return response.json()["value"]
