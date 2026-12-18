# CLAUDE.md

Guidance for AI agents (Claude Code, etc.) working in this repository.
Read it before writing or changing code, and keep it up to date when a
convention changes.

## What this project is
UI + API test automation for Toolshop (https://practicesoftwaretesting.com),
a demo e-commerce app built for practicing testing.
Stack: **Java 21, Maven, Playwright for Java 1.65, JUnit 5 (Jupiter), Gson,
Datafaker, Allure**. There is no production code: everything is under
`src/test`.

## Commands
```bash
mvn test-compile                                   # must pass before any commit
mvn test                                           # all tests, env=public
mvn test -Denv=buggy                               # version with injected bugs
mvn test -Dtest=AT001_HomePageSmokeTest            # one class
mvn test -Dtest='WF002*'                           # pattern
mvn test -Dgroups=smoke                            # by @Tag (smoke | workflow)
mvn test -Dheadless=true -DbaseUrl=http://localhost:4200
mvn test -Dproxy=http://host:port -DproxyBypass=localhost   # behind a proxy
mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install chromium"
```
The last command downloads the browser build matching the Playwright
version in `pom.xml`; run it when a test fails with "Executable doesn't exist".

`proxy`/`proxyBypass` are optional; unset means a direct connection. Browser
and API contexts both use them. In a sandboxed agent container (e.g. Claude
Code on the web) the API tests need `-Dproxy="$HTTPS_PROXY"`, because
Playwright's `APIRequestContext` does not read proxy environment variables.
Always create API contexts with `BrowserManager.newApiContext()`.
Config lookup order (`core/Config`): `-Dkey` > env var (`baseUrl` ->
`BASE_URL`) > `src/test/resources/env/<env>.properties`.
Evidence of failed UI tests: `target/evidence/<testMethod>/failure.png` and
`trace.zip` (open with `mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="show-trace <path>"`
or https://trace.playwright.dev). Allure results: `target/allure-results`.

## Layout and responsibilities
```
src/test/java/com/toolshop/
  core/            Config, BrowserManager (ThreadLocal Playwright/Browser), FailureEvidence, Money
  api/clients/     one client per API module: ProductClient, UserClient, FavouriteClient
  api/models/      records shared by UI and API: Customer, Address
  ui/pages/        Page Objects: HomePage, ProductPage, CartPage, FavouritePage, LoginPage
  ui/components/   reusable parts: NavBar
  workflows/       reusable business steps (empty so far)
  data/            DatasetLoader + dataset records (SearchData, CartData, FavoriteData)
  tests/base/      BaseUITest (context/page per test, tracing), BaseAPITest (APIRequestContext)
  tests/atomic/    small tests: ui/AT001_*, api/AT002_*
  tests/workflows/ end-to-end tests: WF001_*, WF002_*, WF003_*
src/test/resources/
  env/             public | local | buggy .properties
  data/            WF_00x.json, each entry has an id TD_00x
```
Dependency direction: `tests -> workflows -> ui / api -> core`. `ui` and
`api` never depend on `tests`.

## Conventions (follow what the existing code does)
**Naming**
- Test classes: `AT0xx_<Feature>Test` for atomic, `WF0xx_<Flow>Test` for
  workflows; the next free number is the highest existing + 1.
- Test methods describe behavior: `cartHasCorrectLinesAndTotal`.
- Atomic tests use `@DisplayName("AT_00x ...")`; parameterized workflows use
  `@ParameterizedTest(name = "WF_00x [{0}]")` (records override `toString()`
  to return the dataset id).
- Tags: `@Tag("smoke")` for atomic, `@Tag("workflow")` for WF tests.

**Page Objects (`ui/`)**
- Constructor takes `Page`; locators are exposed as `public Locator xxx()`
  methods (suffix `Btn`, `Input`, `Txt` for the element type).
- Actions return `this` (or the next page) for chaining; reading methods
  return plain values or records (`HomePage.Card`, `CartPage.Row`).
- **No assertions in pages.** Selectors live only under `ui/`.
- Locator priority: `getByTestId` (the test id attribute is set to
  `data-test` in `BrowserManager`) > `getByRole` / `getByLabel` > CSS.
  No XPath for new code.
- Synchronize on what the app does, not on time: wrap actions that trigger
  a request in `page.waitForResponse(predicate, action)` (see
  `HomePage.waitForProducts`, `CartPage.setQuantity`), or wait for a locator
  state. **`Thread.sleep` and `page.waitForTimeout` are forbidden.**
- Prices are parsed with `core/Money.parse` into `BigDecimal`; never compare
  money as `double` or `String`.

**API clients (`api/clients/`)**
- Constructor takes an `APIRequestContext` (+ token when auth is needed).
- Setup helpers (e.g. `UserClient.register/login`) throw
  `IllegalStateException` on an unexpected status; query/read methods
  return `APIResponse` so tests can assert status and body.

**Tests**
- UI tests extend `BaseUITest`; API-only tests extend `BaseAPITest`.
- Assertions: JUnit `Assertions.*` for values, Playwright
  `PlaywrightAssertions.assertThat` for locators and pages (it auto-waits).
  Always pass a failure message that names the product/field.
- Comment each block with the step number of the test case
  (`// Step 9: ...`), matching the WF specification.
- Data-driven: datasets in `resources/data/WF_00x.json`, loaded through
  `DatasetLoader.load(file, new TypeToken<List<X>>() {})`; dataset records
  have a `validate()` that the test calls first.
- **Independence:** every test creates the data it needs (new customer via
  `UserClient.register` with a unique email) and cleans up what it created
  (cart rows, favorites). Never rely on test order or shared accounts.
- Prefer API for setup and cross-checks, UI for the behavior under test.

## Environments
| env | target | notes |
|---|---|---|
| `public` (default) | practicesoftwaretesting.com | shared demo: read-only flows and self-cleaning tests only; `headless=false` in file |
| `buggy` | with-bugs.practicesoftwaretesting.com | has deliberate bugs: failures here can be **real findings** |
| `local` | Docker Toolshop | file is incomplete: pass `-DbaseUrl` and `-DapiUrl` |

## Exploring the UI with Playwright MCP
`.mcp.json` registers the Playwright MCP server (`@playwright/mcp`, pinned)
with `--test-id-attribute data-test`, Java codegen and output in
`target/playwright-mcp/`. Locally it opens a visible browser; in the cloud
environment `PLAYWRIGHT_MCP_HEADLESS`, `PLAYWRIGHT_MCP_SANDBOX=false` and
`PLAYWRIGHT_MCP_EXECUTABLE_PATH` make it run headless in the container.

Use it to **explore before writing code**, for example for a new workflow:
1. Walk the business steps of the spec in the browser (navigate, click, fill)
   and take `browser_snapshot` after the page settles (`browser_wait_for`).
2. Read locators from the snapshot (role + name) and the `data-test`
   attributes; note which requests fire (`browser_network_requests`) so page
   methods can wait on them.
3. Write or extend Page Objects / components by hand, following the
   conventions above. The Java that MCP prints is a draft for discovery
   only: never paste it into tests (it uses positions, `ref`s and no waits).
4. Record observed behavior that differs from the spec (the plan asks for
   it) instead of assuming.

MCP is for exploration and debugging (reproducing a failing step); test
pass/fail is always decided by the Maven/JUnit suite. Keep browsing of the
public demo modest.

## Rules for AI agents
- Read the related page/client/test before writing new ones; reuse and
  extend instead of duplicating.
- Never weaken or delete an assertion, add `@Disabled`, or lengthen a
  timeout to make a test pass. Classify every failure as **product bug**,
  **flaky/sync issue** or **broken locator/test**, with evidence (error,
  screenshot, trace, API response).
- On `env=buggy`, a failing assertion is first assumed to be a product bug:
  report it, do not "fix" the test.
- Run `mvn test-compile` and the tests you touched before saying work is
  done; if they could not be run (no network, etc.), say so.
- Do not hard-code credentials or URLs in tests; use `Config` and data files.
- Do not run load or destructive tests against the public demo.
- Write code, comments and commit messages in English.

## Known issues (do not copy these patterns; fix only when asked)
- `BrowserManager.close()` calls `browser()`/`playwright()`, which lazily
  create instances, so it launches a browser just to close it (e.g. in
  `BaseAPITest`).
- `FailureEvidence` names the folder after the test method only, so the
  datasets of a parameterized test overwrite each other's evidence.
- `WF002` step 15 (verify cart after refresh) has no assertions yet; the
  method declares an unused `throws InterruptedException`.
- `WF003` has no `@Tag` and registers users with a real-looking
  `@gmail.com` domain; prefer `@example.com` or Datafaker.
- `local.properties` lacks `baseUrl`/`apiUrl`/`headless`/`timeoutMs` and has
  `trace=retain-on-failures` (typo). The `trace`, `browser`,
  `navigationTimeoutMs` and `readOnly` keys are not read by `Config` yet.
- `HomePage.pagination()` uses XPath.
- `README.md` markdown is broken (every line is prefixed with `# ` and
  escaped).
