package QLKHTest;

import QLKHmodels.QLKHForumData;
import QLKHpages.AdminLoginPage;
import QLKHpages.QLKHCoursePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.testng.Assert;
import org.testng.annotations.*;
import com.google.gson.Gson; 
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class QLKHCreateForumTest { 
    private WebDriver driver;
    private List<QLKHForumData> listForums = new ArrayList<>();

    @BeforeClass
    public void setup() {
        String path = "D:\\KTTD\\Doanpart3\\data_forums.json";
        try (FileReader reader = new FileReader(path)) {
            listForums = Arrays.asList(new Gson().fromJson(reader, QLKHForumData[].class));
        } catch (Exception e) { Assert.fail("Lỗi đọc JSON!"); }

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*"); 
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    @Test
    public void testFullFlowForum() {
        try {
            // 1. LOGIN
            driver.get("https://elearning.plt.pro.vn/dang-nhap");
            new AdminLoginPage(driver).login("https://elearning.plt.pro.vn", "test.pltsolutions@gmail.com", "plt@intern_051224");
            Thread.sleep(3000);

            // 2. VÀO MÔN HỌC
            QLKHCoursePage coursePage = new QLKHCoursePage(driver);
            driver.get("https://elearning.plt.pro.vn/quan-tri-vien/khoa-hoc");
            coursePage.searchCourse("Nhom02"); 
            coursePage.openCourseDetail("Nhom02"); 
            coursePage.switchToFileDienDanTab();

            // GIAI ĐOẠN A: THÊM MỚI
            for (QLKHForumData data : listForums) {
                System.out.println("   [+] Thêm: " + data.getForumName());
                coursePage.addForum(data.getForumName(), data.getDescription(), data.getImagePath());
                Thread.sleep(1500);
            }

            // GIAI ĐOẠN B: KIỂM TRA (NGƯỢC DÒNG)
            System.out.println("\n--- BẮT ĐẦU KIỂM TRA ĐỐI SOÁT ---");
            driver.navigate().refresh();
            Thread.sleep(3000);
            coursePage.switchToFileDienDanTab();

            int total = listForums.size();
            for (int i = 0; i < total; i++) {
                int rowIndex = total - i; // Logic: Mới nhất lên đầu
                System.out.println("🔍 Check JSON [" + (i+1) + "] vs Web hàng [" + rowIndex + "]");
                
                coursePage.clickEditForum(rowIndex);
                Assert.assertEquals(coursePage.getForumNameValue(), listForums.get(i).getForumName(), "Sai tên!");
                Assert.assertEquals(coursePage.getForumDescriptionValue(), listForums.get(i).getDescription(), "Sai mô tả!");
                
                coursePage.clickCancelEdit();
                Thread.sleep(1500); 
            }
            System.out.println("\n✅ PASSED: Dữ liệu khớp hoàn hảo!");
        } catch (Exception e) { Assert.fail("Lỗi: " + e.getMessage()); }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            try { driver.quit(); } catch (Exception e) {}
        }
    }
}