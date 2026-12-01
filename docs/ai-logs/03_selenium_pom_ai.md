# Nhật ký AI: Xây dựng khung Selenium Page Object Model (POM) cơ bản (Tuần 3)

## 1. Ngữ cảnh & Mục tiêu
- **Ngữ cảnh:** Dự án Web Quản lý chung cư **Polybuilding** (`sof309_assignment_war` - kiến trúc JSP/Servlet, chạy trên Apache Tomcat 11) đã hoàn thành đặc tả nghiệp vụ (Tuần 1) và Unit Test Controller bằng JUnit 5 (Tuần 2).
- **Mục tiêu:** Xây dựng bộ kiểm thử tự động giao diện người dùng (UI Automation Testing) bằng **Selenium WebDriver** kết hợp **TestNG** theo mô hình chuẩn **Page Object Model (POM)** trong thư mục `src/test/java/com/poly/sof309/ui/`:
  - `base/BaseTest.java`: Khởi tạo và đóng `ChromeDriver`, cấu hình `WebDriverWait` và sẵn sàng chế độ Headless cho CI/CD.
  - `pages/LoginPage.java`, `CanHoPage.java`, `TaiKhoanPage.java`: Quản lý tập trung toàn bộ Locator và hành động tương tác DOM trên từng trang, tuyệt đối không viết lệnh `Assert` trong Page Class.
  - `tests/LoginTest.java`, `CanHoCrudTest.java`: Viết kịch bản kiểm thử luồng Đăng nhập (theo vai trò Ban quản lý / Cư dân) và kiểm tra thông báo lỗi khi nhập sai mật khẩu, chỉ sử dụng `WebDriverWait` (không dùng `Thread.sleep()`).

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Tuần 3: Xây dựng khung Selenium Page Object Model cơ bản cho dự án Web Quản lý chung cư (JSP/Servlet) của mình. Viết code mẫu cho BaseTest, các Page Class (LoginPage, CanHoPage, TaiKhoanPage) và Test Class (LoginTest, CanHoCrudTest) sử dụng WebDriverWait, sau đó hỗ trợ mình điều chỉnh Locator khớp với file `dang-nhap.jsp` và `LoginServlet.java` thực tế."

---

## 3. Kết quả do AI sinh ra (Raw Output)
Ở lượt sinh code đầu tiên (khi AI chưa có thông tin cấu trúc DOM chi tiết của `dang-nhap.jsp` và Context Path trên Tomcat), AI sinh ra mã nguồn mẫu cho `BaseTest.java`, `LoginPage.java` và `LoginTest.java` như sau:

```java
// 1. Raw Output: BaseTest.java
public class BaseTest {
    protected WebDriver driver;
    protected final String BASE_URL = "http://localhost:8080";

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(15));
    }
}

// 2. Raw Output: LoginPage.java
public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By txtUsername = By.name("tenDangNhap");
    private By txtPassword = By.name("matKhau");
    private By btnLogin = By.xpath("//button[@type='submit']");
    private By lblErrorMessage = By.cssSelector(".alert-danger");

    public void clickLogin() {
        WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(btnLogin));
        btn.click();
    }
}

// 3. Raw Output: LoginTest.java
public class LoginTest extends BaseTest {
    @Test
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL + "/login");
        loginPage.login("admin", "123456");
        // ...
    }
}
```

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

### 4.1. Những điểm AI làm sai hoặc thiếu
1. **Thiếu dependency TestNG trong `pom.xml`:** Project kế thừa từ Tuần 2 chỉ khai báo JUnit 5 nên khi tích hợp code của AI gây lỗi biên dịch `Cannot resolve symbol 'testng'`.
2. **Sai địa chỉ `BASE_URL` mặc định:** AI cấu hình mặc định `http://localhost:8080` dẫn tới lỗi `HTTP Status 404 – Not Found` do Tomcat triển khai ứng dụng dưới Context Path `/sof309_assignment_war`.
3. **Sai Locator và thiếu nghiệp vụ chọn Vai trò trên `dang-nhap.jsp`:** AI giả định form dùng `By.name("tenDangNhap")` và banner báo lỗi dùng `.alert-danger`, trong khi mã nguồn JSP thực tế sử dụng `By.id("username")`, `By.id("password")`, `By.id("errorBanner")`, đồng thời yêu cầu người dùng chọn tab vai trò (`id="roleBanquanly"` hoặc `id="roleCudan"`) trước khi gửi form đăng nhập.
4. **Lỗi bị che khuất nút bấm (`ElementClickInterceptedException`):** Lệnh `btn.click()` thông thường do AI sinh ra bị lỗi khi chạy thực tế vì nút `btnSubmitLogin` nằm sát mép dưới vùng cuộn nội bộ của khung `.main` bên phải giao diện.

### 4.2. Code & Cấu hình hoàn thiện sau khi sinh viên chỉnh sửa
1. **Cập nhật `pom.xml`:** Bổ sung thư viện `org.testng:testng` (`7.10.2`) và `org.seleniumhq.selenium:selenium-java` (`4.25.0`), sau đó Reload Maven Project.
2. **Cập nhật `BaseTest.java`:** Sửa lại `BASE_URL = "http://localhost:8080/sof309_assignment_war"` khớp với môi trường Tomcat local.
3. **Cập nhật `LoginPage.java`:** Sửa toàn bộ Locator theo thuộc tính `id` thực tế trong `WEB-INF/views/dang-nhap.jsp`, bổ sung các phương thức chọn tab vai trò (`selectRoleBanQuanLy()`, `selectRoleCuDan()`), điền tài khoản demo (`clickFillDemo()`) và dùng `JavascriptExecutor` để cuộn tới nút đăng nhập trước khi click:

```java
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

    // Locators khớp chính xác với WEB-INF/views/dang-nhap.jsp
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
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block: 'center'}); arguments[0].click();", btn
        );
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblErrorMessage)).getText();
    }
}
```

4. **Kết quả nghiệm thu sau khi chỉnh sửa:** Chạy `LoginTest` trên IntelliJ IDEA đạt **100% Pass (`Total tests run: 2, Passes: 2, Failures: 0, Skips: 0`)**.
