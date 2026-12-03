/**
 * Calls the API for a connected company, as a scheduled job in your app would. The stored refresh token is exchanged
 * for an access token that is valid for an hour. Tripletex does not rotate refresh tokens, so the stored one stays
 * valid. A refresh refused with invalid_grant means the connection has ended, usually because the customer removed
 * the integration.
 */

import * as oauth from "openid-client";
import { loadConfig } from "./config.ts";
import { tokenStore } from "./tokenStore.ts";
import { getCompany, oauthConfiguration } from "./tripletex.ts";

const config = loadConfig();
const companyId = Number(process.argv[2]);
const connection = companyId ? await tokenStore.find(companyId) : undefined;
if (!connection) {
  console.error("Usage: npm run call-api -- <companyId>, for a company that is connected.");
  process.exit(1);
}
let tokens: oauth.TokenEndpointResponse;
try {
  tokens = await oauth.refreshTokenGrant(oauthConfiguration(config), connection.refreshToken);
} catch (error) {
  if (error instanceof oauth.ResponseBodyError && error.error === "invalid_grant") {
    // In your app, mark the company disconnected here.
    console.error(`The connection to company ${companyId} has ended.`);
    process.exit(1);
  }
  throw error;
}
console.log(await getCompany(config, tokens.access_token, companyId));
