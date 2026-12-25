package swaglabs;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void shopperSeesTheProductsAfterLogin() {
        loginAsShopper();

        assertTrue(driver.getCurrentUrl().endsWith("/inventory.html"), driver.getCurrentUrl());
        assertEquals(see("title").getText(), "Products");
        assertEquals(texts("inventory-item-name").size(), 6);
    }

    @DataProvider
    public Object[][] refusedLogins() {
        return new Object[][] {
            { "locked_out_user", PASSWORD, "Epic sadface: Sorry, this user has been locked out." },
            { "standard_user", "wrong", "Epic sadface: Username and password do not match any user in this service" },
            { "", PASSWORD, "Epic sadface: Username is required" },
            { "standard_user", "", "Epic sadface: Password is required" },
        };
    }

    @Test(dataProvider = "refusedLogins")
    public void refusedLoginExplainsWhy(String username, String password, String message) {
        login(username, password);

        assertEquals(see("error").getText(), message);
        assertEquals(driver.getCurrentUrl(), BASE_URL);
    }
}
