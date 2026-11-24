import os
import sys
from dataclasses import dataclass


@dataclass(frozen=True)
class Config:
    client_id: str
    client_secret: str
    api_url: str
    port: int


def load_config() -> Config:
    client_id = os.environ.get("TRIPLETEX_CLIENT_ID")
    client_secret = os.environ.get("TRIPLETEX_CLIENT_SECRET")
    if not client_id or not client_secret:
        sys.exit("Set TRIPLETEX_CLIENT_ID and TRIPLETEX_CLIENT_SECRET. Copy .env.example to .env and fill in your client credentials.")
    return Config(
        client_id=client_id,
        client_secret=client_secret,
        api_url=os.environ.get("TRIPLETEX_API_URL") or "https://api-test.tripletex.tech/v2",
        port=int(os.environ.get("PORT") or 4000),
    )
