package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.base.BaseTest;
import com.poly.sof309.ui.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class LoginTest extends BaseTest {

    @Test(description = "TC_UI_01: Đăng nhập thành công với vai trò Ban Quản Lý")
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/dang-nhap");

        // Chọn tab Ban quản lý và bấm tự động điền tài khoản demo hợp lệ
        loginPage.selectRoleBanQuanLy();
        loginPage.clickFillDemo();
        loginPage.clickLogin();

        // Chờ hệ thống chuyển hướng sang trang Dashboard (URL không còn chứa /login)
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        boolean isRedirected = wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));

        Assert.assertTrue(isRedirected, "Đăng nhập hợp lệ nhưng hệ thống không chuyển trang!");
    }

    @Test(description = "TC_UI_02: Đăng nhập thất bại khi nhập sai mật khẩu")
    public void testLoginWrongPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/dang-nhap");

        loginPage.selectRoleCuDan();
        loginPage.login("cudan.p101", "sai_mat_khau_999");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(), "Không hiển thị banner báo lỗi khi nhập sai mật khẩu!");
    }
}