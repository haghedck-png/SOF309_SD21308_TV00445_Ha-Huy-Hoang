package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.base.BaseTest;
import com.poly.sof309.ui.pages.LoginPage;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;

public class LoginTest extends BaseTest {

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginData() {
        return new Object[][] {
                // {vaiTro, tenDangNhap, matKhau, ketQuaMongDoi}
                // Thay "bql.admin", "123456" bằng 1 tài khoản Ban quản lý có thật trong DB của bạn
                {"banquanly", "bql.admin", "123456", true},
                {"cudan", "cudan.p101", "sai_mat_khau_999", false},
                {"cudan", "tai_khoan_khong_ton_tai", "123456", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = "smoke",
            description = "TC_UI_01: Kiểm thử đăng nhập hàng loạt với DataProvider")
    public void testLoginDataDriven(String role, String user, String pass, boolean isExpectedSuccess) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/dang-nhap");

        loginPage.selectRole(role);
        loginPage.login(user, pass);

        if (isExpectedSuccess) {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            boolean isRedirected = wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
            Assert.assertTrue(isRedirected, "Tài khoản hợp lệ (" + user + ") nhưng không chuyển trang!");
        } else {
            String errorMsg = loginPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(), "Tài khoản sai (" + user + ") nhưng không hiện thông báo lỗi!");
        }
    }

    @Test(groups = "regression",
            description = "TC_UI_02: Kiểm tra cảnh báo khi bỏ trống tên đăng nhập và mật khẩu")
    public void testLoginEmptyFields() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/dang-nhap");

        loginPage.selectRoleCuDan();
        loginPage.login("", "");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertFalse(errorMsg.isEmpty(), "Không hiển thị thông báo lỗi khi để trống thông tin đăng nhập!");
    }
}