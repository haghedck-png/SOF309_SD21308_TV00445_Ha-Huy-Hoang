package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class TaiKhoanPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // 1. Khai báo Locators (Kiểm tra lại id/name trong WEB-INF/views/banquanly/quan-ly-tai-khoan.jsp)
    private By btnOpenAddModal = By.xpath("//button[contains(text(),'Thêm') or contains(text(),'Tạo tài khoản')]");
    private By txtTenDangNhap = By.name("tenDangNhap");
    private By txtMatKhau = By.name("matKhau");
    private By cboVaiTro = By.name("vaiTro");
    private By btnSubmit = By.xpath("//form//button[@type='submit']");
    private By lblSuccessMessage = By.cssSelector(".alert-success, .toast-success");

    public TaiKhoanPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // 2. Các hành động trên trang
    public void open(String url) {
        driver.get(url);
    }

    public void createAccount(String username, String password, String vaiTro) {
        // Bỏ comment dòng dưới nếu form nằm trong Modal cần bấm nút mở trước
        // wait.until(ExpectedConditions.elementToBeClickable(btnOpenAddModal)).click();

        WebElement userEl = wait.until(ExpectedConditions.visibilityOfElementLocated(txtTenDangNhap));
        userEl.clear();
        userEl.sendKeys(username);

        WebElement passEl = wait.until(ExpectedConditions.visibilityOfElementLocated(txtMatKhau));
        passEl.clear();
        passEl.sendKeys(password);

        WebElement roleEl = wait.until(ExpectedConditions.visibilityOfElementLocated(cboVaiTro));
        new Select(roleEl).selectByVisibleText(vaiTro);

        wait.until(ExpectedConditions.elementToBeClickable(btnSubmit)).click();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblSuccessMessage)).getText();
    }
}