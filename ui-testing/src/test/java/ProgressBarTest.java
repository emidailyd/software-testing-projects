import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class ProgressBarTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @AfterMethod
    public void teardown() {
        driver.quit();
    }

    @Test
    public void progressBarTest() {

        driver.get("https://demoqa.com/progress-bar");

        // wait for button to be present
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("startStopButton")));

        // verify initial value is 0
        String initialValue = driver.findElement(By.cssSelector(".progress-bar"))
                .getAttribute("aria-valuenow");
        Assert.assertEquals(initialValue, "0",
                "Initial progress should be 0.");

        // click Start using JS to bypass ad overlay
        WebElement startButton = wait.until(ExpectedConditions.presenceOfElementLocated(By.id("startStopButton")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", startButton);

        // wait until progress reaches 100
        wait.until(ExpectedConditions.attributeToBe(
                By.cssSelector(".progress-bar"), "aria-valuenow", "100"));

        // verify progress reached 100
        String finalValue = driver.findElement(By.cssSelector(".progress-bar"))
                .getAttribute("aria-valuenow");
        Assert.assertEquals(finalValue, "100",
                "Progress should reach 100.");

        // verify button text changed to Reset
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("resetButton")));
        String buttonText = driver.findElement(By.id("resetButton")).getText();
        Assert.assertEquals(buttonText, "Reset",
                "Button should change to Reset after completion.");
    }
}