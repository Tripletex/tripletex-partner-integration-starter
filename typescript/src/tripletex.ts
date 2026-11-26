import * as oauth from "openid-client";
import type { Config } from "./config.ts";

export type Company = {
  id: number;
  name: string;
  /** Blank for companies without a Norwegian organization number. */
  organizationNumber: string;
};

/** Tripletex's OAuth 2.0 endpoints. Tripletex publishes no discovery document, so they are listed here. */
export function oauthConfiguration(config: Config): oauth.Configuration {
  return new oauth.Configuration(
    {
      issuer: config.tripletexUrl,
      authorization_endpoint: `${config.tripletexUrl}/oauth/authorize`,
      token_endpoint: `${config.tripletexUrl}/v2/oauth/token`,
    },
    config.clientId,
    undefined,
    oauth.ClientSecretBasic(config.clientSecret),
  );
}

/** One real API call. It needs no roles, so it works in every company, also one without accounting. */
export async function getCompany(config: Config, accessToken: string, companyId: number): Promise<Company> {
  const response = await fetch(`${config.tripletexUrl}/v2/company/${companyId}?fields=id,name,organizationNumber`, {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  if (!response.ok) {
    throw new Error(`Tripletex answered ${response.status} on /company/${companyId}`);
  }
  const { value } = await response.json();
  return value;
}
