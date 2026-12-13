# Finance Tracker — Selenium Test Suite

Automated browser tests for the **Finance Tracker** web application
(<https://github.com/ateebakmal/finance-tracker-devops-learning>), written for
*CSC418 DevOps for Cloud Computing, Assignment 3*.

* **33 test cases**, Java 17 + JUnit 5 + Selenium 4
* **Headless Chrome only** — the suite never opens a visible window, so it runs
  on a head-less AWS EC2 instance
* Executed **inside a Docker container** by the Jenkins pipeline that lives in
  the application repository

---

## What is covered

| Class | Tests | What it proves |
|---|---|---|
| `LoginPageTest` | TC-01 – TC-05 | The sign-in screen renders and its submit button obeys the form state |
| `SignupValidationTest` | TC-06 – TC-10 | Client-side validation refuses short passwords, mismatched confirmations and malformed addresses |
| `RouteProtectionTest` | TC-11 – TC-14 | Every private route bounces an anonymous visitor to `/login` |
| `AuthenticationFlowTest` | TC-15 – TC-23 | Register → create profile → dashboard → profile → log out → log back in, against the real PostgreSQL database |
| `CategoryAndTagTest` | TC-24 – TC-29 | A category and a tag are written through the API and found again after a full page reload |
| `NavigationTest` | TC-30 – TC-33 | The bottom navigation bar reaches every section of the signed-in app |

`AuthenticationFlowTest` and `CategoryAndTagTest` are the database tests: they
register an account with a **randomly generated address** on every run, so the
suite is safe to re-run against the same database as often as the pipeline
fires, and nothing is ever hard-coded to data that must already exist.

---

## How the tests find the application

`BaseTest` resolves the base URL in this order:

1. `-Dapp.url=…` (what the Jenkins pipeline passes)
2. the `APP_URL` environment variable
3. `http://localhost:3000` (local default)

The pipeline runs the container on the application's own Docker network and
points it at `http://frontend`, the Compose service name. Nothing in the suite
needs to know the EC2 instance's public IP address.

---

## Running the suite

### Inside Docker, the way Jenkins does it

```bash
docker run --rm \
  --network finance-tracker_default \
  -e APP_URL=http://frontend \
  -e CHROMEDRIVER=/usr/local/bin/chromedriver \
  -v "$PWD":/tests -w /tests \
  -v maven-repo:/root/.m2 \
  markhobson/maven-chrome:jdk-17 \
  mvn -B test
```

### From the bundled Dockerfile

```bash
docker build -t finance-tracker-tests:latest .
docker run --rm --network finance-tracker_default \
  -e APP_URL=http://frontend finance-tracker-tests:latest
```

### On a workstation, against a locally running app

```bash
mvn test -Dapp.url=http://localhost:3000
```

Requires JDK 17+, Maven 3.9+ and Chrome. Selenium Manager downloads a matching
ChromeDriver automatically when `CHROMEDRIVER` is not set.

---

## Reports

Maven Surefire writes both formats into `target/surefire-reports/`:

* `TEST-*.xml` — JUnit XML, parsed by the Jenkins **JUnit** plugin into the
  build's test-result trend
* `*.txt` — plain-text summaries, attached to the result e-mail

---

## Notes on reliability

* Every element the suite touches carries a `data-testid` attribute in the React
  source. Tailwind class names change whenever the design changes; a test id is
  a contract, so a restyle does not break the suite.
* One headless Chrome per test **class**, not per test method. Starting a
  browser costs about a second, and the ordered flows inside a class are
  deliberately cumulative.
* Chrome runs with `--no-sandbox` (the container runs as root) and
  `--disable-dev-shm-usage` (Docker's default 64 MB `/dev/shm` is too small for
  Chrome).
