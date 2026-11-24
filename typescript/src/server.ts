import { randomBytes } from "node:crypto";
import cookieParser from "cookie-parser";
import express, { type NextFunction, type Request, type Response } from "express";
import { loadConfig } from "./config.ts";
import { FileTokenStore } from "./tokenStore.ts";
import { type ExchangeResult, TripletexClient } from "./tripletex.ts";

const config = loadConfig();
const tripletex = new TripletexClient(config);
const tokenStore = new FileTokenStore("data/connections.json");

/** Exchanges waiting for the customer to confirm the company, by the random id in their browser's cookie. */
const pending = new Map<string, ExchangeResult>();
const PENDING_COOKIE = "pending_connection";
const PENDING_TTL_MS = 10 * 60 * 1000;

const app = express();
app.set("view engine", "ejs");
app.use(cookieParser());

// Tripletex sends the customer here with a one-time code once they activate the integration.
// The code is all the redirect carries: which company it is comes from exchanging it.
app.get("/activate", async (req, res) => {
  const { code } = req.query;
  if (typeof code !== "string") {
    res.status(400).render("error");
    return;
  }
  const exchange = await tripletex.exchangeCode(code);

  const id = randomBytes(32).toString("base64url");
  pending.set(id, exchange);
  setTimeout(() => pending.delete(id), PENDING_TTL_MS).unref();
  // SameSite=Lax keeps other sites from posting the confirm form on the customer's behalf.
  res.cookie(PENDING_COOKIE, id, { httpOnly: true, secure: true, sameSite: "lax", maxAge: PENDING_TTL_MS });
  // A redirect also drops the used code from the address bar and the browser history.
  res.redirect(303, "/confirm");
});

// The customer confirms the company before it is linked, so a forwarded activation link cannot connect
// someone else's company. In your app, this is where you link the company to the signed-in user.
app.get("/confirm", (req, res) => {
  const exchange = pending.get(req.cookies[PENDING_COOKIE]);
  if (!exchange) {
    res.status(400).render("error");
    return;
  }
  res.render("confirm", { company: exchange.company });
});

app.post("/confirm", async (req, res) => {
  const id = req.cookies[PENDING_COOKIE];
  const exchange = pending.get(id);
  if (!exchange) {
    res.status(400).render("error");
    return;
  }
  pending.delete(id);
  res.clearCookie(PENDING_COOKIE);

  const { refreshToken, company } = exchange;
  const sessionToken = await tripletex.createSessionToken(refreshToken);
  const connectedCompany = await tripletex.getCompany(sessionToken, company.id);
  await tokenStore.save({ companyId: company.id, companyName: company.name, refreshToken });
  res.render("connected", { company: connectedCompany });
});

// Customers see a generic page. The logged error names the endpoint and status, never the code or a token.
app.use((error: Error, _req: Request, res: Response, _next: NextFunction) => {
  console.error(error);
  res.status(502).render("error");
});

app.listen(config.port, () => {
  console.log(`Listening on http://localhost:${config.port}, calling ${config.apiUrl}`);
});
