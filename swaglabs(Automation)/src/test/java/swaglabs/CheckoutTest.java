package swaglabs;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CheckoutTest extends BaseTest {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    private static final List<String> PRODUCT_IDS = List.of(
            "sauce-labs-backpack",
            "sauce-labs-bike-light",
            "sauce-labs-bolt-t-shirt",
            "sauce-labs-fleece-jacket",
            "sauce-labs-onesie");

    private static final List<String> PRODUCT_NAMES = List.of(
            "Sauce Labs Backpack",
            "Sauce Labs Bike Light",
            "Sauce Labs Bolt T-Shirt",
            "Sauce Labs Fleece Jacket",
            "Sauce Labs Onesie");

    @Test
    public void shopperBuysFiveProducts() {
        loginAsShopper();
        PRODUCT_IDS.forEach(id -> click("add-to-cart-" + id));
        assertEquals(see("shopping-cart-badge").getText(), "5");

        click("shopping-cart-link");
        see("cart-list");
        assertEquals(texts("inventory-item-name"), PRODUCT_NAMES);
        List<BigDecimal> cartPrices = prices();

        click("checkout");
        fillDeliveryDetails("Test", "Shopper", "1207");
        see("subtotal-label");
        assertEquals(texts("inventory-item-name"), PRODUCT_NAMES);
        assertEquals(prices(), cartPrices);

        BigDecimal subtotal = cartPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        assertEquals(money(see("subtotal-label").getText()), subtotal);
        assertEquals(money(see("tax-label").getText()), tax);
        assertEquals(money(see("total-label").getText()), subtotal.add(tax));

        click("finish");
        assertEquals(see("complete-header").getText(), "Thank you for your order!");
        assertTrue(driver.getCurrentUrl().endsWith("/checkout-complete.html"), driver.getCurrentUrl());
        assertTrue(driver.findElements(test("shopping-cart-badge")).isEmpty(), "The cart should be empty after the order");
    }

    @Test
    public void removingAProductUpdatesTheCart() {
        loginAsShopper();
        click("add-to-cart-sauce-labs-backpack");
        click("add-to-cart-sauce-labs-onesie");
        click("shopping-cart-link");
        click("remove-sauce-labs-backpack");

        assertEquals(texts("inventory-item-name"), List.of("Sauce Labs Onesie"));
        assertEquals(see("shopping-cart-badge").getText(), "1");
    }

    @DataProvider
    public Object[][] missingDetails() {
        return new Object[][] {
            { "", "Shopper", "1207", "Error: First Name is required" },
            { "Test", "", "1207", "Error: Last Name is required" },
            { "Test", "Shopper", "", "Error: Postal Code is required" },
        };
    }

    @Test(dataProvider = "missingDetails")
    public void checkoutNeedsAllDeliveryDetails(String first, String last, String postcode, String message) {
        loginAsShopper();
        click("add-to-cart-sauce-labs-backpack");
        click("shopping-cart-link");
        click("checkout");
        fillDeliveryDetails(first, last, postcode);

        assertEquals(see("error").getText(), message);
        assertTrue(driver.getCurrentUrl().endsWith("/checkout-step-one.html"), driver.getCurrentUrl());
    }

    private void fillDeliveryDetails(String first, String last, String postcode) {
        see("firstName").sendKeys(first);
        see("lastName").sendKeys(last);
        see("postalCode").sendKeys(postcode);
        click("continue");
    }
}
