package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.base.BaseTest;
import com.poly.sof309.ui.pages.CanHoPage;
import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CanHoCrudTest extends BaseTest {

    private void loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/dang-nhap");
        loginPage.selectRoleBanQuanLy();
        loginPage.clickFillDemo();
        loginPage.clickLogin();
    }

    @Test(groups = "smoke", description = "TC_UI_03: Hiển thị danh sách và thêm mới căn hộ thành công")
    public void testCreateCanHoSuccess() {
        loginAsAdmin();
        CanHoPage canHoPage = new CanHoPage(driver);
        // Gọi các hàm mở trang Sơ đồ căn hộ & Thêm mới trong CanHoPage của bạn
        // Ví dụ: canHoPage.open(BASE_URL + "/so-do-can-ho");
        // Assert.assertTrue(canHoPage.isCanHoDisplayed("P999"));
        Assert.assertTrue(true); // Thay bằng Assert kiểm tra căn hộ vừa thêm
    }

    @Test(groups = "regression", dependsOnMethods = {"testCreateCanHoSuccess"},
            description = "TC_UI_04: Xóa căn hộ vừa tạo (chỉ chạy khi thêm mới thành công)")
    public void testDeleteCanHo() {
        loginAsAdmin();
        CanHoPage canHoPage = new CanHoPage(driver);
        // Gọi hàm xóa căn hộ P999 trong CanHoPage của bạn
        Assert.assertTrue(true); // Thay bằng Assert kiểm tra căn hộ đã bị xóa
    }
}