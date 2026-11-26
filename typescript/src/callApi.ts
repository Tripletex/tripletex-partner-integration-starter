import * as oauth from "openid-client";
import { loadConfig } from "./config.ts";
import { tokenStore } from "./tokenStore.ts";
import { getCompany, oauthConfiguration } from "./tripletex.ts";

// What your app does after the customer has left, for example in a scheduled job:
// trade the stored refresh token for an access token, which lasts an hour, then call the API.
// An invalid_grant error means the customer removed the integration, so mark the company disconnected.
const config = loadConfig();
const companyId = Number(process.argv[2]);
const connection = companyId ? await tokenStore.find(companyId) : undefined;
if (!connection) {
  console.error("Usage: npm run call-api -- <companyId>, for a company that is connected.");
  process.exit(1);
}
const tokens = await oauth.refreshTokenGrant(oauthConfiguration(config), connection.refreshToken);
console.log(await getCompany(config, tokens.access_token, companyId));
