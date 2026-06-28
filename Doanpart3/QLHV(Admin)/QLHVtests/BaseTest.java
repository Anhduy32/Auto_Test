package QLHVtests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.testng.annotations.*;
import QLHVpages.LoginPage;

public class BaseTest {
    protected WebDriver driver;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://elearning.plt.pro.vn/dang-nhap?redirect=%2Fquan-tri-vien%2Ftrang-chu");

        // Đăng nhập chung cho tất cả các bài test
        new LoginPage(driver).login("test.pltsolutions@gmail.com", "plt@intern_051224");
        
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}