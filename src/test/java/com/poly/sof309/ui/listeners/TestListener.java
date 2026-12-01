package com.poly.sof309.ui.listeners;

import com.poly.sof309.ui.base.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return;
        }

        try {
            // Tạo thư mục screenshots/ nếu chưa tồn tại
            Path screenshotDir = Paths.get("screenshots");
            if (!Files.exists(screenshotDir)) {
                Files.createDirectories(screenshotDir);
            }

            // Chụp ảnh màn hình và lưu theo tên test case + timestamp
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String fileName = result.getName() + "_" + System.currentTimeMillis() + ".png";
            Path dest = screenshotDir.resolve(fileName);

            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[TestListener] Da luu anh loi tai: " + dest.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("[TestListener] Loi khi luu anh man hinh: " + e.getMessage());
        }
    }
}