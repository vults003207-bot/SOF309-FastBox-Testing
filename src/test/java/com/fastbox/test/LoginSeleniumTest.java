
package com.fastbox.test;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.time.Duration;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.JavascriptExecutor;

import static org.junit.jupiter.api.Assertions.*;

public class LoginSeleniumTest {

    private WebDriver driver;

    private final String BASE_URL =
            "http://localhost:8080/QuanLyQuanAn/login";

    @BeforeEach
    public void setUp() {
        driver = new ChromeDriver();
        driver.get(BASE_URL);
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // SEL-01: Kiểm tra username để trống
    @Test
    public void testUsernameRong() {

        WebElement username =
                driver.findElement(By.name("username"));

        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();

        Boolean result = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].validity.valueMissing;",
                    username
                );

        assertTrue(result);
    }

    // SEL-02: Kiểm tra password để trống
    @Test
    public void testPasswordRong() {

        WebElement username =
                driver.findElement(By.name("username"));

        WebElement password =
                driver.findElement(By.name("password"));

        username.sendKeys("admin");

        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();

        Boolean result = (Boolean)
                ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].validity.valueMissing;",
                    password
                );

        assertTrue(result);
    }
    

    // SEL-03: Đăng nhập thành công bằng ADMIN
    @Test
    public void testDangNhapAdminThanhCong() {

        driver.findElement(By.name("username"))
              .sendKeys("admin");

        driver.findElement(By.name("password"))
              .sendKeys("123456");

        driver.findElement(
            By.cssSelector("button[type='submit']")
        ).click();

        WebDriverWait wait = new WebDriverWait(
            driver, Duration.ofSeconds(10)
        );

        wait.until(ExpectedConditions.urlContains("/admin/monan"));

        assertTrue(
            driver.getCurrentUrl().contains("/admin/monan")
        );
    }
    

    // SEL-04: Đăng nhập sai mật khẩu
    @Test
    public void testDangNhapSaiMatKhau() {

        driver.findElement(By.name("username"))
              .sendKeys("admin");

        driver.findElement(By.name("password"))
              .sendKeys("sai123");

        driver.findElement(
            By.cssSelector("button[type='submit']")
        ).click();

        WebDriverWait wait = new WebDriverWait(
            driver, Duration.ofSeconds(10)
        );

        wait.until(
            ExpectedConditions.presenceOfElementLocated(
                By.name("username")
            )
        );

        assertTrue(
            driver.getCurrentUrl().contains("/login")
        );

        assertTrue(
            driver.findElement(By.name("password")).isDisplayed()
        );
    }
    

   @Test
   public void testDangNhapOrderThanhCong() {

    driver.findElement(By.name("username"))
          .sendKeys("order01");

    driver.findElement(By.name("password"))
          .sendKeys("123456");

    driver.findElement(
        By.cssSelector("button[type='submit']")
    ).click();

    WebDriverWait wait = new WebDriverWait(
        driver, Duration.ofSeconds(10)
    );

    wait.until(ExpectedConditions.urlContains("/order"));

    assertTrue(driver.getCurrentUrl().contains("/order"));
  }


@Test
public void testDangNhapChuanBiThanhCong() {

    driver.findElement(By.name("username"))
          .sendKeys("chuanbi01");

    driver.findElement(By.name("password"))
          .sendKeys("123456");

    driver.findElement(
        By.cssSelector("button[type='submit']")
    ).click();

    WebDriverWait wait = new WebDriverWait(
        driver, Duration.ofSeconds(10)
    );

    wait.until(ExpectedConditions.urlContains("/chuanbi"));

    assertTrue(driver.getCurrentUrl().contains("/chuanbi"));
}

}
