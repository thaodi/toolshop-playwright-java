# toolshop-playwright-java

Test automation framework for [Toolshop](https://practicesoftwaretesting.com), built with Playwright Java and JUnit 5.

## Requirements
- JDK 21+ (tested with JDK 26)
- Maven 3.9+

## How to run
```bash
mvn test-compile                 # check the build
mvn test -Denv=public            # run against the public demo (default)
mvn test -Denv=local             # run against local Toolshop (Docker)
mvn test -Denv=buggy             # run against the buggy version
```
Any value can be overridden, e.g. `-DbaseUrl=... -Dheadless=false`.

## Structure
```
src/test/java/com/toolshop/
  core/            config, browser/session, test data, evidence on failure
  api/clients/     API clients per module (product, cart, user...)
  api/models/      models shared by UI and API
  ui/pages/        page objects; selectors live only under ui/
  ui/components/   reusable UI parts (ProductCard, CartRow)
  workflows/       reusable business steps, no assertions
  data/            dataset loaders
  tests/base/      base classes: setup, teardown, cleanup
  tests/atomic/    small feature-level tests (ui, api)
  tests/workflows/ end-to-end tests per WF_xxx
src/test/resources/
  env/             public / local / buggy properties
  data/            JSON datasets (TD_xxx)
```
