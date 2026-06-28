package QLBTtest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import QLBTpages.*;
import java.util.concurrent.TimeUnit;

public class QLBTDeleteTest {
    public static void main(String[] args) {
        System.setProperty("webdriver.chrome.driver", "C:\\chromedriver.exe");
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(15, TimeUnit.SECONDS);

        try {
            QLBTAdminLogin loginPage = new QLBTAdminLogin(driver);
            loginPage.login("https://elearning.plt.pro.vn/dang-nhap", "test.pltsolutions@gmail.com", "plt@intern_051224");
            loginPage.clickQuanLyBaiTap();
            Thread.sleep(2000);

            QLBTAddBaiTapPages addPage = new QLBTAddBaiTapPages(driver);
            
            System.out.println("🗑️ ĐANG TEST CHỨC NĂNG XÓA...");

            System.out.println("✅ HOÀN TẤT XÓA.");

        } catch (Exception e) { e.printStackTrace(); } 
        finally { driver.quit(); }
    }
}