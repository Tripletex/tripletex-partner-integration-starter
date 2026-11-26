import { mkdir, readFile, writeFile } from "node:fs/promises";
import { dirname } from "node:path";

export interface Connection {
  companyId: number;
  companyName: string;
  refreshToken: string;
}

/** One refresh token per customer company. In production, keep them encrypted in your database. */
export interface TokenStore {
  save(connection: Connection): Promise<void>;
  find(companyId: number): Promise<Connection | undefined>;
}

/** Keeps connections in a JSON file that only the current user can read. */
export class FileTokenStore implements TokenStore {
  readonly #path: string;

  constructor(path: string) {
    this.#path = path;
  }

  async save(connection: Connection): Promise<void> {
    const connections = await this.#readAll();
    connections[connection.companyId] = connection;
    await mkdir(dirname(this.#path), { recursive: true, mode: 0o700 });
    await writeFile(this.#path, JSON.stringify(connections, null, 2), { mode: 0o600 });
  }

  async find(companyId: number): Promise<Connection | undefined> {
    return (await this.#readAll())[companyId];
  }

  async #readAll(): Promise<Record<number, Connection>> {
    try {
      return JSON.parse(await readFile(this.#path, "utf8"));
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === "ENOENT") {
        return {};
      }
      throw error;
    }
  }
}

export const tokenStore: TokenStore = new FileTokenStore("data/connections.json");
