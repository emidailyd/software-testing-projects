import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.FileReader;
import java.time.Duration;
import java.util.List;

public class EcommerceWorkflowDataDrivenTest {

    WebDriver driver;
    WebDriverWait wait;

    // data loaded from external file
    String email;
    String password;
    double priceMin;
    double priceMax;
    int updateQuantity;
    JsonArray addresses;

    double firstProductPrice;
    double secondProductPrice;
    String lastAddedProductName = "";

    // cycles through addresses array on each run
    private static int addressIndex = 0;

    @BeforeMethod
    public void setup() throws Exception {
        FileReader reader = new FileReader("src/test/resources/testdata.json");
        JsonObject data = JsonParser.parseReader(reader).getAsJsonObject();
        reader.close();

        email          = data.get("email").getAsString();
        password       = data.get("password").getAsString();
        priceMin       = data.get("priceMin").getAsDouble();
        priceMax       = data.get("priceMax").getAsDouble();
        updateQuantity = data.get("updateQuantity").getAsInt();
        addresses      = data.getAsJsonArray("addresses");

        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterMethod
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void automateEcommerceWorkflow() {
        driver.get("https://demowebshop.tricentis.com/");

        // preconditions: login and clear cart
        login();
        clearCart();

        // add two products in price range from data file
        firstProductPrice  = addProductInRange(priceMin, priceMax);
        secondProductPrice = addProductInRange(priceMin, priceMax);

        verifyCart();
        updateQuantityAndVerify();
        checkout();

        // postcondition: logout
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
        if (!radios.isEmpty() && !radios.getFirst().isSelected()) {
            radios.getFirst().click();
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

        // check 3 - arithmetic: cart total equals sum of both product prices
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
        qtyField.sendKeys(String.valueOf(updateQuantity));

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
        // pick next address from data file, cycling through the array
        JsonObject address = addresses.get(addressIndex % addresses.size()).getAsJsonObject();
        addressIndex++;

        driver.findElement(By.id("termsofservice")).click();
        driver.findElement(By.id("checkout")).click();

        // billing
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("billing-buttons-container")));

        WebElement billingAddressSelect = driver.findElement(By.id("billing-address-select"));
        if (billingAddressSelect.isDisplayed()) {
            new Select(billingAddressSelect).selectByVisibleText("New Address");
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("BillingNewAddress_FirstName")));
        }
        fillAddressForm("BillingNewAddress", address);
        driver.findElement(By.cssSelector("#billing-buttons-container input")).click();

        // shipping address
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("shipping-buttons-container")));

        WebElement shippingAddressSelect = driver.findElement(By.id("shipping-address-select"));
        if (shippingAddressSelect.isDisplayed()) {
            new Select(shippingAddressSelect).selectByVisibleText("New Address");
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("ShippingNewAddress_FirstName")));
            fillAddressForm("ShippingNewAddress", address);
        }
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

    private void fillAddressForm(String prefix, JsonObject address) {
        setField(prefix + "_FirstName", address.get("firstName").getAsString());
        setField(prefix + "_LastName",  address.get("lastName").getAsString());
        setField(prefix + "_Email",     address.get("email").getAsString());

        new Select(driver.findElement(By.id(prefix + "_CountryId")))
                .selectByVisibleText(address.get("country").getAsString());

        // wait for city field after country selection triggers page update
        wait.until(ExpectedConditions.elementToBeClickable(By.id(prefix + "_City")));

        setField(prefix + "_City",          address.get("city").getAsString());
        setField(prefix + "_Address1",      address.get("address1").getAsString());
        setField(prefix + "_ZipPostalCode", address.get("zip").getAsString());
        setField(prefix + "_PhoneNumber",   address.get("phone").getAsString());
    }

    private void setField(String fieldId, String value) {
        WebElement field = driver.findElement(By.id(fieldId));
        field.clear();
        field.sendKeys(value);
    }
}