# Swag Labs web tests

[![Web tests](https://github.com/ashifReza/swaglabs-login-to-CompleteBuy-automation/actions/workflows/web-tests.yml/badge.svg)](https://github.com/ashifReza/swaglabs-login-to-CompleteBuy-automation/actions/workflows/web-tests.yml)

Selenium and TestNG tests for the [Swag Labs](https://www.saucedemo.com/) demo shop, run on every push with GitHub Actions.

## What it checks

- **Login:** a shopper reaches the six products, and four refused logins each show the right message.
- **Checkout:** buying five products, with names, prices, 8% tax and the total checked before the order, then the confirmation and an empty cart after it.
- **Cart:** removing a product updates the list and the badge.
- **Delivery details:** each missing field stops the checkout and says what is needed.

Each test opens its own browser and waits for the page instead of sleeping, so tests don't depend on each other.

## Run it

You need Java 17 or newer, Maven and Chrome.

```sh
cd "swaglabs(Automation)"
mvn test
```

Set `HEADLESS=true` to run without a visible browser.
