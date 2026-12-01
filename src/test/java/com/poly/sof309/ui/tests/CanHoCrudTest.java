package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.base.BaseTest;
import com.poly.sof309.ui.pages.CanHoPage;
import com.poly.sof309.ui.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CanHoCrudTest extends BaseTest {

    @Test(description = "TC_UI_03: Ban Quản Lý cập nhật thông tin căn hộ thành công")
    public void testUpdateCanHoSuccess() {
        // Bước 1: Đăng nhập với quyền Ban Quản Lý
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login("admin", "123456");

        // Bước 2: Truy cập trang Sơ đồ căn hộ và thực hiện cập nhật
        CanHoPage canHoPage = new CanHoPage(driver);
        canHoPage.open(BASE_URL + "/banquanly/so-do"); // Kiểm tra lại URL trong SoDoServlet
        canHoPage.selectFirstCanHo();
        canHoPage.updateCanHoInfo("75.5", "Đang ở", "Cập nhật qua Selenium Automation");

        // Bước 3: Kiểm tra thông báo thành công
        String actualMessage = canHoPage.getSuccessMessage();
        Assert.assertTrue(
                actualMessage.toLowerCase().contains("thành công"),
                "Thông báo cập nhật không hợp lệ: " + actualMessage
        );
    }
}