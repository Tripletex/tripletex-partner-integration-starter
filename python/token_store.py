import json
import os
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Protocol


@dataclass(frozen=True)
class Connection:
    company_id: int
    company_name: str
    refresh_token: str


class TokenStore(Protocol):
    """One refresh token per customer company. Replace the file store with your database before production."""

    def save(self, connection: Connection) -> None: ...


class FileTokenStore:
    """Keeps connections in a JSON file that only the current user can read."""

    def __init__(self, path: str):
        self._path = Path(path)

    def save(self, connection: Connection) -> None:
        connections = json.loads(self._path.read_text()) if self._path.exists() else {}
        connections[str(connection.company_id)] = asdict(connection)
        self._path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
        with os.fdopen(os.open(self._path, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600), "w") as file:
            json.dump(connections, file, indent=2)
