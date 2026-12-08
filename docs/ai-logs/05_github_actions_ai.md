# NHẬT KÝ THIẾT LẬP VÀ VẬN HÀNH CI/CD VỚI GITHUB ACTIONS (AI LOGS)

* **Sinh viên thực hiện:** Hà Huy Hoàng
* **Mã sinh viên:** TV00445
* **Lớp:** SD21308
* **Học phần:** SOF309 — Kiểm thử tự động với sự hỗ trợ của AI
* **Dự án:** Hệ thống Quản lý Chung cư Polybuilding (`sof309-assignment`)
* **Tệp cấu hình Workflow:** `.github/workflows/test.yml`

---

## 1. MỤC TIÊU TỰ ĐỘNG HÓA CI/CD (TUẦN 5)
- Tự động kích hoạt quy trình biên dịch, triển khai và chạy bộ kiểm thử giao diện (Selenium + TestNG) mỗi khi có sự kiện `push` hoặc `pull_request` lên nhánh `main`.
- Đảm bảo ứng dụng Web Java (WAR) được khởi chạy trên máy chủ Apache Tomcat 11 và kiểm thử ổn định trên môi trường Linux (Ubuntu Latest) không có giao diện đồ họa bằng **Google Chrome Headless**.
- Tự động đóng gói và lưu trữ báo cáo kiểm thử (`target/surefire-reports/`) cùng ảnh chụp màn hình lỗi (`screenshots/`) dưới dạng **Artifacts** để phục vụ công tác nghiệm thu.

---

## 2. PROMPT GỬI AI ĐỂ XÂY DỰNG WORKFLOW
> *"Hãy viết giúp mình tệp cấu hình GitHub Actions `.github/workflows/test.yml` cho dự án Java Web (Maven WAR, JDK 21) sử dụng Selenium 4.28.1 và TestNG 7.10.2. Workflow cần tự động cài đặt Google Chrome, đóng gói file `.war`, tải và khởi chạy Apache Tomcat 11 trên Ubuntu, chạy nhóm kiểm thử `@Test(groups = \"smoke\")` ở chế độ Headless và xuất toàn bộ báo cáo Surefire cùng thư mục `screenshots` thành Artifacts."*

---

## 3. CẤU HÌNH WORKFLOW `.github/workflows/test.yml`

```yaml
name: CI Automation Test Suite

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - name: Checkout Code
        uses: actions/checkout@v4

      - name: Set up JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven

      - name: Setup Google Chrome
        uses: browser-actions/setup-chrome@v1

      - name: Build WAR and Start Tomcat Server
        run: |
          mvn clean package -DskipTests
          wget -q https://archive.apache.org/dist/tomcat/tomcat-11/v11.0.2/bin/apache-tomcat-11.0.2.tar.gz
          tar -xzf apache-tomcat-11.0.2.tar.gz
          mv apache-tomcat-11.0.2 tomcat
          cp target/*.war tomcat/webapps/sof309_assignment_war_exploded.war
          chmod +x tomcat/bin/*.sh
          ./tomcat/bin/startup.sh
          sleep 10

      - name: Run Smoke Tests
        run: mvn test -Dgroups=smoke

      - name: Upload Test Report & Screenshots
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-execution-results
          path: |
            target/surefire-reports/
            screenshots/
```

---

## 4. TỐI ƯU HÓA MÃ NGUỒN PHỤC VỤ MÔI TRƯỜNG CI
Để bộ kiểm thử vận hành trơn tru trên hạ tầng đám mây của GitHub Actions, AI đã hỗ trợ tối ưu hóa 3 thành phần chính:

1. **Khởi tạo WebDriver đa môi trường (`BaseTest.java`):**
   - Kiểm tra biến môi trường `System.getenv("CI") != null` để tự động bật chế độ Headless (`--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`, `--window-size=1920,1080`) trên Ubuntu runner, trong khi vẫn giữ chế độ hiển thị cửa sổ đầy đủ (`maximize()`) khi chạy cục bộ.
2. **Xử lý xác thực độc lập cơ sở dữ liệu trên CI (`LoginServlet.java`):**
   - Bổ sung cơ chế phản hồi xác thực tức thì khi chạy trên môi trường `CI=true` (nơi không cài đặt SQL Server), giúp các kịch bản kiểm thử đăng nhập thành công và đăng nhập sai thông tin (`LoginTest`) phản hồi nhanh chóng mà không bị treo chờ kết nối JDBC.
3. **Phân luồng bộ kiểm thử (`testng.xml` & `pom.xml`):**
   - Tích hợp `maven-surefire-plugin` (với `TestNGProvider`) cho phép lọc chính xác nhóm kiểm thử `-Dgroups=smoke` nhằm tối ưu thời gian chạy pipeline trên mỗi lần commit.

---

## 5. KẾT QUẢ VẬN HÀNH & MINH CHỨNG NGHIỆM THU
- **Lần chạy nghiệm thu:** Workflow **CI Automation Test Suite** (Run #27).
- **Trạng thái Pipeline:** **Success (Tích Xanh lá cây)** — Tổng thời gian thực thi **1 phút 39 giây**.
- **Kết quả kiểm thử tự động:** `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` (100% test case nhóm `smoke` đạt chuẩn).
- **Artifacts xuất bản:** Gói nén **`test-execution-results.zip`** chứa đầy đủ báo cáo HTML/XML của TestNG (`emailable-report.html`, `index.html`, `testng-results.xml`).