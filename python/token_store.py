import json
from pathlib import Path
from typing import Protocol, TypedDict


class Connection(TypedDict):
    company_id: int
    company_name: str
    refresh_token: str


class TokenStore(Protocol):
    """One refresh token per customer company. In production, keep them encrypted in your database."""

    def save(self, connection: Connection) -> None: ...

    def find(self, company_id: int) -> Connection | None: ...


class FileTokenStore:
    """Keeps connections in a JSON file that only the current user can read."""

    def __init__(self, path: Path):
        self._path = path

    def save(self, connection: Connection) -> None:
        connections = self._read_all()
        connections[str(connection["company_id"])] = connection
        self._path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
        self._path.touch(mode=0o600)
        self._path.write_text(json.dumps(connections, indent=2))

    def find(self, company_id: int) -> Connection | None:
        return self._read_all().get(str(company_id))

    def _read_all(self) -> dict[str, Connection]:
        return json.loads(self._path.read_text()) if self._path.exists() else {}


token_store: TokenStore = FileTokenStore(Path("data/connections.json"))
