# \# toolshop-playwright-java

# 

# Test automation framework for \[Toolshop](https://practicesoftwaretesting.com), built with Playwright Java and JUnit 5.

# 

# \## Requirements

# \- JDK 21+ (tested with JDK 26)

# \- Maven 3.9+

# 

# \## How to run

# ```bash

# mvn test-compile                 # check the build

# mvn test -Denv=public            # run against the public demo (default)

# mvn test -Denv=local             # run against local Toolshop (Docker)

# mvn test -Denv=buggy             # run against the buggy version

# ```

# Any value can be overridden, e.g. `-DbaseUrl=... -Dheadless=false`.

# 

# \## Structure

# ```

# src/test/java/com/toolshop/

# &#x20; core/            config, browser/session, test data, evidence on failure

# &#x20; api/clients/     API clients per module (product, cart, user...)

# &#x20; api/models/      models shared by UI and API

# &#x20; ui/pages/        page objects; selectors live only under ui/

# &#x20; ui/components/   reusable UI parts (ProductCard, CartRow)

# &#x20; workflows/       reusable business steps, no assertions

# &#x20; data/            dataset loaders

# &#x20; tests/base/      base classes: setup, teardown, cleanup

# &#x20; tests/atomic/    small feature-level tests (ui, api)

# &#x20; tests/workflows/ end-to-end tests per WF\_xxx

# src/test/resources/

# &#x20; env/             public / local / buggy properties

# &#x20; data/            JSON datasets (TD\_xxx)

# ```

