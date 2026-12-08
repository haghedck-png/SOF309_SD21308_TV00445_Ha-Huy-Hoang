# Nhật ký AI: Nâng cấp TestNG Framework — Data-Driven, Groups & Chụp ảnh lỗi (Tuần 4)

## 1. Ngữ cảnh & Mục tiêu

* **Ngữ cảnh:** Kế thừa bộ kiểm thử tự động giao diện người dùng (UI Automation) theo mô hình Page Object Model (POM) từ Tuần 3 cho dự án Web Quản lý chung cư **Polybuilding** (`sof309_assignment_war_exploded`).

* **Mục tiêu:** Nâng cấp kịch bản Selenium thành một Test Framework chuyên nghiệp với các kỹ thuật TestNG nâng cao:

  * **Phân nhóm & Ràng buộc phụ thuộc (`groups` & `dependsOnMethods`):** Gắn nhãn `groups = "smoke"` cho các ca kiểm thử cốt lõi (đăng nhập hợp lệ, hiển thị/thêm mới căn hộ) và `groups = "regression"` kèm `dependsOnMethods` cho các ca kiểm thử phụ (kiểm tra lỗi bỏ trống form, xóa căn hộ sau khi thêm mới thành công).

  * **Data-Driven Testing (`@DataProvider`):** Tự động hóa kiểm thử chức năng đăng nhập hàng loạt với nhiều bộ dữ liệu (tài khoản Ban quản lý hợp lệ, sai mật khẩu, tài khoản không tồn tại).

  * **Tự động chụp ảnh màn hình khi lỗi (`ITestListener`):** Xây dựng `DriverManager` (sử dụng `ThreadLocal<WebDriver>`) và `TestListener` để tự động chụp và lưu ảnh màn hình vào thư mục `screenshots/` mỗi khi có test case thất bại.

  * **Quản lý Suite tập trung (`testng.xml`):** Tạo file `testng.xml` ở thư mục gốc dự án để điều phối chạy tuần tự toàn bộ các class test và kích hoạt `TestListener`.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> "Hướng dẫn mình làm Tuần 4: Nâng cấp bộ kiểm thử Selenium POM thành Test Framework với TestNG nâng cao gồm: phân nhóm Test Groups (smoke, regression) và dependsOnMethods, Data-Driven Testing với @DataProvider cho chức năng đăng nhập, tạo TestListener tự động chụp ảnh màn hình lưu vào thư mục screenshots/ khi test fail, và cấu hình file testng.xml ở thư mục gốc để chạy toàn bộ suite."

## 3. Kết quả do AI sinh ra (Raw Output)

Ở lượt sinh code đầu tiên, AI tạo ra cấu trúc `DriverManager.java`, `TestListener.java`, `testng.xml` và các kịch bản kiểm thử nâng cao trong `LoginTest.java` như sau:

```
// 1. Raw Output: TestListener.java
public class TestListener implements ITestListener {
    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) return;
        try {
            Path screenshotDir = Paths.get("screenshots");
            if (!Files.exists(screenshotDir)) {
                Files.createDirectories(screenshotDir);
            }
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = result.getName() + "_" + System.currentTimeMillis() + ".png";
            Files.copy(src.toPath(), screenshotDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

// 2. Raw Output: LoginTest.java
@DataProvider(name = "loginAccounts")
public Object[][] getLoginData() {
    return new Object[][] {
        {"banquanly", "bql.admin", "123456", true},
        {"cudan", "cudan.p101", "sai_mat_khau_999", false},
        {"cudan", "tai_khoan_khong_ton_tai", "123456", false}
    };
}

@Test(dataProvider = "loginAccounts", groups = "smoke")
public void testLoginDataDriven(String role, String user, String pass, boolean isExpectedSuccess) {
    LoginPage loginPage = new LoginPage(driver);
    loginPage.open(BASE_URL + "/login");
    loginPage.selectRole(role);
    loginPage.login(user, pass);
    // ...
}

```

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

### 4.1. Những điểm AI làm sai hoặc thiếu

1. **Sai đường dẫn mở trang đăng nhập (`HTTP Status 405 – Method Not Allowed`):** AI sinh code gọi `loginPage.open(BASE_URL + "/login")`, trong khi `@WebServlet("/login")` của dự án chỉ hỗ trợ phương thức `POST` để xử lý xác thực. Khi Selenium gửi yêu cầu `GET` tới `/login`, Tomcat trả về trang lỗi `405` dẫn đến `TimeoutException` ở bước tìm nút chọn vai trò (`TestListener` đã tự động bắt lỗi và lưu ảnh màn hình lỗi này vào thư mục `screenshots/`).

2. **Sai Context Path trong `BaseTest.java` sau khi cấu hình lại Artifact Tomcat:** AI giữ nguyên `/sof309_assignment_war` trong khi Tomcat triển khai ứng dụng ở đường dẫn `/sof309_assignment_war_exploded`.

3. **Dữ liệu tài khoản mẫu chưa khớp Database:** Tài khoản mặc định AI điền trong `@DataProvider` chưa đồng bộ với dữ liệu bảng `TaiKhoan` trong SQL Server thực tế của dự án.

4. **Thiếu `alwaysRun = true` ở `@BeforeMethod` / `@AfterMethod`:** Khi cấu hình thẻ `<groups>` trong `testng.xml`, TestNG sẽ bỏ qua các phương thức khởi tạo/đóng trình duyệt nếu không gắn thuộc tính `alwaysRun = true`.

### 4.2. Code & Cấu hình hoàn thiện sau khi sinh viên chỉnh sửa

1. **Cập nhật `BaseTest.java`:** Sửa `BASE_URL = "http://localhost:8080/sof309_assignment_war_exploded"` và gắn `alwaysRun = true` cho `setUp()` và `tearDown()`.

2. **Cập nhật `LoginTest.java` và `CanHoCrudTest.java`:** Đổi đường dẫn mở trang đăng nhập từ `BASE_URL + "/login"` sang **`BASE_URL + "/dang-nhap"`**, đồng thời cập nhật tài khoản Ban quản lý hợp lệ trong SQL Server vào `@DataProvider`:

```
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
            boolean isRedirected = wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/dang-nhap")));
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

```

3. **Kết quả nghiệm thu sau khi chỉnh sửa:** Chạy toàn bộ `Polybuilding_Automation_Suite` thông qua file `testng.xml` đạt **100% Pass (`Total tests run: 6, Passes: 6, Failures: 0, Skips: 0`)**, kèm ảnh minh chứng chụp màn hình lỗi tự động trong thư mục `screenshots/`.
