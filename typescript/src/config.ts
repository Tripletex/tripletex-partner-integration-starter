export interface Config {
  clientId: string;
  clientSecret: string;
  activationUrl: string;
  tripletexUrl: string;
  port: number;
}

export function loadConfig(): Config {
  const { TRIPLETEX_CLIENT_ID, TRIPLETEX_CLIENT_SECRET, ACTIVATION_URL, TRIPLETEX_URL, PORT } = process.env;
  if (!TRIPLETEX_CLIENT_ID || !TRIPLETEX_CLIENT_SECRET || !ACTIVATION_URL || !TRIPLETEX_URL) {
    console.error("Set TRIPLETEX_CLIENT_ID, TRIPLETEX_CLIENT_SECRET, ACTIVATION_URL and TRIPLETEX_URL. Copy .env.example to .env and fill them in.");
    process.exit(1);
  }
  return {
    clientId: TRIPLETEX_CLIENT_ID,
    clientSecret: TRIPLETEX_CLIENT_SECRET,
    activationUrl: ACTIVATION_URL,
    tripletexUrl: TRIPLETEX_URL,
    port: Number(PORT || 4000),
  };
}
