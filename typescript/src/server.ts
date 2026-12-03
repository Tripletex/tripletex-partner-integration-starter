import { randomBytes } from "node:crypto";
import express, { type NextFunction, type Request, type Response } from "express";
import session from "express-session";
import * as oauth from "openid-client";
import { loadConfig } from "./config.ts";
import { tokenStore } from "./tokenStore.ts";
import { type Company, oauthConfiguration } from "./tripletex.ts";

declare module "express-session" {
  interface SessionData {
    authorization: { codeVerifier: string; state: string };
  }
}

const config = loadConfig();
const tripletex = oauthConfiguration(config);

const app = express();
app.set("view engine", "ejs");
// In production the app runs behind a TLS proxy. Trusting it lets the Secure session cookie be set.
app.set("trust proxy", 1);
// The session holds the state and PKCE verifier while the customer is at Tripletex.
// In production with several processes or instances, use a shared store such as connect-redis and one fixed secret.
app.use(session({
  secret: randomBytes(32).toString("hex"),
  resave: false,
  saveUninitialized: false,
  cookie: { httpOnly: true, secure: config.activationUrl.startsWith("https:"), sameSite: "lax", maxAge: 10 * 60 * 1000 },
}));

// The activation URL is both where the connection starts and the OAuth redirect URI.
app.get(new URL(config.activationUrl).pathname, async (req, res) => {
  if (req.query.error === "access_denied") {
    res.render("cancelled");
    return;
  }

  if (!req.query.code && !req.query.error) {
    // In your app, sign the user in here.
    const codeVerifier = oauth.randomPKCECodeVerifier();
    const state = oauth.randomState();
    req.session.authorization = { codeVerifier, state };
    const authorizationUrl = oauth.buildAuthorizationUrl(tripletex, {
      redirect_uri: config.activationUrl,
      state,
      code_challenge: await oauth.calculatePKCECodeChallenge(codeVerifier),
      code_challenge_method: "S256",
    });
    res.redirect(authorizationUrl.href);
    return;
  }

  // Only a result that started in this browser is accepted, so a link from someone else cannot connect their company to this user.
  const authorization = req.session.authorization;
  delete req.session.authorization;
  if (!authorization || req.query.state !== authorization.state) {
    res.status(400).render("error");
    return;
  }
  const tokens = await oauth.authorizationCodeGrant(tripletex, new URL(req.originalUrl, config.activationUrl), {
    pkceCodeVerifier: authorization.codeVerifier,
    expectedState: authorization.state,
  });
  const company = tokens.company as Company;
  // In your app, save the company on the signed-in user's account here.
  await tokenStore.save({ companyId: company.id, companyName: company.name, refreshToken: tokens.refresh_token! });
  res.render("connected", { company });
});

app.use((error: Error, _req: Request, res: Response, _next: NextFunction) => {
  // Log the name and message only: the error's cause holds Tripletex's raw response, which can contain tokens.
  console.error(`${error.name}: ${error.message}`);
  res.status(502).render("error");
});

app.listen(config.port, () => {
  console.log(`Listening on http://localhost:${config.port}, connecting to ${config.tripletexUrl}`);
});
