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
// Tripletex only sends customers to https addresses, so the app runs behind TLS: your host's proxy, or a tunnel while you build.
app.set("trust proxy", 1);
// The session only carries the few minutes between sending the customer to Tripletex and their return.
// The default in-memory store suits one process. With several, use a shared store such as connect-redis and one shared secret from your configuration.
app.use(session({
  secret: randomBytes(32).toString("hex"),
  resave: false,
  saveUninitialized: false,
  cookie: { httpOnly: true, secure: true, sameSite: "lax", maxAge: 10 * 60 * 1000 },
}));

// Tripletex sends the customer here twice: from the marketplace to start, and back with the result.
app.get(new URL(config.activationUrl).pathname, async (req, res) => {
  if (req.query.error === "access_denied") {
    res.render("cancelled");
    return;
  }

  if (!req.query.code && !req.query.error) {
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

  // A result that did not start in this browser is refused, so a forwarded link cannot connect someone else's company.
  const authorization = req.session.authorization;
  delete req.session.authorization;
  if (!authorization) {
    res.status(400).render("error");
    return;
  }
  const tokens = await oauth.authorizationCodeGrant(tripletex, new URL(req.originalUrl, config.activationUrl), {
    pkceCodeVerifier: authorization.codeVerifier,
    expectedState: authorization.state,
  });
  const company = tokens.company as Company;
  // In your product, link the company to the signed-in user here.
  await tokenStore.save({ companyId: company.id, companyName: company.name, refreshToken: tokens.refresh_token! });
  res.render("connected", { company });
});

app.use((error: Error, _req: Request, res: Response, _next: NextFunction) => {
  // Only the name and message: an error's cause can hold the code or tokens.
  console.error(`${error.name}: ${error.message}`);
  res.status(502).render("error");
});

app.listen(config.port, () => {
  console.log(`Listening on http://localhost:${config.port}, connecting to ${config.tripletexUrl}`);
});
