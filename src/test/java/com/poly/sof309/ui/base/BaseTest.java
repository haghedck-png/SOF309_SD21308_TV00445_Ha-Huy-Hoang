package com.poly.sof309.ui.base;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

public class BaseTest {
    protected WebDriver driver;
    // Kiểm tra lại Context Path trên Tomcat của bạn (ví dụ: http://localhost:8080/DuAnQLCC hoặc http://localhost:8080)
    protected final String BASE_URL = "http://localhost:8080/sof309_assignment_war_exploded/";

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        // Sẵn sàng cho chế độ chạy ngầm (Headless) khi lên GitHub Actions ở Tuần 5
        if (System.getenv("CI") != null) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}