package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class CanHoPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // 1. Khai báo Locators (Kiểm tra lại id/name trong WEB-INF/views/banquanly/so-do-can-ho.jsp)
    private By firstCanHoCard = By.cssSelector(".can-ho-card, .apartment-item, table tbody tr:first-child");
    private By txtDienTich = By.name("dienTich");
    private By cboTrangThai = By.name("trangThai");
    private By txtGhiChu = By.name("ghiChu");
    private By btnLuu = By.xpath("//button[@type='submit' and (contains(text(),'Lưu') or contains(text(),'Cập nhật'))]");
    private By lblSuccessMessage = By.cssSelector(".alert-success, .toast-success");

    public CanHoPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // 2. Các hành động trên trang
    public void open(String url) {
        driver.get(url);
    }

    public void selectFirstCanHo() {
        wait.until(ExpectedConditions.elementToBeClickable(firstCanHoCard)).click();
    }

    public void updateCanHoInfo(String dienTich, String trangThai, String ghiChu) {
        WebElement inputDienTich = wait.until(ExpectedConditions.visibilityOfElementLocated(txtDienTich));
        inputDienTich.clear();
        inputDienTich.sendKeys(dienTich);

        WebElement selectElement = wait.until(ExpectedConditions.visibilityOfElementLocated(cboTrangThai));
        Select select = new Select(selectElement);
        select.selectByVisibleText(trangThai); // Hoặc đổi thành selectByValue(trangThai)

        WebElement inputGhiChu = wait.until(ExpectedConditions.visibilityOfElementLocated(txtGhiChu));
        inputGhiChu.clear();
        inputGhiChu.sendKeys(ghiChu);

        wait.until(ExpectedConditions.elementToBeClickable(btnLuu)).click();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblSuccessMessage)).getText();
    }
}
