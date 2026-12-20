import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

import java.time.Duration;

public class WebTablesPaginationTest {

    WebDriver driver;
    WebDriverWait wait;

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

    private void jsClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    @Test
    public void webTablesPaginationTest() {

        driver.get("https://demoqa.com/webtables");
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("addNewRecordButton")));

        // add 8 rows to create 2nd page
        for (int i = 0; i < 8; i++) {
            jsClick(wait.until(ExpectedConditions.elementToBeClickable(
                    By.id("addNewRecordButton"))));

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstName")));

            driver.findElement(By.id("firstName")).sendKeys("Test");
            driver.findElement(By.id("lastName")).sendKeys("User" + i);
            driver.findElement(By.id("userEmail")).sendKeys("test" + i + "@test.com");
            driver.findElement(By.id("age")).sendKeys("25");
            driver.findElement(By.id("salary")).sendKeys("10000");
            driver.findElement(By.id("department")).sendKeys("IT");

            driver.findElement(By.id("submit")).click();

            wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("firstName")));
        }

        // verify second page exists
        String pageInfo = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".pagination strong"))).getText();
        Assert.assertTrue(pageInfo.contains("2"),
                "Should have at least 2 pages, but got: " + pageInfo);

        // navigate to page 2
        jsClick(wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Next')]"))));

        // verify we are on page 2
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector(".pagination strong"), "2 of 2"));
        String currentPageInfo = driver.findElement(
                By.cssSelector(".pagination strong")).getText();
        Assert.assertEquals(currentPageInfo, "2 of 2",
                "Should be on page 2.");

        // delete first row on page 2
        jsClick(wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("(//span[@title='Delete'])[1]"))));

        // should return to page 1 with only 1 page total
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector(".pagination strong"), "1 of 1"));
        String newPageInfo = driver.findElement(
                By.cssSelector(".pagination strong")).getText();
        Assert.assertEquals(newPageInfo, "1 of 1",
                "Should be back on page 1 of 1 after deletion.");
    }
}