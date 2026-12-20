import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class DynamicPropertiesTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterMethod
    public void teardown() {
        driver.quit();
    }

    @Test
    public void dynamicPropertiesTest() {

        driver.get("https://demoqa.com/dynamic-properties");

        // check 1 - "Will enable 5 seconds" button is initially disabled
        WebElement enableAfterBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.id("enableAfter")));
        Assert.assertFalse(enableAfterBtn.isEnabled(),
                "Button should be disabled initially.");

        // Wait until button becomes enabled, then verify
        wait.until(ExpectedConditions.elementToBeClickable(By.id("enableAfter")));

        // check 2 - button is now enabled after 5 seconds
        Assert.assertTrue(driver.findElement(By.id("enableAfter")).isEnabled(),
                "Button should be enabled after 5 seconds.");

        // check 3 - color change button has text-danger class (red color applied)
        String colorBtnClass = driver.findElement(By.id("colorChange")).getAttribute("class");
        if (colorBtnClass != null) {
            Assert.assertTrue(colorBtnClass.contains("text-danger"),
                    "Button should have text-danger class indicating color change.");
        }

        // check 4 - "Visible After 5 Seconds" button appears after delay
        WebElement visibleAfterBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("visibleAfter")));
        Assert.assertTrue(visibleAfterBtn.isDisplayed(),
                "Button should be visible after 5 seconds.");
    }
}