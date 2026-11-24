import type { Config } from "./config.ts";

export interface Company {
  id: number;
  name: string;
  /** Blank for companies without a Norwegian organization number. */
  organizationNumber: string;
}

export interface ExchangeResult {
  refreshToken: string;
  company: Company;
}

/** The three Tripletex API calls the partner integration flow needs. */
export class TripletexClient {
  readonly #config: Config;

  constructor(config: Config) {
    this.#config = config;
  }

  /** Redeems the one-time code from the activation redirect. A code works once, within 60 seconds. */
  exchangeCode(code: string): Promise<ExchangeResult> {
    return this.#post("/partnerIntegration/activation/:exchange", { code });
  }

  /** Trades a refresh token for a session token that is valid for 15 minutes. */
  async createSessionToken(refreshToken: string): Promise<string> {
    const session = await this.#post<{ token: string }>("/token/session/:createFromRefreshToken", { refreshToken, ttlSeconds: 900 });
    return session.token;
  }

  /** Needs no roles, so it works in every company, also one without accounting. */
  getCompany(sessionToken: string, companyId: number): Promise<Company> {
    return this.#request(`/company/${companyId}?fields=id,name,organizationNumber`, {
      headers: { Authorization: `Bearer ${sessionToken}` },
    });
  }

  /** Calls that only the integration may make authenticate with its client credentials. */
  #post<T>(path: string, body: object): Promise<T> {
    const credentials = Buffer.from(`${this.#config.clientId}:${this.#config.clientSecret}`).toString("base64");
    return this.#request(path, {
      method: "POST",
      headers: { Authorization: `Basic ${credentials}`, "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
  }

  async #request<T>(path: string, init: RequestInit): Promise<T> {
    const response = await fetch(this.#config.apiUrl + path, init);
    if (!response.ok) {
      throw new Error(`Tripletex answered ${response.status} on ${path.split("?")[0]}`);
    }
    const { value } = await response.json();
    return value;
  }
}
