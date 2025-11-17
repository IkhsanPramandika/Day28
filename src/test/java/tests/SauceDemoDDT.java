package tests;

import utils.ExcelReader;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import java.io.IOException;
import java.time.Duration;

public class SauceDemoDDT {
    WebDriver driver;

    @DataProvider(name = "LoginData")
    public Object[][] loginDataSupplier() throws IOException {

        String path = "src/test/java/resources/TestData.xlsx";
        return ExcelReader.getTestData(path, "LoginData");
    }

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com/");
    }

    @Test(dataProvider = "LoginData")
    public void testLoginDDT(String username, String password, String expectedStatus) {
        // 1. INPUT Data
        driver.findElement(By.id("user-name")).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();

        // 2. VALIDATIONS (Soft Assertions/Conditional Checks)
        // Cek apakah ada elemen yang menunjukkan kegagalan login
        boolean isErrorDisplayed = driver.findElements(By.cssSelector("h3[data-test='error']")).size() > 0;

        // 3. ASSERTIONS (Hard Assertions)
        switch (expectedStatus) {
            case "SUCCESS":
                // Assertion 1: Berhasil Login (Validasi URL)
                String actualUrl = driver.getCurrentUrl();
                Assert.assertTrue(actualUrl.contains("inventory.html"),
                        "ASSERTION FAILED: Gagal login untuk user: " + username);

                // Validation 1: Cek keberadaan logo
                boolean isLogoVisible = driver.findElement(By.className("app_logo")).isDisplayed();
                Assert.assertTrue(isLogoVisible, "VALIDATION FAILED: Logo tidak terlihat.");
                break;

            case "LOCKED":
                // Assertion 2: Locked User (Validasi pesan error spesifik)
                String actualError = driver.findElement(By.cssSelector("h3[data-test='error']")).getText();
                Assert.assertTrue(actualError.contains("Sorry, this user has been locked out."),
                        "ASSERTION FAILED: Pesan error locked out tidak muncul.");
                break;

            case "FAILURE":
                // Assertion 3: Gagal Login (Validasi keberadaan error message)
                Assert.assertTrue(isErrorDisplayed,
                        "ASSERTION FAILED: Pesan error login gagal tidak muncul untuk user: " + username);
                break;
        }
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}