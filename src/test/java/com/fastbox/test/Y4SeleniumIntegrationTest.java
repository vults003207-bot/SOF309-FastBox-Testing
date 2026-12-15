package com.fastbox.test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.openqa.selenium.support.ui.ExpectedConditions.alertIsPresent;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Y4SeleniumIntegrationTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private static final String BASE_URL =
            "http://localhost:8080/QuanLyQuanAn";

    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "123456";

    private final String tenMon =
            "Selenium Test " + UUID.randomUUID().toString().substring(0, 8);

    @BeforeEach
    void batDau() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void ketThuc() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Y4 - Admin thêm, xem, sửa và xóa món ăn")
    void adminCRUDMonAnBangSelenium() {

        // 1. Đăng nhập Admin
        driver.get(BASE_URL + "/login");

        driver.findElement(By.name("username")).sendKeys(ADMIN_USER);
        driver.findElement(By.name("password")).sendKeys(ADMIN_PASS);
        driver.findElement(
                By.cssSelector("button[type='submit']")
        ).click();

        wait.until(d ->
                d.getCurrentUrl().contains("/admin/monan")
        );

        // 2. Mở form thêm món
        driver.findElement(
                By.linkText("+ Thêm món ăn")
        ).click();

        // 3. Nhập thông tin món ăn
        driver.findElement(By.name("tenMon")).sendKeys(tenMon);
        driver.findElement(By.name("loaiMon")).sendKeys("Test Selenium");
        driver.findElement(By.name("donGia")).sendKeys("25000");
        driver.findElement(By.name("donViTinh")).sendKeys("Phần");

        // 4. Thêm món
        driver.findElement(
                By.cssSelector("#form button[type='submit']")
        ).click();

        wait.until(d ->
                d.getPageSource().contains(tenMon)
        );

        // 5. Kiểm tra món đã xuất hiện
        By dongMon = By.xpath(
                "//tr[contains(.,'" + tenMon + "')]"
        );

        WebElement row = wait.until(
                d -> d.findElement(dongMon)
        );

        assertTrue(row.getText().contains(tenMon),
                "Món ăn mới phải xuất hiện trong danh sách");

        // 6. Sửa món ăn
        row.findElement(By.linkText("Sửa")).click();

        WebElement tenMonInput = wait.until(
                d -> d.findElement(By.cssSelector(
                        "#form input[name='tenMon']"))
        );

        tenMonInput.clear();
        tenMonInput.sendKeys(tenMon + " Updated");

        driver.findElement(
                By.cssSelector("#form button[type='submit']")
        ).click();

        wait.until(d ->
                d.getPageSource().contains(tenMon + " Updated")
        );

        assertTrue(driver.getPageSource().contains(tenMon + " Updated"),
                "Tên món phải được cập nhật");

        // 7. Xóa món ăn
        WebElement rowUpdated = driver.findElement(
                By.xpath("//tr[contains(.,'" + tenMon + " Updated')]")
        );

        rowUpdated.findElement(By.cssSelector(
                "form button[type='submit']"
        )).click();

        wait.until(alertIsPresent()).accept();

        wait.until(d ->
                d.findElements(By.xpath(
                        "//tr[contains(.,'" + tenMon + " Updated')]"
                )).isEmpty()
        );

        // 8. Xác nhận đã xóa
        assertTrue(driver.findElements(
                By.xpath("//tr[contains(.,'" + tenMon + " Updated')]")
        ).isEmpty(), "Món ăn phải được xóa khỏi danh sách");
    }
}
