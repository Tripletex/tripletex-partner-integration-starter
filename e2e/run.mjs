// Maintainer tooling, not part of the starter: a manual check before each release of the starters.
// Drives one starter app through an activation, the same way a customer's browser would.
// Usage: node e2e/run.mjs <app url> <activation redirect url from PUT /partnerIntegration/{id}/:activate>
// Exits non-zero on the first step that does not behave.

const [appUrl, activationUrl] = process.argv.slice(2);
if (!appUrl || !activationUrl) {
  console.error("Usage: node e2e/run.mjs <app url> <activation redirect url>");
  process.exit(2);
}

const code = new URL(activationUrl).searchParams.get("code");
const activateUrl = new URL("/activate", appUrl);
activateUrl.searchParams.set("code", code);

const browser = { Accept: "text/html" };
const activation = await fetch(activateUrl, { redirect: "manual", headers: browser });
expect([302, 303].includes(activation.status), `activation redirects to the confirm page (got ${activation.status})`);
const cookie = activation.headers.get("set-cookie").split(";")[0];

const confirmPage = await fetch(new URL("/confirm", appUrl), { headers: { ...browser, cookie } });
const confirmHtml = await confirmPage.text();
expect(confirmPage.status === 200, `confirm page loads (got ${confirmPage.status})`);
const companyName = confirmHtml.match(/<strong>(.*?)<\/strong>/)?.[1];
expect(Boolean(companyName), "confirm page names the company from the exchange");

const connected = await fetch(new URL("/confirm", appUrl), {
  method: "POST",
  headers: { ...browser, cookie },
});
const connectedHtml = await connected.text();
expect(connected.status === 200 && connectedHtml.includes("<h1>Connected</h1>"), `connecting succeeds (got ${connected.status})`);
expect(connectedHtml.includes(`<strong>${companyName}</strong>`), "the API call reads back the same company");

const replay = await fetch(activateUrl, { redirect: "manual", headers: browser });
expect(replay.status >= 400, `a used code is refused (got ${replay.status})`);

console.log(`OK: connected ${companyName}`);

function expect(condition, step) {
  if (!condition) {
    console.error(`FAILED: ${step}`);
    process.exit(1);
  }
  console.log(`ok - ${step}`);
}
