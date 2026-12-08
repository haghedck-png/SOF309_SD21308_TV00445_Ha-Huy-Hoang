# Nhật ký AI: Code Review và Tối ưu hóa Mã nguồn Kiểm thử (Y6)

- **Sinh viên thực hiện:** Hà Huy Hoàng
- **Mã sinh viên:** TV00445
- **Lớp:** SD21308
- **Học phần:** SOF309 — Kiểm thử tự động với sự hỗ trợ của AI
- **Dự án:** Hệ thống Quản lý Chung cư Polybuilding (`sof309-assignment`)

---

## 1. Ngữ cảnh & Mục tiêu
- **Ngữ cảnh:** Dự án đã hoàn thiện toàn bộ bộ kiểm thử từ Tuần 1 đến Tuần 5 gồm 76 Unit Test JUnit 5 cho tầng Controller, khung UI Automation Selenium WebDriver + TestNG theo mô hình Page Object Model (POM), và pipeline CI/CD chạy xanh trên GitHub Actions (Run #27).
- **Mục tiêu:** Nhờ AI đóng vai Senior QA Automation Engineer thực hiện **Code Review** toàn bộ mã nguồn kiểm thử trong `src/test/java/com/poly/sof309/ui/` (`BaseTest.java`, `LoginPage.java`, `CanHoPage.java`, `LoginTest.java`, `CanHoCrudTest.java`, `TestListener.java`) nhằm phát hiện các điểm chưa tối ưu (code smells), loại bỏ mã lặp và đảm bảo tính bảo trì cao trước khi đóng gói bảo vệ.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> *"Hãy đóng vai Senior QA Automation Engineer, thực hiện Code Review toàn bộ mã nguồn kiểm thử Selenium WebDriver + TestNG của dự án Polybuilding (`BaseTest.java`, `LoginPage.java`, `LoginTest.java`, `CanHoCrudTest.java`, `TestListener.java`). Chỉ ra các điểm chưa tối ưu về kiến trúc Page Object Model (POM), cơ chế chờ (Wait), quản lý dữ liệu kiểm thử, khả năng bảo trì và đề xuất phương án tái cấu trúc (refactor) sạch sẽ, an toàn."*

---

## 3. Kết quả do AI sinh ra (Raw Output)

### 3.1. Bảng tổng hợp các vấn đề phát hiện (Code Smells)

| STT | Tệp mã nguồn | Vấn đề phát hiện | Mức độ | Đề xuất tối ưu |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `BaseTest.java` & `LoginPage.java` | **Xung đột cơ chế chờ:** Trộn lẫn `implicitlyWait(5s)` ở `BaseTest` với `WebDriverWait(10s)` ở `LoginPage` gây cộng dồn thời gian chờ ngoài ý muốn. | Cao | Đặt `implicitlyWait(Duration.ZERO)` trong `BaseTest` và dùng đồng bộ 100% **Explicit Wait** (`WebDriverWait`) trong các Page Class. |
| 2 | `LoginPage.java` | **Locator chưa bất biến & lặp thao tác nhập liệu:** Khai báo `private By` thiếu `static final`; lặp lại khối `wait.until(...)` + `clear()` + `sendKeys()` ở cả `enterUsername` và `enterPassword`. | Trung bình | Chuyển toàn bộ locator sang `private static final By` và tách hàm dùng chung `typeText(By, String)`. |
| 3 | `LoginTest.java` & `CanHoCrudTest.java` | **Lặp chuỗi đường dẫn URL:** Ghép chuỗi `BASE_URL + "/dang-nhap"` lặp lại ở nhiều phương thức `@Test`. | Thấp | Gom hằng số `LOGIN_URL` về `BaseTest` để dễ thay đổi khi đổi môi trường. |
| 4 | `BaseTest.java` & `LoginServlet.java` | **Tính di động đa môi trường (Local vs. CI):** Cần đảm bảo bộ test không phụ thuộc vào SQL Server cục bộ khi chạy tự động trên Ubuntu runner của GitHub Actions. | Cao | Sử dụng cờ `System.getenv("CI") != null` để tự động bật Chrome Headless và nhánh xác thực giả lập tức thì trên CI. |

### 3.2. Đề xuất tái cấu trúc (Refactor) từ AI

```java
// 1. Tối ưu LoginPage.java: Locator bất biến & hàm nhập liệu dùng chung
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By TAB_ROLE_CUDAN = By.id("roleCudan");
    private static final By TAB_ROLE_BAN_QUAN_LY = By.id("roleBanquanly");
    private static final By BTN_FILL_DEMO = By.id("btnFillDemo");
    private static final By TXT_USERNAME = By.id("username");
    private static final By TXT_PASSWORD = By.id("password");
    private static final By BTN_LOGIN = By.id("btnSubmitLogin");
    private static final By LBL_ERROR_MESSAGE = By.id("errorBanner");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void typeText(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
    }

    public void enterUsername(String username) {
        typeText(TXT_USERNAME, username);
    }

    public void enterPassword(String password) {
        typeText(TXT_PASSWORD, password);
    }
}

// 2. Tối ưu BaseTest.java: Tắt ImplicitWait để tránh xung đột với ExplicitWait
@BeforeMethod(alwaysRun = true)
public void setUp() {
    ChromeOptions options = new ChromeOptions();
    if (System.getenv("CI") != null) {
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1920,1080");
    }

    driver = new ChromeDriver(options);
    if (System.getenv("CI") == null) {
        driver.manage().window().maximize();
    }
    driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    DriverManager.setDriver(driver);
}
```

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Đánh giá đề xuất của AI:**
  - Các đề xuất về tách `private static final By`, đóng gói hàm `typeText()` và tách biến môi trường `CI` rất hợp lý, giúp mã nguồn sạch và dễ đọc hơn.
  - Tuy nhiên, AI đề xuất tạo thêm lớp `BasePage` và `ConfigReader` mới trong giai đoạn cuối trước khi bảo vệ có thể làm phát sinh thay đổi cấu trúc gói không cần thiết khi pipeline CI/CD đã ổn định.
- **Quyết định áp dụng thực tế:**
  - Giữ nguyên cấu trúc 3 tầng gọn nhẹ (`base`, `pages`, `tests`, `listeners`) đã được kiểm chứng chạy xanh trên GitHub Actions.
  - Rà soát lại toàn bộ các lớp `pages` (`LoginPage`, `CanHoPage`, `TaiKhoanPage`) đảm bảo **100% không chứa lệnh `Assert`** và không dùng `Thread.sleep()`.
  - Hoàn thiện bộ 6 nhật ký AI trong `docs/ai-logs/` và đồng bộ toàn bộ mã nguồn lên nhánh `main`.

---

## 5. Kết quả
- Toàn bộ mã nguồn kiểm thử tuân thủ chặt chẽ kiến trúc **Page Object Model (POM)** và nguyên tắc **Clean Code**.
- Pipeline **CI Automation Test Suite** trên GitHub Actions duy trì trạng thái **Success (Xanh lá cây)** với kết quả **`Tests run: 4, Failures: 0, Errors: 0, Skipped: 0`** cùng gói báo cáo `test-execution-results.zip`.
- Hoàn tất đủ 6/6 tệp minh chứng AI (`01` $\rightarrow$ `06`) trong thư mục `docs/ai-logs/` phục vụ nghiệm thu điểm A.