import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;
import java.util.List;

public class EcommerceWorkflowTest {

    WebDriver driver;
    WebDriverWait wait;

    String email = System.getenv("DEMO_SHOP_EMAIL");
    String password = System.getenv("DEMO_SHOP_PASSWORD");

    double firstProductPrice;
    double secondProductPrice;
    String lastAddedProductName = "";

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void teardown() {
        driver.quit();
    }

    @Test
    public void automateEcommerceWorkflow() {
        driver.get("https://demowebshop.tricentis.com/");

        // 1 - login
        login();

        // 2 - clear cart and navigate to Desktops
        clearCart();

        // 3 - add two different available products in price range
        firstProductPrice = addProductInRange(500, 900);
        secondProductPrice = addProductInRange(500, 900);

        // 4 - verify cart contents and totals
        verifyCart();

        // 5 - update quantity and verify total updates
        updateQuantityAndVerify();

        // 6 - checkout
        checkout();

        // 7 - logout
        driver.findElement(By.linkText("Log out")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log in")));
        Assert.assertTrue(driver.findElement(By.linkText("Log in")).isDisplayed(),
                "Logout failed.");
    }

    private void login() {
        driver.findElement(By.linkText("Log in")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("Email")));

        driver.findElement(By.id("Email")).sendKeys(email);
        driver.findElement(By.id("Password")).sendKeys(password);
        driver.findElement(By.cssSelector("input[value='Log in']")).click();

        // check 1 - successful login
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Log out")));
        Assert.assertTrue(driver.findElement(By.linkText("Log out")).isDisplayed(),
                "Login failed.");
    }

    private void clearCart() {
        driver.get("https://demowebshop.tricentis.com/cart");

        List<WebElement> removeButtons = driver.findElements(
                By.cssSelector("input[name='removefromcart']"));

        if (!removeButtons.isEmpty()) {
            for (WebElement btn : removeButtons) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].checked = true;", btn);
            }
            driver.findElement(By.name("updatecart")).click();
        }

        driver.get("https://demowebshop.tricentis.com/desktops");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-item")));
    }

    private double addProductInRange(double min, double max) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-item")));

        List<WebElement> products = driver.findElements(By.className("product-item"));

        for (WebElement product : products) {
            String name = product.findElement(By.cssSelector("h2 a")).getText();

            if (name.equals(lastAddedProductName)) continue;

            String priceText = product.findElement(By.className("price"))
                    .getText().replace("$", "").replace(",", "").trim();

            double price = Double.parseDouble(priceText);

            if (price >= min && price <= max) {
                product.findElement(By.cssSelector("h2 a")).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-name")));

                // skip unavailable products (no Add to cart button)
                List<WebElement> addToCartButtons = driver.findElements(
                        By.cssSelector("input[value='Add to cart']"));
                if (addToCartButtons.isEmpty()) {
                    driver.navigate().back();
                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.className("product-item")));
                    continue;
                }

                configureIfNeeded();

                wait.until(ExpectedConditions.elementToBeClickable(
                        By.cssSelector("input[value='Add to cart']"))).click();
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".bar-notification")));

                lastAddedProductName = name;

                driver.navigate().back();
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.className("product-item")));

                return price;
            }
        }

        throw new RuntimeException("No available product found in price range $" + min + "-$" + max);
    }

    private void configureIfNeeded() {
        List<WebElement> radios = driver.findElements(By.cssSelector("input[type='radio']"));
        if (!radios.isEmpty() && !radios.get(0).isSelected()) {
            radios.get(0).click();
        }

        List<WebElement> selects = driver.findElements(
                By.cssSelector(".product-variant-line select"));
        for (WebElement sel : selects) {
            new Select(sel).selectByIndex(1);
        }
    }

    private void verifyCart() {
        driver.findElement(By.linkText("Shopping cart")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("cart-item-row")));

        // check 2 - both products are in cart
        List<WebElement> cartItems = driver.findElements(By.className("cart-item-row"));
        Assert.assertEquals(cartItems.size(), 2,
                "Cart should contain 2 products.");

        // check 3 - cart total equals sum of both product prices
        double expectedTotal = firstProductPrice + secondProductPrice;
        String totalText = driver.findElement(By.cssSelector(".order-total strong"))
                .getText().replace("$", "").replace(",", "").trim();
        double actualTotal = Double.parseDouble(totalText);

        Assert.assertEquals(actualTotal, expectedTotal, 0.01,
                "Cart total does not match sum of product prices.");
    }

    private void updateQuantityAndVerify() {
        double originalTotal = firstProductPrice + secondProductPrice;

        WebElement qtyField = driver.findElement(By.cssSelector(".qty-input"));
        qtyField.clear();
        qtyField.sendKeys("2");

        driver.findElement(By.name("updatecart")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("cart-item-row")));

        // check 4 - total increased after quantity update
        String updatedTotalText = driver.findElement(By.cssSelector(".order-total strong"))
                .getText().replace("$", "").replace(",", "").trim();
        double updatedTotal = Double.parseDouble(updatedTotalText);

        Assert.assertTrue(updatedTotal > originalTotal,
                "Updated total should be greater than original after quantity increase.");
    }

    private void checkout() {
        driver.findElement(By.id("termsofservice")).click();
        driver.findElement(By.id("checkout")).click();

        // billing
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("billing-buttons-container")));
        driver.findElement(By.cssSelector("#billing-buttons-container input")).click();

        // shipping address
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("shipping-buttons-container")));
        driver.findElement(By.cssSelector("#shipping-buttons-container input")).click();

        // shipping method
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("shipping-method-buttons-container")));
        driver.findElement(By.cssSelector("#shipping-method-buttons-container input")).click();

        // payment method
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("payment-method-buttons-container")));
        driver.findElement(By.cssSelector("#payment-method-buttons-container input")).click();

        // payment info
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("payment-info-buttons-container")));
        driver.findElement(By.cssSelector("#payment-info-buttons-container input")).click();

        // confirm order
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("confirm-order-buttons-container")));
        driver.findElement(By.cssSelector("#confirm-order-buttons-container input")).click();

        // check 5 - order confirmation displayed
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("order-completed")));
        Assert.assertTrue(driver.findElement(By.className("order-completed")).isDisplayed(),
                "Order confirmation not displayed.");
    }
}