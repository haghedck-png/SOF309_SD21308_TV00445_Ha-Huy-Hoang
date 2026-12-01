package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // 1. Locators khớp chính xác 100% với WEB-INF/views/dang-nhap.jsp
    private By tabRoleCudan = By.id("roleCudan");
    private By tabRoleBanQuanLy = By.id("roleBanquanly");
    private By btnFillDemo = By.id("btnFillDemo");

    private By txtUsername = By.id("username");
    private By txtPassword = By.id("password");
    private By btnLogin = By.id("btnSubmitLogin");
    private By lblErrorMessage = By.id("errorBanner");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // 2. Các hành động trên trang
    public void open(String url) {
        driver.get(url);
    }

    public void selectRoleBanQuanLy() {
        wait.until(ExpectedConditions.elementToBeClickable(tabRoleBanQuanLy)).click();
    }

    public void selectRoleCuDan() {
        wait.until(ExpectedConditions.elementToBeClickable(tabRoleCudan)).click();
    }

    public void clickFillDemo() {
        wait.until(ExpectedConditions.elementToBeClickable(btnFillDemo)).click();
    }

    public void enterUsername(String username) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        el.clear();
        el.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        el.clear();
        el.sendKeys(password);
    }

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(btnLogin));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", btn);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblErrorMessage)).getText();
    }
    public void selectRole(String role) {
        if ("banquanly".equalsIgnoreCase(role)) {
            selectRoleBanQuanLy();
        } else {
            selectRoleCuDan();
        }
    }
}