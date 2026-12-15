# eBayTest001

Selenium WebDriver + TestNG + Maven test automation project for the eBay web
application, covering **login** and **create account** scenarios. Built with
the Page Object Model.

> **Disclaimer:** This is a personal learning project and is not affiliated
> with eBay. eBay uses bot protection (CAPTCHA), so tests against the live
> site can be blocked. Use responsibly, with a dedicated test account, and
> respect eBay's terms of use.

## Tech stack

- Java 17+
- Selenium WebDriver 4.x (drivers managed by Selenium Manager)
- TestNG
- Maven
- Logback / SLF4J

## Project structure

```
src
├── main/java/.../pages     Page objects (BasePage, LoginPage, RegistrationPage)
├── main/java/.../utils     DriverFactory, ConfigReader
├── test/java/.../base      BaseTest (browser setup and teardown)
├── test/java/.../tests     LoginTest, RegistrationTest
└── test/resources          config.properties
```

## Test scenarios

**Login**
- Login page loads
- Empty, unknown, or malformed username is rejected
- Wrong password is rejected
- Password field is masked
- Valid login succeeds (needs real test credentials)

**Create account**
- Registration form loads (Personal tab)
- Empty form and missing required fields are blocked
- Invalid email formats are rejected
- Weak passwords are rejected
- Password field is masked
- Valid registration and duplicate email (opt-in, submits to eBay)

## Prerequisites

- JDK 17 or newer
- Maven 3.9+
- Google Chrome (Firefox or Edge also supported)

## Running the tests

```bash
mvn test
```

Options (all optional):

```bash
mvn test -Dbrowser=firefox          # chrome (default), firefox, edge
mvn test -Dheadless=true            # run without a visible browser
mvn test -Debay.username=<email> -Debay.password=<password>   # enables login tests
mvn test -Debay.register=true -Dregister.email.domain=<your-domain>   # enables submitting registration tests
```

Never commit credentials. Pass them at run time or through the
`EBAY_USERNAME` and `EBAY_PASSWORD` environment variables.

## Configuration

Defaults live in `src/test/resources/config.properties`. Any value can be
overridden with `-D<key>=<value>` on the command line.

## Known limitations

- eBay may show a CAPTCHA or error page to automated browsers. Tests that
  reach the form can fail for that reason alone.
- Locators can change when eBay updates its pages and may need updating.

## Roadmap

- Screenshot on failure
- HTML test report
- CI with GitHub Actions