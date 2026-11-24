export interface Config {
  clientId: string;
  clientSecret: string;
  apiUrl: string;
  port: number;
}

export function loadConfig(): Config {
  const { TRIPLETEX_CLIENT_ID, TRIPLETEX_CLIENT_SECRET, TRIPLETEX_API_URL, PORT } = process.env;
  if (!TRIPLETEX_CLIENT_ID || !TRIPLETEX_CLIENT_SECRET) {
    console.error("Set TRIPLETEX_CLIENT_ID and TRIPLETEX_CLIENT_SECRET. Copy .env.example to .env and fill in your client credentials.");
    process.exit(1);
  }
  return {
    clientId: TRIPLETEX_CLIENT_ID,
    clientSecret: TRIPLETEX_CLIENT_SECRET,
    apiUrl: TRIPLETEX_API_URL || "https://api-test.tripletex.tech/v2",
    port: Number(PORT || 4000),
  };
}
