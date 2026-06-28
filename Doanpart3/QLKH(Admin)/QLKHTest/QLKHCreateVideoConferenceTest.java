package QLKHTest;

import QLKHmodels.QLKHVideoConferenceData;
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

public class QLKHCreateVideoConferenceTest {
    private WebDriver driver;
    private List<QLKHVideoConferenceData> listMeetings = new ArrayList<>();

    @BeforeClass
    public void setup() {
        // Đọc file JSON Video Conference
        String path = "D:\\KTTD\\Doanpart3\\data_video_conference.json";
        try (FileReader reader = new FileReader(path)) {
            listMeetings = Arrays.asList(new Gson().fromJson(reader, QLKHVideoConferenceData[].class));
        } catch (Exception e) { Assert.fail("Lỗi đọc JSON Video!"); }

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
    }

    @Test
    public void testVideoConferenceFlow() {
        try {
            // 1. ĐĂNG NHẬP
            driver.get("https://elearning.plt.pro.vn/dang-nhap");
            new AdminLoginPage(driver).login("https://elearning.plt.pro.vn", "test.pltsolutions@gmail.com", "plt@intern_051224");
            Thread.sleep(3000);

            // 2. VÀO MÔN HỌC
            QLKHCoursePage coursePage = new QLKHCoursePage(driver);
            driver.get("https://elearning.plt.pro.vn/quan-tri-vien/khoa-hoc");
            coursePage.searchCourse("Nhom02");
            coursePage.openCourseDetail("Nhom02");
            
            // 3. CHUYỂN TAB VIDEO CONFERENCE
            coursePage.switchToVideoConferenceTab();

            // GIAI ĐOẠN A: THÊM MỚI
            System.out.println("\n--- GIAI ĐOẠN A: THÊM VIDEO CONFERENCE ---");
            for (QLKHVideoConferenceData data : listMeetings) {
                System.out.println("   [+] Thêm Meeting: " + data.getMeetingName());
                coursePage.addVideoConference(data.getMeetingName(), data.getDescription(), data.getMeetingLink());
                Thread.sleep(1500);
            }

            // GIAI ĐOẠN B: KIỂM TRA (NGƯỢC DÒNG)
            System.out.println("\n--- GIAI ĐOẠN B: KIỂM TRA ĐỐI SOÁT ---");
            driver.navigate().refresh();
            Thread.sleep(3000);
            coursePage.switchToVideoConferenceTab();

            int total = listMeetings.size();
            for (int i = 0; i < total; i++) {
                int rowIndex = total - i;
                System.out.println("🔍 Check Meeting [" + (i+1) + "] vs Web hàng [" + rowIndex + "]");
                
                coursePage.clickEditForum(rowIndex); // Dùng chung hàm click icon bút chì
                
                Assert.assertEquals(coursePage.getVideoNameValue(), listMeetings.get(i).getMeetingName(), "Sai tên meeting!");
                Assert.assertEquals(coursePage.getVideoDescValue(), listMeetings.get(i).getDescription(), "Sai mô tả!");
                Assert.assertEquals(coursePage.getVideoLinkValue(), listMeetings.get(i).getMeetingLink(), "Sai link Google Meet!");
                
                coursePage.clickCancelEdit();
                Thread.sleep(1500);
            }
            System.out.println("\n✅ HOÀN TẤT: Video Conference khớp 100%!");

        } catch (Exception e) { Assert.fail("Lỗi: " + e.getMessage()); }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}