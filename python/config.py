import os
import sys
from dataclasses import dataclass

from dotenv import load_dotenv


@dataclass(frozen=True)
class Config:
    client_id: str
    client_secret: str
    activation_url: str
    tripletex_url: str
    port: int


def load_config() -> Config:
    load_dotenv()
    client_id = os.environ.get("TRIPLETEX_CLIENT_ID")
    client_secret = os.environ.get("TRIPLETEX_CLIENT_SECRET")
    activation_url = os.environ.get("ACTIVATION_URL")
    tripletex_url = os.environ.get("TRIPLETEX_URL")
    if not client_id or not client_secret or not activation_url or not tripletex_url:
        sys.exit("Set TRIPLETEX_CLIENT_ID, TRIPLETEX_CLIENT_SECRET, ACTIVATION_URL and TRIPLETEX_URL. Copy .env.example to .env and fill them in.")
    return Config(
        client_id=client_id,
        client_secret=client_secret,
        activation_url=activation_url,
        tripletex_url=tripletex_url,
        port=int(os.environ.get("PORT") or 4000),
    )
