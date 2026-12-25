package swaglabs;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/** Opens a fresh browser for each test and holds the steps the tests share. */
abstract class BaseTest {

    static final String BASE_URL = "https://www.saucedemo.com/";
    // Public demo login, shown on the site's own login page
    static final String PASSWORD = "secret_sauce";

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    void openLoginPage() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1280,900");
        // Chrome's leaked-password warning would cover the page
        options.setExperimentalOption("prefs", Map.of("profile.password_manager_leak_detection", false));
        if (Boolean.parseBoolean(System.getenv("HEADLESS"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(BASE_URL);
    }

    @AfterMethod(alwaysRun = true)
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    static By test(String id) {
        return By.cssSelector("[data-test='" + id + "']");
    }

    WebElement see(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(test(id)));
    }

    void click(String id) {
        wait.until(ExpectedConditions.elementToBeClickable(test(id))).click();
    }

    void login(String username, String password) {
        see("username").sendKeys(username);
        see("password").sendKeys(password);
        click("login-button");
    }

    void loginAsShopper() {
        login("standard_user", PASSWORD);
        see("inventory-list");
    }

    List<String> texts(String id) {
        return driver.findElements(test(id)).stream().map(WebElement::getText).toList();
    }

    List<BigDecimal> prices() {
        return texts("inventory-item-price").stream().map(BaseTest::money).toList();
    }

    /** Turns "Item total: $29.99" into 29.99. */
    static BigDecimal money(String text) {
        return new BigDecimal(text.substring(text.indexOf('$') + 1));
    }
}
