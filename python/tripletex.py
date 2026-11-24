from dataclasses import dataclass

import requests

from config import Config


@dataclass(frozen=True)
class Company:
    id: int
    name: str
    organization_number: str
    """Blank for companies without a Norwegian organization number."""


@dataclass(frozen=True)
class ExchangeResult:
    refresh_token: str
    company: Company


class TripletexClient:
    """The three Tripletex API calls the partner integration flow needs."""

    def __init__(self, config: Config):
        self._config = config

    def exchange_code(self, code: str) -> ExchangeResult:
        """Redeems the one-time code from the activation redirect. A code works once, within 60 seconds."""
        value = self._post("/partnerIntegration/activation/:exchange", {"code": code})
        return ExchangeResult(value["refreshToken"], _company(value["company"]))

    def create_session_token(self, refresh_token: str) -> str:
        """Trades a refresh token for a session token that is valid for 15 minutes."""
        return self._post("/token/session/:createFromRefreshToken", {"refreshToken": refresh_token, "ttlSeconds": 900})["token"]

    def get_company(self, session_token: str, company_id: int) -> Company:
        """Needs no roles, so it works in every company, also one without accounting."""
        value = self._request(
            "GET",
            f"/company/{company_id}",
            params={"fields": "id,name,organizationNumber"},
            headers={"Authorization": f"Bearer {session_token}"},
        )
        return _company(value)

    def _post(self, path: str, body: dict) -> dict:
        """Calls that only the integration may make authenticate with its client credentials."""
        return self._request("POST", path, json=body, auth=(self._config.client_id, self._config.client_secret))

    def _request(self, method: str, path: str, **kwargs) -> dict:
        response = requests.request(method, self._config.api_url + path, timeout=30, **kwargs)
        if not response.ok:
            raise RuntimeError(f"Tripletex answered {response.status_code} on {path}")
        return response.json()["value"]


def _company(value: dict) -> Company:
    return Company(value["id"], value["name"], value["organizationNumber"])
